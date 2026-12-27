import { IsIn, IsInt, IsString, IsUUID, Max, Min, ValidateIf } from 'class-validator';

export const ATTENDANCES = ['UNKNOWN', 'ATTENDED', 'ABSENT'] as const;
export const RECOMMENDATIONS = ['HIRE', 'HOLD', 'REJECT'] as const;
export const RESULTS = ['HIRED', 'REJECTED'] as const;
const MAX_WRITABLE_VERSION = 2_147_483_646;

export class VersionDto {
  @IsInt()
  @Min(0)
  @Max(MAX_WRITABLE_VERSION)
  version!: number;
}

export class AttendanceDto extends VersionDto {
  @IsUUID()
  participantId!: string;

  @IsIn(ATTENDANCES)
  attendance!: (typeof ATTENDANCES)[number];

  @ValidateIf((_, value: unknown) => value !== undefined)
  @IsString()
  reason?: string;
}

export class ScorecardDto {
  @IsInt()
  @Min(1)
  @Max(5)
  technicalScore!: number;

  @IsInt()
  @Min(1)
  @Max(5)
  communicationScore!: number;

  @IsInt()
  @Min(1)
  @Max(5)
  fitScore!: number;

  @IsIn(RECOMMENDATIONS)
  recommendation!: (typeof RECOMMENDATIONS)[number];

  @IsString()
  note!: string;

  @ValidateIf((_, value: unknown) => value !== undefined)
  @IsInt()
  @Min(0)
  @Max(MAX_WRITABLE_VERSION)
  version?: number;
}

export class NoShowDto extends VersionDto {
  @IsString()
  reason!: string;
}

class ResultChoiceDto extends VersionDto {
  @IsIn(RESULTS)
  result!: (typeof RESULTS)[number];
}

export class RecruiterResultDto extends ResultChoiceDto {
  @IsString()
  message!: string;

  @ValidateIf((_, value: unknown) => value !== undefined)
  @IsString()
  reason?: string;
}

export class PublishResultDto extends ResultChoiceDto {
  @IsString()
  publicMessage!: string;

  @ValidateIf((_, value: unknown) => value !== undefined)
  @IsString()
  internalReason?: string;
}
