import { createHash } from 'node:crypto';
import {
  Body,
  Controller,
  Get,
  Headers,
  HttpCode,
  Param,
  ParseUUIDPipe,
  Patch,
  Post,
  Put,
} from '@nestjs/common';
import type { Actor } from '../../../../../../libs/contracts/backend';
import { CurrentActor } from '../../../common/decorators/actor.decorator';
import {
  AttendanceDto,
  NoShowDto,
  PublishResultDto,
  RecruiterResultDto,
  ScorecardDto,
  VersionDto,
} from '../dto/evaluation.dto';
import { EvaluationService } from '../services/evaluation.service';

@Controller()
export class EvaluationsController {
  constructor(private readonly service: EvaluationService) {}

  @Get('interviews/:id/evaluation-context')
  getContext(@CurrentActor() actor: Actor, @Param('id', ParseUUIDPipe) id: string) {
    return this.service.evaluationContext(actor, id);
  }

  @Patch('interviews/:id/attendance')
  recordAttendance(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: AttendanceDto,
  ) {
    return this.service.recordAttendance(actor, id, input);
  }

  @Get('interviews/:id/evaluation')
  getScorecard(@CurrentActor() actor: Actor, @Param('id', ParseUUIDPipe) id: string) {
    return this.service.ownScorecard(actor, id);
  }

  @Put('interviews/:id/evaluation')
  saveScorecard(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: ScorecardDto,
  ) {
    return this.service.saveScorecard(actor, id, input);
  }

  @Post('interviews/:id/complete')
  @HttpCode(200)
  complete(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: VersionDto,
  ) {
    return this.service.finish(actor, id, input.version, 'COMPLETED');
  }

  @Post('interviews/:id/no-show')
  @HttpCode(200)
  markNoShow(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: NoShowDto,
  ) {
    return this.service.finish(actor, id, input.version, 'NO_SHOW', input.reason);
  }

  @Get('applications/:id/evaluations')
  listScorecards(@CurrentActor() actor: Actor, @Param('id', ParseUUIDPipe) id: string) {
    return this.service.listScorecards(actor, id);
  }

  @Post('applications/:id/mark-interviewed')
  @HttpCode(200)
  markInterviewed(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: VersionDto,
  ) {
    return this.service.markInterviewed(actor, id, input.version);
  }

  @Post('applications/:id/result/preview')
  @HttpCode(200)
  preview(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: PublishResultDto,
  ) {
    return this.service.previewResult(actor, id, input);
  }

  // UI23 sends the application version but no Idempotency-Key.
  @Post('applications/:id/publish-result')
  @HttpCode(200)
  publishFromRecruiter(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() input: RecruiterResultDto,
    @Headers('idempotency-key') key?: string,
  ) {
    const { result, version, message, reason } = input;
    const requestKey =
      key ??
      createHash('sha256')
        .update(JSON.stringify([actor.userId, id, version, result, message, reason]))
        .digest('hex');
    return this.service.publishResult(
      actor,
      id,
      { result, version, publicMessage: message, internalReason: reason },
      requestKey,
    );
  }

  @Post('applications/:id/result')
  @HttpCode(200)
  publish(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Headers('idempotency-key') key: string,
    @Body() input: PublishResultDto,
  ) {
    return this.service.publishResult(actor, id, input, key);
  }
}
