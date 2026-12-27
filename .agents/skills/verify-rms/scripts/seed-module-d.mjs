#!/usr/bin/env node
// Creates a fresh Module D fixture set in the disposable loopback database.
// Each call inserts new rows, so E2E and JUnit can run on separate sets.
import { randomBytes, randomUUID } from 'node:crypto';
import { writeFile } from 'node:fs/promises';
import path from 'node:path';
import { PrismaClient } from '@prisma/client';

const url = new URL(process.env.DATABASE_URL ?? '');
if (
  process.env.NODE_ENV === 'production' ||
  !['127.0.0.1', 'localhost', '[::1]'].includes(url.hostname) ||
  url.pathname !== '/recruitment_demo'
) {
  throw new Error('Module D fixture requires the local recruitment_demo database.');
}

const args = process.argv.slice(2);
const outIndex = args.indexOf('--out');
const outFile = outIndex >= 0 ? path.resolve(args[outIndex + 1] ?? '') : null;
const shellMode = args.includes('--shell');

const db = new PrismaClient();
try {
  const [candidate, interviewer, recruiter, company] = await Promise.all([
    db.userAccount.findUniqueOrThrow({ where: { email: 'candidate.demo@example.test' } }),
    db.userAccount.findUniqueOrThrow({ where: { email: 'interviewer.demo@example.test' } }),
    db.userAccount.findUniqueOrThrow({ where: { email: 'recruiter.demo@example.test' } }),
    db.company.findUniqueOrThrow({ where: { taxCode: 'DEMO-LOCAL-001' } }),
  ]);
  const template = await db.jobPost.findFirstOrThrow({
    where: { companyId: company.id, status: 'PUBLISHED' },
  });
  const maxCv = await db.cvVersion.aggregate({
    where: { candidateId: candidate.id },
    _max: { versionNo: true },
  });
  const cvId = randomUUID();
  const snapshot = {
    name: candidate.fullName,
    email: candidate.email,
    phone: null,
    headline: null,
  };

  async function createJob(tx, title, publishedAt) {
    const job = await tx.jobPost.create({
      data: {
        companyId: company.id,
        createdBy: template.createdBy,
        title,
        description: template.description,
        location: template.location,
        headcount: 1,
        jobType: template.jobType,
        workplaceMode: template.workplaceMode,
        status: 'PUBLISHED',
        publishedAt,
        deadline: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
      },
    });
    return job.id;
  }

  async function createApplication(tx, jobId, status, submittedAt, steps) {
    const appId = randomUUID();
    const version = steps.length - 1;
    await tx.application.create({
      data: {
        id: appId,
        jobId,
        candidateId: candidate.id,
        originalCvVersionId: cvId,
        currentCvVersionId: cvId,
        candidateSnapshot: snapshot,
        status,
        submittedAt,
        updatedAt: submittedAt,
        version,
      },
    });
    for (const [index, step] of steps.entries()) {
      await tx.applicationHistory.create({
        data: {
          id: randomUUID(),
          applicationId: appId,
          candidateId: candidate.id,
          actorId: step.eventType === 'SUBMIT' ? candidate.id : recruiter.id,
          actorType: 'USER',
          eventType: step.eventType,
          fromStatus: step.fromStatus,
          toStatus: step.toStatus,
          oldCvId: null,
          newCvId: step.eventType === 'SUBMIT' ? cvId : null,
          reason: null,
          publicMessage: null,
          createdAt: step.at,
          aggregateVersion: index,
        },
      });
    }
    return appId;
  }

  function stepsFor(status, submittedAt) {
    const steps = [
      { fromStatus: null, toStatus: 'SUBMITTED', eventType: 'SUBMIT', at: submittedAt },
    ];
    const order = ['SCREENING', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'INTERVIEWED'];
    const target = order.indexOf(status);
    let cursor = submittedAt;
    let current = 'SUBMITTED';
    for (const next of order.slice(0, target + 1)) {
      cursor = new Date(cursor.getTime() + 60_000);
      steps.push({
        fromStatus: current,
        toStatus: next,
        eventType: 'STATUS_CHANGE',
        at: cursor,
      });
      current = next;
    }
    return steps;
  }

  async function createInterview(tx, applicationId, startAt, endAt) {
    const id = randomUUID();
    await tx.interview.create({
      data: {
        id,
        applicationId,
        createdBy: recruiter.id,
        startAt,
        endAt,
        status: 'CONFIRMED',
        roomKey: `verify-module-d/${id}`,
        expiresAt: new Date(endAt.getTime() + 24 * 60 * 60 * 1000),
        participants: {
          create: [
            {
              userId: candidate.id,
              participantRole: 'CANDIDATE',
              response: 'ACCEPTED',
              respondedAt: startAt,
              attendance: 'UNKNOWN',
            },
            {
              userId: interviewer.id,
              participantRole: 'INTERVIEWER',
              response: 'ACCEPTED',
              respondedAt: startAt,
              attendance: 'UNKNOWN',
            },
          ],
        },
      },
    });
    return id;
  }

  const now = Date.now();
  const minute = 60_000;
  const result = {};
  let mainApplicationId = '';
  let cohortJobId = '';

  await db.$transaction(async (tx) => {
    await tx.cvVersion.create({
      data: {
        id: cvId,
        candidateId: candidate.id,
        versionNo: (maxCv._max.versionNo ?? 0) + 1,
        originalName: 'module-d-fixture.pdf',
        objectKey: `verify-module-d/${cvId}`,
        sizeBytes: BigInt(10),
        mimeType: 'application/pdf',
        checksumSha256: randomBytes(32).toString('hex'),
        status: 'READY',
        uploadExpiresAt: new Date(now),
        readyAt: new Date(now),
        storageVersionId: cvId,
      },
    });

    // Fresh CONFIRMED interview, ended 5 minutes ago: attendance -> scorecard -> COMPLETED -> result.
    const mainJob = await createJob(tx, `Module D evaluation ${cvId.slice(0, 8)}`, new Date(now));
    const mainSubmitted = new Date(now - 10 * minute);
    mainApplicationId = await createApplication(
      tx,
      mainJob,
      'INTERVIEW_SCHEDULED',
      mainSubmitted,
      stepsFor('INTERVIEW_SCHEDULED', mainSubmitted),
    );
    result.RMS_D_INTERVIEW_ID = await createInterview(
      tx,
      mainApplicationId,
      new Date(now - 35 * minute),
      new Date(now - 5 * minute),
    );
    result.RMS_D_APPLICATION_ID = mainApplicationId;

    // Ended 2 minutes ago: the 30-minute NO_SHOW window is still closed (409).
    const earlyJob = await createJob(tx, `Module D early no-show ${cvId.slice(0, 8)}`, new Date(now));
    const earlySubmitted = new Date(now - 10 * minute);
    const earlyApp = await createApplication(
      tx,
      earlyJob,
      'INTERVIEW_SCHEDULED',
      earlySubmitted,
      stepsFor('INTERVIEW_SCHEDULED', earlySubmitted),
    );
    result.RMS_D_EARLY_NO_SHOW_ID = await createInterview(
      tx,
      earlyApp,
      new Date(now - 22 * minute),
      new Date(now - 2 * minute),
    );

    // Ended 90 minutes ago: NO_SHOW is allowed after candidate ABSENT (200).
    const lateJob = await createJob(tx, `Module D no-show ${cvId.slice(0, 8)}`, new Date(now));
    const lateSubmitted = new Date(now - 10 * minute);
    const lateApp = await createApplication(
      tx,
      lateJob,
      'INTERVIEW_SCHEDULED',
      lateSubmitted,
      stepsFor('INTERVIEW_SCHEDULED', lateSubmitted),
    );
    result.RMS_D_NO_SHOW_ID = await createInterview(
      tx,
      lateApp,
      new Date(now - 110 * minute),
      new Date(now - 90 * minute),
    );

    // SCREENING application with no interviews: HIRED 409, REJECTED requires internalReason.
    const rejectJob = await createJob(tx, `Module D rejection ${cvId.slice(0, 8)}`, new Date(now));
    const rejectSubmitted = new Date(now - 10 * minute);
    result.RMS_D_REJECTION_ID = await createApplication(
      tx,
      rejectJob,
      'SCREENING',
      rejectSubmitted,
      stepsFor('SCREENING', rejectSubmitted),
    );

    // SHORTLISTED application for ModuleCApiTest (explicitly addressed via env).
    const shortlistJob = await createJob(tx, `Module C shortlist ${cvId.slice(0, 8)}`, new Date(now));
    const shortlistSubmitted = new Date(now - 10 * minute);
    result.RMS_MODULE_C_APPLICATION_ID = await createApplication(
      tx,
      shortlistJob,
      'SHORTLISTED',
      shortlistSubmitted,
      stepsFor('SHORTLISTED', shortlistSubmitted),
    );

    // One unread notification for candidate.demo backed by a processed outbox event.
    const eventId = randomUUID();
    await tx.outboxEvent.create({
      data: {
        id: eventId,
        aggregateType: 'APPLICATION',
        aggregateId: mainApplicationId,
        eventType: 'application.status_changed',
        payload: { applicationId: mainApplicationId },
        status: 'DONE',
        attemptCount: 1,
        processedAt: new Date(now),
      },
    });
    const notificationId = randomUUID();
    await tx.notification.create({
      data: {
        id: notificationId,
        userId: candidate.id,
        eventId,
        title: 'Cập nhật hồ sơ ứng tuyển',
        content: 'Hồ sơ của bạn đã được nhà tuyển dụng xem xét.',
        targetType: 'APPLICATION',
        targetId: mainApplicationId,
        createdAt: new Date(now),
        readAt: null,
      },
    });
    result.RMS_D_NOTIFICATION_ID = notificationId;
    result.RMS_D_UI_NOTIFICATION_ID = notificationId;

    // 2020 cohort: one submitted application that reached INTERVIEW_SCHEDULED.
    const cohortPublished = new Date('2020-01-10T00:00:00.000Z');
    cohortJobId = await createJob(tx, `Module D cohort 2020 ${cvId.slice(0, 8)}`, cohortPublished);
    const cohortSubmitted = new Date('2020-01-15T00:00:00.000Z');
    await createApplication(
      tx,
      cohortJobId,
      'INTERVIEW_SCHEDULED',
      cohortSubmitted,
      stepsFor('INTERVIEW_SCHEDULED', cohortSubmitted),
    );
    result.RMS_D_COHORT_JOB_ID = cohortJobId;
    result.RMS_D_COMPANY_ID = company.id;
  });

  const payload = {
    RMS_D_INTERVIEW_ID: result.RMS_D_INTERVIEW_ID,
    RMS_D_APPLICATION_ID: result.RMS_D_APPLICATION_ID,
    RMS_D_EARLY_NO_SHOW_ID: result.RMS_D_EARLY_NO_SHOW_ID,
    RMS_D_NO_SHOW_ID: result.RMS_D_NO_SHOW_ID,
    RMS_D_REJECTION_ID: result.RMS_D_REJECTION_ID,
    RMS_D_NOTIFICATION_ID: result.RMS_D_NOTIFICATION_ID,
    RMS_D_UI_NOTIFICATION_ID: result.RMS_D_UI_NOTIFICATION_ID,
    RMS_D_COMPANY_ID: result.RMS_D_COMPANY_ID,
    RMS_D_COHORT_JOB_ID: result.RMS_D_COHORT_JOB_ID,
    RMS_MODULE_C_APPLICATION_ID: result.RMS_MODULE_C_APPLICATION_ID,
  };
  if (outFile) await writeFile(outFile, `${JSON.stringify(payload, null, 2)}\n`);
  if (shellMode) {
    for (const [key, value] of Object.entries(payload)) console.log(`export ${key}=${value}`);
  } else {
    console.log(JSON.stringify(payload, null, 2));
  }
} finally {
  await db.$disconnect();
}
