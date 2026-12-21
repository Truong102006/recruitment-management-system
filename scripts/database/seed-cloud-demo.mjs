import { PrismaClient } from '@prisma/client';
import bcrypt from 'bcryptjs';
import { createHash } from 'node:crypto';
import { readFile, mkdir, writeFile } from 'node:fs/promises';

// Additive fixtures. No reset, truncate, delete, or update of existing business records.
export const demoId = (key) => {
  const h = createHash('sha256').update(`rms-cloud-demo-v1:${key}`).digest('hex');
  return `d36e${h.slice(4, 8)}-${h.slice(8, 12)}-4${h.slice(13, 16)}-a${h.slice(17, 20)}-${h.slice(20, 32)}`;
};

function pdf(name) {
  const text = `BT /F1 18 Tf 60 750 Td (DEMO CLOUD - ${name}) Tj 0 -35 Td /F1 12 Tf (Synthetic CV for RMS demonstration only.) Tj 0 -25 Td (Skills: Java, TypeScript, React, PostgreSQL. Experience: 3 years.) Tj ET`;
  const objects = [
    '<< /Type /Catalog /Pages 2 0 R >>',
    '<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
    '<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>',
    '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>',
    `<< /Length ${Buffer.byteLength(text)} >>\nstream\n${text}\nendstream`,
  ];
  let content = '%PDF-1.4\n';
  const offsets = [0];
  for (let i = 0; i < objects.length; i++) {
    offsets.push(Buffer.byteLength(content));
    content += `${i + 1} 0 obj\n${objects[i]}\nendobj\n`;
  }
  const xref = Buffer.byteLength(content);
  content += `xref\n0 6\n0000000000 65535 f \n${offsets
    .slice(1)
    .map((o) => `${String(o).padStart(10, '0')} 00000 n \n`)
    .join('')}trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n${xref}\n%%EOF\n`;
  return Buffer.from(content);
}

const url = new URL(process.env.DATABASE_URL ?? '');
if (['localhost', '127.0.0.1', '[::1]'].includes(url.hostname))
  throw new Error('Cloud seed requires a cloud DATABASE_URL');
const apply = process.argv.includes('--apply');
const expectedHost = process.argv.find((arg) => arg.startsWith('--host='))?.slice(7);
if (apply && expectedHost !== url.hostname)
  throw new Error('Supply --host matching the configured cloud host');
const db = new PrismaClient();
const counts = async () =>
  Object.fromEntries(
    await Promise.all(
      [
        'userAccount',
        'company',
        'jobPost',
        'cvVersion',
        'application',
        'interview',
        'evaluation',
        'notification',
        'outboxEvent',
      ].map(async (model) => [model, await db[model].count()]),
    ),
  );

