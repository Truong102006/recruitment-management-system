import { Controller, Get, Query } from '@nestjs/common';
import { IsISO8601, IsUUID, Matches, ValidateIf } from 'class-validator';
import type { Actor } from '../../../../../../libs/contracts/backend';
import { CurrentActor } from '../../../common/decorators/actor.decorator';
import { ReportingService } from '../services/reporting.service';

const ISO_TIMESTAMP = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,6})?(?:Z|[+-]\d{2}:\d{2})$/;

export class CohortQuery {
  @IsISO8601({ strict: true, strictSeparator: true })
  @Matches(ISO_TIMESTAMP)
  from!: string;

  @IsISO8601({ strict: true, strictSeparator: true })
  @Matches(ISO_TIMESTAMP)
  to!: string;

  @ValidateIf((_, value: unknown) => value !== undefined)
  @IsUUID()
  companyId?: string;

  @ValidateIf((_, value: unknown) => value !== undefined)
  @IsUUID()
  jobId?: string;
}

@Controller('statistics')
export class ReportingController {
  constructor(private readonly service: ReportingService) {}

  @Get()
  cohort(@CurrentActor() actor: Actor, @Query() query: CohortQuery) {
    return this.service.cohort(actor, query);
  }
}
