import { Inject, Injectable, Logger, Optional } from '@nestjs/common';
import { UNIT_OF_WORK, type UnitOfWork } from '../../../../libs/platform/database/unit-of-work';
import {
  PrismaEmailRepository,
  type EmailDeliveryRecord,
} from '../../../api/src/modules/notification/repositories/prisma-email.repository';
import { PrismaOutboxRepository } from '../../../api/src/modules/notification/repositories/prisma-outbox.repository';
import { DeliveryRetryRules } from '../../../api/src/modules/notification/rules/delivery-retry.rules';
import { MAIL_PORT, type MailContent, type MailPort } from '../../../../libs/platform/mail/mail.port';
import {
  TokenEncryption,
  type EncryptedEnvelope,
} from '../../../../libs/platform/crypto/token-encryption';
import type { WorkerConfig } from '../config/worker.config';

const AUTH_TEMPLATES = new Set(['AUTH_VERIFY_EMAIL', 'AUTH_RESET_PASSWORD']);

@Injectable()
export class EmailDeliveryJob {
  private readonly logger = new Logger(EmailDeliveryJob.name);
  private readonly tokenEncryption = new TokenEncryption();

  constructor(
    @Inject(UNIT_OF_WORK)
    private readonly uow: UnitOfWork,
    private readonly emailRepo: PrismaEmailRepository,
    private readonly outboxRepo: PrismaOutboxRepository,
    @Optional() @Inject(MAIL_PORT) private readonly mailPort?: MailPort,
  ) {}

  private async buildContent(delivery: EmailDeliveryRecord): Promise<MailContent> {
    if (
      delivery.templateCode === 'APPLICATION_RESULT_HIRED' ||
      delivery.templateCode === 'APPLICATION_RESULT_REJECTED'
    ) {
      const message = await this.uow.run((tx) => this.emailRepo.publicResultMessage(delivery, tx));
      return {
        kind: 'public',
        templateCode: delivery.templateCode,
        recipient: delivery.recipientEmail,
        subject: 'Kết quả ứng tuyển',
        variables: {
          'Kết quả': delivery.templateCode === 'APPLICATION_RESULT_HIRED' ? 'HIRED' : 'REJECTED',
          // Escape leading dots for the plain-text SMTP DATA stream.
          'Thông điệp': message.replace(/\r\n?|\n/g, '\r\n').replace(/^\./gm, '..'),
        },
      };
    }
    if (!AUTH_TEMPLATES.has(delivery.templateCode)) {
      return {
        kind: 'public',
        templateCode: delivery.templateCode,
        recipient: delivery.recipientEmail,
        subject: 'Thông báo từ hệ thống tuyển dụng',
        variables: {
          deliveryId: delivery.id,
          userId: delivery.userId,
        },
      };
    }

    const isVerify = delivery.templateCode === 'AUTH_VERIFY_EMAIL';
    const expectedEventType = isVerify
      ? 'auth.verification_requested'
      : 'auth.password_reset_requested';
    const purpose = isVerify ? 'VERIFY_EMAIL' : 'RESET_PASSWORD';
    const event = await this.uow.run((tx) => this.outboxRepo.findEventPayload(delivery.eventId, tx));
    if (!event || event.eventType !== expectedEventType) {
      throw new Error('AUTH_EMAIL_EVENT_MISMATCH');
    }
    const payload = event.payload as {
      tokenId?: unknown;
      userId?: unknown;
      email?: unknown;
      encryptedEnvelope?: unknown;
    };
    const tokenId = typeof payload.tokenId === 'string' ? payload.tokenId : '';
    const userId = typeof payload.userId === 'string' ? payload.userId : '';
    const email = typeof payload.email === 'string' ? payload.email : '';
    if (
      !tokenId ||
      userId !== delivery.userId ||
      email !== delivery.recipientEmail ||
      payload.encryptedEnvelope === undefined
    ) {
      throw new Error('AUTH_EMAIL_EVENT_MISMATCH');
    }
    const envelope: EncryptedEnvelope =
      typeof payload.encryptedEnvelope === 'string'
        ? JSON.parse(payload.encryptedEnvelope)
        : (payload.encryptedEnvelope as EncryptedEnvelope);
    const token = this.tokenEncryption.decrypt(envelope, {
      tokenId,
      userId,
      purpose,
      eventId: delivery.eventId,
    });
    const webOrigin = (process.env.WEB_ORIGIN || 'http://127.0.0.1:5173').replace(/\/+$/, '');
    const path = isVerify ? '/verify-email' : '/reset-password';
    return {
      kind: 'auth',
      purpose: isVerify ? 'VERIFY' : 'RESET',
      recipient: delivery.recipientEmail,
      tokenMaterial: { token, email },
      link: `${webOrigin}${path}?token=${encodeURIComponent(token)}`,
    };
  }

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
        // Send email outside DB transaction
        const content = await this.buildContent(delivery);
        const result = await this.mailPort.send({
          deliveryId: delivery.id,
          recipient: delivery.recipientEmail,
          content,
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
