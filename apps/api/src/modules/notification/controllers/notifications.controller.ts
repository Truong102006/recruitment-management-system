import {
  Controller,
  Get,
  Patch,
  Param,
  ParseUUIDPipe,
  Query,
  UseGuards,
  HttpCode,
  BadRequestException,
} from '@nestjs/common';
import { CurrentActor } from '../../../common/decorators/actor.decorator';
import { SessionGuard } from '../../../common/guards/session.guard';
import { CsrfGuard } from '../../../common/guards/csrf.guard';
import type { Actor } from '../../../../../../libs/contracts/backend';
import type { NotificationsPageResponse } from '../../../../../../libs/contracts/public';
import { NotificationService } from '../services/notification.service';

@Controller('notifications')
@UseGuards(SessionGuard, CsrfGuard)
export class NotificationsController {
  constructor(private readonly service: NotificationService) {}

  @Get()
  async getNotifications(
    @CurrentActor() actor: Actor,
    @Query('page') pageStr?: string,
    @Query('pageSize') pageSizeStr?: string,
  ): Promise<NotificationsPageResponse> {
    const page = this.paginationValue(pageStr, 1, 42_949_673);
    const pageSize = this.paginationValue(pageSizeStr, 20, 50);

    return this.service.listForUser(actor, page, pageSize);
  }

  @Patch(':id/read')
  @HttpCode(200)
  async markRead(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
  ): Promise<{ success: true }> {
    await this.service.markAsRead(actor, id);
    return { success: true };
  }

  private paginationValue(raw: string | undefined, fallback: number, max: number): number {
    if (raw === undefined) return fallback;
    if (!/^\d+$/.test(raw) || Number(raw) < 1 || Number(raw) > max) {
      throw new BadRequestException({
        code: 'VALIDATION_FAILED',
        message: 'Invalid notification pagination',
      });
    }
    return Number(raw);
  }
}
