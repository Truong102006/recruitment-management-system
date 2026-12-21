import { Module } from '@nestjs/common';
import { TransactionSql } from '../../../../../libs/platform/database/sql-client';
import {
  UNIT_OF_WORK,
  type ManagedUnitOfWork,
} from '../../../../../libs/platform/database/unit-of-work';
import type { ParameterizedSqlClient } from '../../../../../libs/platform/database/sql-client';
import { SqlIdempotencyStore } from '../../../../../libs/platform/idempotency/sql-idempotency-store';
import { InterviewsController } from './controllers/interviews.controller';
import { InterviewService } from './services/interview.service';
import { PORTS } from '../../../../../libs/contracts/backend';
import { VIDEO_PORT } from '../../../../../libs/platform/video/video.port';
import { JitsiVideoAdapter } from '../../../../../libs/platform/video/jitsi-video.adapter';
import { PrismaInterviewRepository } from './repositories/prisma-interview.repository';
import { InterviewPolicy } from './policies/interview.policy';
import {
  InterviewLifecycleAdapter,
  InterviewSecurityAdapter,
  InterviewAdminAdapter,
  InterviewMembershipAdapter,
} from './ports/interview-ports.adapter';
import { NotificationModule } from '../notification/notification.module';

@Module({
  imports: [NotificationModule],
  controllers: [InterviewsController],
  providers: [
    InterviewService,
    {
      provide: SqlIdempotencyStore,
      useFactory: (unit: ManagedUnitOfWork<ParameterizedSqlClient>) =>
        new SqlIdempotencyStore(new TransactionSql(unit)),
      inject: [UNIT_OF_WORK],
    },
    PrismaInterviewRepository,
    InterviewPolicy,
    InterviewLifecycleAdapter,
    InterviewSecurityAdapter,
    InterviewAdminAdapter,
    InterviewMembershipAdapter,
    {
      provide: PORTS.interviewLifecycle,
      useExisting: InterviewLifecycleAdapter,
    },
    {
      provide: PORTS.interviewSecurity,
      useExisting: InterviewSecurityAdapter,
    },
    {
      provide: PORTS.interviewAdmin,
      useExisting: InterviewAdminAdapter,
    },
    {
      provide: PORTS.interviewMembership,
      useExisting: InterviewMembershipAdapter,
    },
    {
      provide: VIDEO_PORT,
      useFactory: () =>
        new JitsiVideoAdapter({
          domain: process.env.JITSI_DOMAIN || 'meet.jit.si',
          appId: process.env.JITSI_APP_ID || '',
          appSecret: process.env.JITSI_APP_SECRET || '',
        }),
    },
  ],
  exports: [
    PrismaInterviewRepository,
    InterviewPolicy,
    InterviewLifecycleAdapter,
    InterviewSecurityAdapter,
    InterviewAdminAdapter,
    InterviewMembershipAdapter,
    PORTS.interviewLifecycle,
    PORTS.interviewSecurity,
    PORTS.interviewAdmin,
    PORTS.interviewMembership,
    VIDEO_PORT,
  ],
})
export class InterviewModule {}
