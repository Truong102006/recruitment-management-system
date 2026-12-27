import { Inject, Injectable, Logger, Optional } from '@nestjs/common';
import { UNIT_OF_WORK, type UnitOfWork } from '../../../../libs/platform/database/unit-of-work';
import {
  PrismaEmailRepository,
  type EmailDeliveryRecord,
} from '../../../api/src/modules/notification/repositories/prisma-email.repository';
import { DeliveryRetryRules } from '../../../api/src/modules/notification/rules/delivery-retry.rules';
import { MAIL_PORT, type MailPort } from '../../../../libs/platform/mail/mail.port';
import type { WorkerConfig } from '../config/worker.config';

@Injectable()
export class EmailDeliveryJob {
  private readonly logger = new Logger(EmailDeliveryJob.name);

  constructor(
    @Inject(UNIT_OF_WORK)
    private readonly uow: UnitOfWork,
    private readonly emailRepo: PrismaEmailRepository,
    @Optional() @Inject(MAIL_PORT) private readonly mailPort?: MailPort,
  ) {}

  async runOnce(config: WorkerConfig): Promise<number> {
    if (!this.mailPort) {
      return 0;
    }

    let batch: { deliveries: EmailDeliveryRecord[]; leaseToken: string } | null = null;
    await this.uow.run(async (tx) => {
      batch = await this.emailRepo.claimBatch(
        config.emailBatchSize,
        config.leaseDurationMs,
        tx,
      );
    });

    if (!batch || (batch as { deliveries: EmailDeliveryRecord[]; leaseToken: string }).deliveries.length === 0) {
      return 0;
    }

    let sentCount = 0;
    const { deliveries, leaseToken } = batch as { deliveries: EmailDeliveryRecord[]; leaseToken: string };

    for (const delivery of deliveries) {
      try {
        const isResult = delivery.templateCode === 'APPLICATION_RESULT_HIRED' ||
          delivery.templateCode === 'APPLICATION_RESULT_REJECTED';
        const resultMessage = isResult
          ? await this.uow.run((tx) => this.emailRepo.publicResultMessage(delivery, tx))
          : undefined;
        // Send email outside DB transaction
        const result = await this.mailPort.send({
          deliveryId: delivery.id,
          recipient: delivery.recipientEmail,
          content: {
            kind: 'public',
            templateCode: delivery.templateCode,
            recipient: delivery.recipientEmail,
            subject: isResult ? 'Kết quả ứng tuyển' : 'Thông báo từ hệ thống tuyển dụng',
            variables: resultMessage !== undefined ? {
              'Kết quả': delivery.templateCode === 'APPLICATION_RESULT_HIRED' ? 'HIRED' : 'REJECTED',
              // The plain-text SMTP adapter writes variables directly to the DATA stream.
              'Thông điệp': resultMessage.replace(/\r\n?|\n/g, '\r\n').replace(/^\./gm, '..'),
            } : {
              deliveryId: delivery.id,
              userId: delivery.userId,
            },
          },
        });

        await this.uow.run(async (tx) => {
          await this.emailRepo.markSent(delivery.id, leaseToken, result.providerMessageId, tx);
        });
        sentCount++;
      } catch (error: unknown) {
        const errorMsg = error instanceof Error ? error.message : String(error);
        this.logger.error(`Error sending email delivery ${delivery.id}: ${errorMsg}`);
        const nextRetry = DeliveryRetryRules.calculateNextRetry(delivery.attemptCount);

        await this.uow.run(async (tx) => {
          if (nextRetry) {
            await this.emailRepo.scheduleRetry(
              delivery.id,
              leaseToken,
              nextRetry,
              errorMsg || 'EMAIL_SEND_FAILED',
              tx,
            );
          } else {
            await this.emailRepo.markFailed(
              delivery.id,
              leaseToken,
              errorMsg || 'EXCEEDED_MAX_ATTEMPTS',
              tx,
            );
          }
        });
      }
    }

    return sentCount;
  }
}
