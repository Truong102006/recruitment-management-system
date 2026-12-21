import {
  Body,
  Controller,
  Get,
  Header,
  Headers,
  HttpCode,
  Inject,
  Param,
  ParseUUIDPipe,
  Post,
  Query,
} from '@nestjs/common';
import type { Actor } from '../../../../../../libs/contracts/backend';
import { CurrentActor } from '../../../common/decorators/actor.decorator';
import {
  CancelInterviewDto,
  InterviewListQuery,
  RescheduleInterviewDto,
  RespondInterviewDto,
  ScheduleInterviewDto,
} from '../dto/interview.dto';
import { InterviewService } from '../services/interview.service';

@Controller()
export class InterviewsController {
  constructor(@Inject(InterviewService) private readonly interviews: InterviewService) {}

  @Get('interviews')
  list(@CurrentActor() actor: Actor, @Query() query: InterviewListQuery) {
    return this.interviews.list(actor, query);
  }

  @Get('interviews/:id')
  detail(@CurrentActor() actor: Actor, @Param('id', ParseUUIDPipe) id: string) {
    return this.interviews.detail(actor, id);
  }

  @Get('applications/:id/interviews')
  listForApplication(@CurrentActor() actor: Actor, @Param('id', ParseUUIDPipe) id: string) {
    return this.interviews.list(actor, {}, id);
  }

  @Post('applications/:id/interviews')
  propose(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Headers('idempotency-key') key: string | undefined,
    @Body() dto: ScheduleInterviewDto,
  ) {
    return this.interviews.propose(actor, id, dto, key);
  }

  @Post('interviews/:id/respond')
  @HttpCode(200)
  respond(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() dto: RespondInterviewDto,
  ) {
    return this.interviews.respond(actor, id, dto);
  }

  @Post('interviews/:id/reschedule')
  reschedule(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() dto: RescheduleInterviewDto,
  ) {
    return this.interviews.reschedule(actor, id, dto);
  }

  @Post('interviews/:id/cancel')
  @HttpCode(200)
  cancel(
    @CurrentActor() actor: Actor,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() dto: CancelInterviewDto,
  ) {
    return this.interviews.cancel(actor, id, dto);
  }

  @Post('interviews/:id/join')
  @HttpCode(200)
  @Header('Cache-Control', 'no-store')
  join(@CurrentActor() actor: Actor, @Param('id', ParseUUIDPipe) id: string) {
    return this.interviews.join(actor, id);
  }
}