try {
  console.log(
    JSON.stringify({
      target: { host: url.hostname, database: url.pathname.slice(1) },
      apply,
      before: await counts(),
    }),
  );
  if (!apply) {
    console.log(
      'Plan: demo accounts and permissions, six companies, 36 jobs, PDF CVs in cloud PostgreSQL, application lifecycle, interviews, evaluations, notifications, audit and event retry fixtures. Use --apply --host=<configured host>.',
    );
  } else {
    let password = process.env.SEED_DEMO_PASSWORD;
    if (!password) {
      const privateEnv = await readFile('.env.local-demo', 'utf8');
      password = privateEnv
        .match(/^SEED_DEMO_PASSWORD=(.*)$/m)?.[1]
        ?.trim()
        .replace(/^"|"$/g, '');
    }
    if (!password || Buffer.byteLength(password) < 10 || Buffer.byteLength(password) > 72)
      throw new Error('Configure private SEED_DEMO_PASSWORD (10–72 bytes)');
    const passwordHash = await bcrypt.hash(password, 10);
    const now = new Date();
    const at = (days, minutes = 0) => new Date(now.getTime() + days * 86400000 + minutes * 60000);
    const report = {
      namespace: 'rms-cloud-demo-v1',
      generatedAt: now.toISOString(),
      host: url.hostname,
      database: url.pathname.slice(1),
      accounts: [],
      companies: [],
      jobs: [],
      scenarios: [],
      storage: 'postgres',
      synthetic: true,
    };
    await db.$transaction(
      async (tx) => {
        await tx.$executeRaw`SELECT pg_advisory_xact_lock(721031914)`;
        const users = {};
        const definitions = [
          ['admin', ['ADMIN']],
          ['owner', ['CANDIDATE', 'RECRUITER']],
          ['recruiter', ['CANDIDATE', 'RECRUITER']],
          ['interviewer', ['CANDIDATE', 'INTERVIEWER']],
          ['interviewer2', ['INTERVIEWER']],
          ['candidate', ['CANDIDATE']],
          ['candidate2', ['CANDIDATE']],
          ['candidate3', ['CANDIDATE']],
          ['outsider', ['CANDIDATE', 'RECRUITER']],
          ['locked', ['CANDIDATE']],
          ['unverified', ['CANDIDATE']],
          ['ownerpending', ['RECRUITER']],
          ['ownerrejected', ['RECRUITER']],
          ['ownersuspended', ['RECRUITER']],
          ['ownertransfer', ['RECRUITER']],
          ['transfermember', ['RECRUITER']],
        ];
        for (const [key, roles] of definitions) {
          const email = `${key}.demo@example.test`;
          const data = {
            passwordHash,
            fullName: `[DEMO CLOUD] ${key}`,
            status: key === 'locked' ? 'LOCKED' : 'ACTIVE',
            emailVerifiedAt: key === 'unverified' ? null : at(-30),
            lockedReason: key === 'locked' ? 'Synthetic locked-account scenario' : null,
          };
          // These reserved example.test identities are the only existing accounts whose password is reset.
          users[key] = await tx.userAccount.upsert({
            where: { email },
            create: { id: demoId(`user:${key}`), email, ...data },
            update: { passwordHash },
          });
          for (const role of roles)
            await tx.userRole.upsert({
              where: { userId_role: { userId: users[key].id, role } },
              create: { userId: users[key].id, role },
              update: {},
            });
          if (roles.includes('CANDIDATE'))
            await tx.candidateProfile.upsert({
              where: { userId: users[key].id },
              create: {
                userId: users[key].id,
                headline: 'Software Engineer - cloud demonstration',
                location: 'Hồ Chí Minh',
                phone: '0900000000',
                summary:
                  'Dữ liệu ứng viên giả lập phục vụ demo tuyển dụng. Java, React, TypeScript và PostgreSQL.',
              },
              update: {},
            });
          report.accounts.push({
            key,
            email,
            roles,
            id: users[key].id,
            status: users[key].status,
            verified: !!users[key].emailVerifiedAt,
          });
        }
        const skills = [];
        for (const name of [
          'Java',
          'Spring Boot',
          'React',
          'TypeScript',
          'PostgreSQL',
          'Docker',
          'Python',
          'Testing',
          'UI/UX',
          'English',
        ]) {
          skills.push(
            await tx.skill.upsert({
              where: { name },
              create: { id: demoId(`skill:${name}`), name, category: 'Cloud demo', active: true },
              update: {},
            }),
          );
        }
        for (const key of ['candidate', 'candidate2', 'candidate3'])
          for (const skill of skills.slice(0, 4)) {
            await tx.candidateSkill.upsert({
              where: { candidateId_skillId: { candidateId: users[key].id, skillId: skill.id } },
              create: { candidateId: users[key].id, skillId: skill.id },
              update: {},
            });
          }
        const companies = {};
        for (const [key, owner, state, index] of [
          ['main', 'owner', 'APPROVED', 1],
          ['other', 'outsider', 'APPROVED', 2],
          ['pending', 'ownerpending', 'PENDING', 3],
          ['rejected', 'ownerrejected', 'REJECTED', 4],
          ['suspended', 'ownersuspended', 'SUSPENDED', 5],
          ['transfer', 'ownertransfer', 'APPROVED', 6],
        ]) {
          const taxCode = `DEMO-CLOUD-${String(index).padStart(3, '0')}`;
          companies[key] = await tx.company.upsert({
            where: { taxCode },
            create: {
              id: demoId(`company:${key}`),
              taxCode,
              name: `[DEMO CLOUD] ${key === 'main' ? 'Talento Technology' : key.toUpperCase()}`,
              address: '123 Đường Demo, Hồ Chí Minh',
              description:
                'Doanh nghiệp giả lập để kiểm thử chức năng và phân quyền. Không phải doanh nghiệp thực.',
              website: 'https://example.test',
              createdBy: users[owner].id,
              approvalStatus: state,
              rejectionReason: ['REJECTED', 'SUSPENDED'].includes(state)
                ? 'Synthetic moderation scenario'
                : null,
            },
            update: {},
          });
          const members = [[owner, 'OWNER']];
          if (key === 'main')
            members.push(
              ['recruiter', 'RECRUITER'],
              ['interviewer', 'INTERVIEWER'],
              ['interviewer2', 'INTERVIEWER'],
            );
          if (key === 'transfer') members.push(['transfermember', 'RECRUITER']);
          for (const [member, role] of members)
            await tx.companyMembership.upsert({
              where: {
                companyId_userId: { companyId: companies[key].id, userId: users[member].id },
              },
              create: {
                companyId: companies[key].id,
                userId: users[member].id,
                role,
                active: true,
                permissions: [role === 'INTERVIEWER' ? 'INTERVIEWER' : 'RECRUITER'],
              },
              update: {},
            });
          report.companies.push({
            key,
            id: companies[key].id,
            taxCode,
            status: companies[key].approvalStatus,
          });
        }
        const jobs = [];
        const jobTitles = [
          'Java Spring Boot Engineer',
          'React Frontend Developer',
          'QA Automation Engineer',
          'PostgreSQL Data Engineer',
          'Product UI UX Designer',
          'Python Backend Engineer',
        ];
        for (let i = 0; i < 36; i++) {
          const company =
            i === 33 ? companies.suspended : i === 34 ? companies.other : companies.main;
          const status = i === 30 ? 'DRAFT' : i === 31 ? 'CLOSED' : 'PUBLISHED';
          const job = await tx.jobPost.upsert({
            where: { id: demoId(`job:${i}`) },
            create: {
              id: demoId(`job:${i}`),
              companyId: company.id,
              createdBy:
                i === 33
                  ? users.ownersuspended.id
                  : i === 34
                    ? users.outsider.id
                    : users.recruiter.id,
              title: `[DEMO CLOUD ${String(i + 1).padStart(2, '0')}] ${jobTitles[i % jobTitles.length]}`,
              description:
                'Vị trí demo tuyển dụng dành cho kỹ sư phát triển phần mềm. Công việc gồm thiết kế, xây dựng, kiểm thử và vận hành ứng dụng. Yêu cầu phối hợp nhóm, hiểu quy trình phát triển và giao tiếp rõ ràng. Đây là dữ liệu giả lập.',
              location: ['Hồ Chí Minh', 'Hà Nội', 'Đà Nẵng'][i % 3],
              headcount: 2 + (i % 5),
              jobType: ['FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP'][i % 4],
              workplaceMode: ['ON_SITE', 'HYBRID', 'REMOTE'][i % 3],
              salaryMin: i % 5 === 0 ? null : i % 2 ? 15000000 + i * 100000 : 1000 + i * 50,
              salaryMax: i % 5 === 0 ? null : i % 2 ? 35000000 + i * 100000 : 2500 + i * 50,
              currency: i % 5 === 0 ? null : i % 2 ? 'VND' : 'USD',
              status,
              publishedAt: status === 'DRAFT' ? null : at(-20),
              deadline: i === 32 ? at(-1) : at(60),
              closedAt: status === 'CLOSED' ? at(-1) : null,
              closeReason: status === 'CLOSED' ? 'Đã kết thúc đợt tuyển dụng demo' : null,
            },
            update: {},
          });
          jobs.push(job);
          for (const skill of skills.slice(i % 3, (i % 3) + 3))
            await tx.jobSkill.upsert({
              where: { jobId_skillId: { jobId: job.id, skillId: skill.id } },
              create: { jobId: job.id, skillId: skill.id },
              update: {},
            });
          report.jobs.push({ index: i, id: job.id, title: job.title, status: job.status });
        }
        const cvs = {};
        for (const key of ['candidate', 'candidate2', 'candidate3']) {
          cvs[key] = [];
          for (let v = 1; v <= 3; v++) {
            const cvId = demoId(`cv:${key}:${v}`),
              storageVersionId = demoId(`object:${key}:${v}`);
            const bytes = pdf(`${key} version ${v}`),
              objectKey = `cloud-demo-v1/${users[key].id}/${cvId}.pdf`;
            await tx.$executeRaw`INSERT INTO cv_object (object_key, version_id, content) VALUES (${objectKey}, ${storageVersionId}::uuid, ${bytes}) ON CONFLICT DO NOTHING`;
            const cv = await tx.cvVersion.upsert({
              where: { id: cvId },
              create: {
                id: cvId,
                candidateId: users[key].id,
                versionNo: 100 + v,
                originalName: `DEMO-${key}-CV-v${v}.pdf`,
                objectKey,
                storageVersionId,
                checksumSha256: createHash('sha256').update(bytes).digest('hex'),
                sizeBytes: BigInt(bytes.length),
                mimeType: 'application/pdf',
                status: 'READY',
                uploadExpiresAt: at(-14),
                createdAt: at(-15),
                readyAt: at(-14),
              },
              update: {},
            });
            cvs[key].push(cv);
          }
        }
        for (const [index, status] of ['PENDING_UPLOAD', 'REJECTED', 'DELETED'].entries()) {
          await tx.cvVersion.upsert({
            where: { id: demoId(`cv-state:${status}`) },
            create: {
              id: demoId(`cv-state:${status}`),
              candidateId: users.candidate.id,
              versionNo: 104 + index,
              originalName: `DEMO-${status}.pdf`,
              objectKey: `cloud-demo-v1/state/${status}.pdf`,
              status,
              uploadExpiresAt: at(1),
              scanReason: status === 'REJECTED' ? 'DEMO: PDF không đạt kiểm tra định dạng' : null,
              deletedAt: status === 'DELETED' ? at(-1) : null,
            },
            update: {},
          });
        }
        const scenarios = [
          ['submitted', 'SUBMITTED'],
          ['cv-pending', 'SCREENING'],
          ['shortlisted', 'SHORTLISTED'],
          ['proposal', 'SHORTLISTED', 'PROPOSED', 2],
          ['confirmed', 'INTERVIEW_SCHEDULED', 'CONFIRMED', 3],
          ['join-now', 'INTERVIEW_SCHEDULED', 'CONFIRMED', 0, -5],
          ['evaluation', 'INTERVIEW_SCHEDULED', 'CONFIRMED', 0, -120],
          ['ready-complete', 'INTERVIEW_SCHEDULED', 'CONFIRMED', 0, -240, true],
          ['interviewed', 'INTERVIEWED', 'COMPLETED', -3, 0, true],
          ['hired', 'HIRED', 'COMPLETED', -5, 0, true],
          ['rejected', 'REJECTED', 'COMPLETED', -7, 0, true],
          ['withdrawn', 'WITHDRAWN', 'CANCELLED', 5],
          ['expired', 'SHORTLISTED', 'EXPIRED', -2],
          ['declined', 'SHORTLISTED', 'DECLINED', 6],
          ['cancelled', 'SHORTLISTED', 'CANCELLED', 7],
          ['no-show', 'INTERVIEW_SCHEDULED', 'NO_SHOW', -1],
          ['replacement', 'INTERVIEW_SCHEDULED', 'CONFIRMED', 8],
          ['cv-approved', 'SCREENING'],
          ['cv-rejected', 'SCREENING'],
        ];
        for (let i = 0; i < scenarios.length; i++) {
          const [key, status, interviewStatus, day, minute = 0, scored = false] = scenarios[i];
          const candidate = users.candidate;
          const appId = demoId(`app:${key}`),
            final = ['HIRED', 'REJECTED'].includes(status);
          const original = cvs.candidate[0],
            current = key === 'cv-approved' ? cvs.candidate[1] : original;
          let path = ['SUBMITTED'];
          if (status !== 'SUBMITTED' && status !== 'WITHDRAWN') path.push('SCREENING');
          if (
            ['SHORTLISTED', 'INTERVIEW_SCHEDULED', 'INTERVIEWED', 'HIRED', 'REJECTED'].includes(
              status,
            )
          )
            path.push('SHORTLISTED');
          if (['INTERVIEW_SCHEDULED', 'INTERVIEWED', 'HIRED', 'REJECTED'].includes(status))
            path.push('INTERVIEW_SCHEDULED');
          if (['INTERVIEWED', 'HIRED', 'REJECTED'].includes(status)) path.push('INTERVIEWED');
          if (final || status === 'WITHDRAWN') path.push(status);
          const app = await tx.application.upsert({
            where: { id: appId },
            create: {
              id: appId,
              jobId: jobs[i].id,
              candidateId: candidate.id,
              originalCvVersionId: original.id,
              currentCvVersionId: current.id,
              candidateSnapshot: {
                name: candidate.fullName,
                email: candidate.email,
                phone: '0900000000',
                headline: 'Software Engineer',
              },
              status,
              version: path.length - 1,
              submittedAt: at(-12),
              updatedAt: at(-1),
              coverLetter: `Hồ sơ giả lập cho kịch bản ${key}. Mong muốn tham gia đội ngũ phát triển phần mềm.`,
              resultPublishedAt: final ? at(-1) : null,
              resultMessage: final
                ? status === 'HIRED'
                  ? 'Chúc mừng bạn đã trúng tuyển vị trí demo.'
                  : 'Cảm ơn bạn. Hồ sơ demo chưa phù hợp trong đợt tuyển này.'
                : null,
            },
            update: {},
          });
          for (let n = 0; n < path.length; n++) {
            const target = path[n],
              eventType =
                n === 0
                  ? 'SUBMIT'
                  : target === 'WITHDRAWN'
                    ? 'WITHDRAW'
                    : ['HIRED', 'REJECTED'].includes(target)
                      ? 'RESULT_PUBLISHED'
                      : target === 'INTERVIEW_SCHEDULED'
                        ? 'INTERVIEW_CONFIRMED'
                        : 'STATUS_CHANGE';
            await tx.applicationHistory.upsert({
              where: { id: demoId(`history:${key}:${n}`) },
              create: {
                id: demoId(`history:${key}:${n}`),
                applicationId: appId,
                candidateId: candidate.id,
                actorId: n === 0 || target === 'WITHDRAWN' ? candidate.id : users.recruiter.id,
                actorType: 'USER',
                eventType,
                fromStatus: n === 0 ? null : path[n - 1],
                toStatus: target,
                reason: `DEMO fixture ${key}: ${target}`,
                publicMessage: final && n === path.length - 1 ? app.resultMessage : null,
                aggregateVersion: n,
                createdAt: at(-12 + n),
              },
              update: {},
            });
          }
          const entry = {
            key,
            applicationId: appId,
            jobId: jobs[i].id,
            applicationStatus: app.status,
          };
          if (interviewStatus) {
            const intId = demoId(`interview:${key}`),
              start = at(day, minute),
              end = new Date(start.getTime() + 45 * 60000);
            const ended = ['COMPLETED', 'NO_SHOW'].includes(interviewStatus),
              cancelled = interviewStatus === 'CANCELLED';
            await tx.interview.upsert({
              where: { id: intId },
              create: {
                id: intId,
                applicationId: appId,
                createdBy: users.recruiter.id,
                startAt: start,
                endAt: end,
                status: interviewStatus,
                roomKey: `cloud-demo-v1-${key}`,
                expiresAt: new Date(start.getTime() - 3600000),
                roomAccessState: cancelled || ended ? 'REVOKED' : 'ACTIVE',
                completedAt: ended ? end : null,
                cancelledAt: cancelled ? at(-1) : null,
                cancelledBy: cancelled ? users.recruiter.id : null,
                cancelReason: cancelled ? 'Hủy lịch giả lập phục vụ demo' : null,
                outcomeReason:
                  interviewStatus === 'NO_SHOW' ? 'Ứng viên vắng mặt trong tình huống demo' : null,
              },
              update: {},
            });
            for (const [userId, role] of [
              [candidate.id, 'CANDIDATE'],
              [users.interviewer.id, 'INTERVIEWER'],
            ]) {
              const response =
                interviewStatus === 'PROPOSED'
                  ? 'PENDING'
                  : interviewStatus === 'DECLINED' && role === 'CANDIDATE'
                    ? 'DECLINED'
                    : 'ACCEPTED';
              const attended = scored
                ? 'ATTENDED'
                : interviewStatus === 'NO_SHOW' && role === 'CANDIDATE'
                  ? 'ABSENT'
                  : 'UNKNOWN';
              await tx.interviewParticipant.upsert({
                where: { interviewId_userId: { interviewId: intId, userId } },
                create: {
                  interviewId: intId,
                  userId,
                  participantRole: role,
                  response,
                  respondedAt: response === 'PENDING' ? null : at(-10),
                  attendance: attended,
                  attendanceReason: attended === 'ABSENT' ? 'Vắng mặt - dữ liệu demo' : null,
                  attendanceRecordedBy: attended !== 'UNKNOWN' ? users.recruiter.id : null,
                  attendanceRecordedAt: attended !== 'UNKNOWN' ? end : null,
                },
                update: {},
              });
              if (['CONFIRMED', 'COMPLETED', 'NO_SHOW'].includes(interviewStatus))
                await tx.interviewReservation.upsert({
                  where: { interviewId_userId: { interviewId: intId, userId } },
                  create: {
                    interviewId: intId,
                    userId,
                    startAt: start,
                    endAt: end,
                    releasedAt: ended ? end : null,
                    releaseReason: ended ? 'DEMO_COMPLETED' : null,
                  },
                  update: {},
                });
            }
            if (scored)
              await tx.evaluation.upsert({
                where: {
                  interviewId_interviewerId: {
                    interviewId: intId,
                    interviewerId: users.interviewer.id,
                  },
                },
                create: {
                  id: demoId(`evaluation:${key}`),
                  interviewId: intId,
                  interviewerId: users.interviewer.id,
                  technicalScore: status === 'REJECTED' ? 2 : 4,
                  communicationScore: 4,
                  fitScore: 4,
                  recommendation: status === 'REJECTED' ? 'REJECT' : 'HIRE',
                  internalNote:
                    'Phiếu đánh giá giả lập. Chỉ dùng demo, không phải đánh giá ứng viên thực.',
                  submittedAt: end,
                },
                update: {},
              });
            entry.interviewId = intId;
            if (key === 'replacement') {
              const replacementId = demoId('interview:replacement-proposal');
              await tx.interview.upsert({
                where: { id: replacementId },
                create: {
                  id: replacementId,
                  applicationId: appId,
                  createdBy: users.recruiter.id,
                  startAt: at(9),
                  endAt: at(9, 45),
                  expiresAt: at(8),
                  status: 'PROPOSED',
                  roomKey: 'cloud-demo-v1-replacement-proposal',
                  replacesInterviewId: intId,
                },
                update: {},
              });
              for (const [userId, participantRole] of [
                [candidate.id, 'CANDIDATE'],
                [users.interviewer.id, 'INTERVIEWER'],
              ])
                await tx.interviewParticipant.upsert({
                  where: { interviewId_userId: { interviewId: replacementId, userId } },
                  create: {
                    interviewId: replacementId,
                    userId,
                    participantRole,
                    response: 'PENDING',
                  },
                  update: {},
                });
              entry.replacementId = replacementId;
            }
          }
          if (key.startsWith('cv-')) {
            const state =
              key === 'cv-pending' ? 'PENDING' : key === 'cv-approved' ? 'APPROVED' : 'REJECTED';
            await tx.cvChangeRequest.upsert({
              where: { id: demoId(`cv-request:${key}`) },
              create: {
                id: demoId(`cv-request:${key}`),
                applicationId: appId,
                candidateId: candidate.id,
                newCvId: cvs.candidate[1].id,
                baseCvVersionId: original.id,
                applicationVersionAtRequest: app.version,
                status: state,
                reviewedBy: state !== 'PENDING' ? users.recruiter.id : null,
                reviewedAt: state !== 'PENDING' ? at(-1) : null,
                reason: state === 'REJECTED' ? 'Bản CV thay thế chưa đáp ứng yêu cầu demo' : null,
              },
              update: {},
            });
          }
          const eventId = demoId(`event:${key}`);
          const type = final
            ? 'application.result_published'
            : entry.interviewId
              ? 'interview.proposed'
              : 'application.submitted';
          const eventPayload = {
            demo: true,
            fixture: key,
            applicationId: appId,
            candidateId: candidate.id,
            ...(entry.interviewId
              ? {
                  interviewId: entry.interviewId,
                  interviewerIds: [users.interviewer.id],
                  startAt: at(day, minute).toISOString(),
                }
              : {}),
          };
          await tx.outboxEvent.upsert({
            where: { id: eventId },
            create: {
              id: eventId,
              aggregateType: entry.interviewId ? 'INTERVIEW' : 'APPLICATION',
              aggregateId: entry.interviewId ?? appId,
              eventType: type,
              payload: eventPayload,
              status: 'DONE',
              processedAt: now,
              aggregateVersion: app.version,
            },
            update: {},
          });
          for (const keyUser of [
            'candidate',
            'recruiter',
            ...(entry.interviewId ? ['interviewer'] : []),
          ])
            await tx.notification.upsert({
              where: { userId_eventId: { userId: users[keyUser].id, eventId } },
              create: {
                id: demoId(`notification:${key}:${keyUser}`),
                userId: users[keyUser].id,
                eventId,
                title: `[DEMO CLOUD] ${key}`,
                content: `Dữ liệu minh họa cho kịch bản ${key}. Mở để xem chi tiết và thử thao tác.`,
                targetType: entry.interviewId ? 'INTERVIEW' : 'APPLICATION',
                targetId: entry.interviewId ?? appId,
                readAt: i % 3 === 0 ? at(-1) : null,
              },
              update: {},
            });
          await tx.auditLog.upsert({
            where: { id: demoId(`audit:${key}`) },
            create: {
              id: demoId(`audit:${key}`),
              actorId: users.recruiter.id,
              action: 'demo.fixture.created',
              entityType: 'APPLICATION',
              entityId: appId,
              reason: `Synthetic cloud demo scenario: ${key}. Created directly by seed, not runtime evidence.`,
              traceId: demoId(`trace:${key}`),
            },
            update: {},
          });
          report.scenarios.push(entry);
        }
        for (const index of [19, 20, 21, 22, 34])
          await tx.savedJob.upsert({
            where: {
              candidateId_jobId: { candidateId: users.candidate.id, jobId: jobs[index].id },
            },
            create: { candidateId: users.candidate.id, jobId: jobs[index].id },
            update: {},
          });
        const failedId = demoId('event:retry');
        const proposal = report.scenarios.find((s) => s.key === 'proposal');
        await tx.outboxEvent.upsert({
          where: { id: failedId },
          create: {
            id: failedId,
            aggregateType: 'INTERVIEW',
            aggregateId: proposal.interviewId,
            eventType: 'interview.proposed',
            payload: {
              demo: true,
              interviewId: proposal.interviewId,
              candidateId: users.candidate.id,
              interviewerIds: [users.interviewer.id],
              startAt: at(2).toISOString(),
            },
            status: 'FAILED',
            attemptCount: 3,
            lastErrorCode: 'DEMO_SIMULATED_FAILURE',
          },
          update: {},
        });
        await tx.emailDelivery.upsert({
          where: {
            eventId_userId_templateCode: {
              eventId: failedId,
              userId: users.candidate.id,
              templateCode: 'INTERVIEW_PROPOSED',
            },
          },
          create: {
            id: demoId('mail:failed'),
            eventId: failedId,
            userId: users.candidate.id,
            recipientEmail: users.candidate.email,
            templateCode: 'INTERVIEW_PROPOSED',
            status: 'FAILED',
            attemptCount: 3,
            lastErrorCode: 'DEMO_NOT_SENT',
          },
          update: {},
        });
      },
      { timeout: 240000, maxWait: 10000 },
    );
    report.after = await counts();
    await mkdir('reports/cloud-demo', { recursive: true });
    await writeFile('reports/cloud-demo/manifest.json', JSON.stringify(report, null, 2) + '\n');
    console.log(
      JSON.stringify({
        success: true,
        accounts: report.accounts.length,
        companies: report.companies.length,
        jobs: report.jobs.length,
        scenarios: report.scenarios.length,
        after: report.after,
        manifest: 'reports/cloud-demo/manifest.json',
      }),
    );
  }
} catch (error) {
  console.error('Cloud demo seed failed:', error.code ?? error.name, error.meta?.target ?? '');
  if (error.message)
    console.error(error.message.replace(/postgres(?:ql)?:\/\/[^\s]+/g, '[REDACTED_DATABASE_URL]'));
  process.exitCode = 1;
} finally {
  await db.$disconnect();
}
