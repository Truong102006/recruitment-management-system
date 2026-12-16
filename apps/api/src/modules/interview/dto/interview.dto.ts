import {
  ArrayMaxSize,
  ArrayMinSize,
  IsArray,
  IsIn,
  IsInt,
  IsISO8601,
  IsString,
  IsUUID,
  Matches,
  Max,
  MaxLength,
  Min,
  ValidateIf,
} from 'class-validator';
import { INTERVIEW_STATUSES, type InterviewStatus } from '../../../../../../libs/contracts/public';

const dateWithOffset = /T\d{2}:\d{2}.*(?:Z|[+-]\d{2}:\d{2})$/;

export class ScheduleInterviewDto {
  @IsISO8601({ strict: true, strictSeparator: true })
  @Matches(dateWithOffset)
  startAt!: string;

  @IsISO8601({ strict: true, strictSeparator: true })
  @Matches(dateWithOffset)
  endAt!: string;

  @IsArray()
  @ArrayMinSize(1)
  @ArrayMaxSize(10)
  @IsUUID('all', { each: true })
  interviewerIds!: string[];
}

export class InterviewVersionDto {
  @IsInt()
  @Min(0)
  @Max(2147483647)
  interviewVersion!: number;
}

export class RespondInterviewDto extends InterviewVersionDto {
  @IsIn(['ACCEPTED', 'DECLINED'])
  response!: 'ACCEPTED' | 'DECLINED';
}

export class RescheduleInterviewDto extends ScheduleInterviewDto {
  @IsInt()
  @Min(0)
  @Max(2147483647)
  interviewVersion!: number;
}

export class CancelInterviewDto extends InterviewVersionDto {
  @IsString()
  @Matches(/\S/u)
  @MaxLength(1000)
  reason!: string;
}

export class InterviewListQuery {
  @ValidateIf((_, value) => value !== undefined)
  @IsUUID()
  companyId?: string;

  @ValidateIf((_, value) => value !== undefined)
  @IsIn(INTERVIEW_STATUSES)
  status?: InterviewStatus;

  @ValidateIf((_, value) => value !== undefined)
  @IsISO8601({ strict: true, strictSeparator: true })
  @Matches(dateWithOffset)
  from?: string;

  @ValidateIf((_, value) => value !== undefined)
  @IsISO8601({ strict: true, strictSeparator: true })
  @Matches(dateWithOffset)
  to?: string;
}
