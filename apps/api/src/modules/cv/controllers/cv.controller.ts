import {
  Body,
  Controller,
  Delete,
  Get,
  HttpCode,
  Inject,
  Logger,
  NotFoundException,
  Optional,
  Param,
  ParseUUIDPipe,
  Post,
  Put,
  Query,
  Req,
  Res,
  UnprocessableEntityException,
  UploadedFile,
  UseGuards,
  UseInterceptors,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import { IsOptional, IsString, IsUUID, MaxLength, MinLength } from 'class-validator';
import type { Request, Response } from 'express';
import type { Actor, CompanyAccessPort } from '../../../../../../libs/contracts/backend';
import { PORTS } from '../../../../../../libs/contracts/backend';
import type { LocalQuarantineStore } from '../../../../../../libs/platform/storage/local-quarantine.store';
import { CurrentActor } from '../../../common/decorators/actor.decorator';
import { PublicRoute } from '../../../common/decorators/public-route.decorator';
import { SessionGuard } from '../../../common/guards/session.guard';
import type { CvListItem } from '../cv.repository';
import {
  CvInputError,
  CvWarehouseService,
  MAX_CV_BYTES,
  hasPdfSignature,
  normalizeMimeType,
  normalizePdfFilename,
} from '../cv-warehouse.service';

export const LOCAL_CV_STORE = Symbol('cv.local-quarantine-store');

interface UploadedPdfFile {
  originalname: string;
  mimetype: string;
  size: number;
  buffer: Buffer;
}

class InitiateCvUploadDto {
  @IsString()
  @MinLength(1)
  @MaxLength(255)
  originalName!: string;
}

class UploadContentQueryDto {
  @IsUUID('4')
  attemptId!: string;
}

class DownloadQueryDto {
  @IsOptional()
  @IsUUID('4')
  companyId?: string;
}

export interface CvResponseDto {
  id: string;
  fileName: string;
  fileSize: number;
  fileUrl: string;
  status: string;
  isDefault: boolean;
  uploadedAt: string;
  applicationCount: number;
  referenced: boolean;
  versionNo: number;
  scanReason: string | null;
}

function decodeUploadedFilename(raw: string): string {
  if ([...raw].every((ch) => ch.charCodeAt(0) <= 127)) return raw;
  try {
    const bytes = Buffer.from(raw, 'latin1');
    return new TextDecoder('utf-8', { fatal: true }).decode(bytes);
  } catch {
    return raw;
  }
}

async function* singleChunk(buffer: Buffer): AsyncIterable<Uint8Array> {
  yield buffer;
}

function mapCvList(items: readonly CvListItem[]): CvResponseDto[] {
  const defaultReadyId = items.find((item) => item.status === 'READY')?.id ?? null;
  return items.map((item) => ({
    id: item.id,
    fileName: item.originalName,
    fileSize: item.sizeBytes,
    fileUrl: item.status === 'READY' ? `/api/cv/${item.id}/download` : '',
    status: item.status,
    isDefault: defaultReadyId !== null && item.id === defaultReadyId,
    uploadedAt: item.createdAt.toISOString(),
    applicationCount: item.applicationCount,
    referenced: item.referenced,
    versionNo: item.versionNo,
    scanReason: item.scanReason,
  }));
}

function rejectionMessage(reason: string | null): string {
  switch (reason) {
    case 'ENCRYPTED':
      return 'Tệp PDF được bảo vệ bằng mật khẩu. Vui lòng gỡ mật khẩu trước khi tải lên.';
    case 'MALWARE':
      return 'Tệp CV không vượt qua kiểm tra an toàn mã độc.';
    case 'CHECKSUM_MISMATCH':
      return 'Dữ liệu tệp CV không khớp checksum sau khi lưu trữ.';
    default:
      return 'Tệp PDF bị hỏng hoặc không đúng cấu trúc tiêu chuẩn.';
  }
}

@Controller()
@UseGuards(SessionGuard)
export class CvController {
  private readonly logger = new Logger(CvController.name);

  constructor(
    private readonly service: CvWarehouseService,
    @Inject(PORTS.companyAccess) private readonly companyAccess: CompanyAccessPort,
    @Optional()
    @Inject(LOCAL_CV_STORE)
    private readonly localStore?: Pick<LocalQuarantineStore, 'verifyToken' | 'readVersion'>,
  ) {}

  @Post('cv/uploads')
  initiate(@CurrentActor() actor: Actor, @Body() body: InitiateCvUploadDto) {
    return this.service.initiate(actor, body.originalName);
  }

  @Put('cv/:id/content')
  @HttpCode(200)
  uploadContent(
    @CurrentActor() actor: Actor,
    @Param('id', new ParseUUIDPipe({ version: '4' })) id: string,
    @Query() query: UploadContentQueryDto,
    @Req() req: Request,
  ) {
    const contentType = req.headers['content-type'] ?? '';
    return this.service.upload(actor, id, query.attemptId, contentType, req);
  }

  @Post('cv/:id/complete')
  @HttpCode(200)
  async complete(
    @CurrentActor() actor: Actor,
    @Param('id', new ParseUUIDPipe({ version: '4' })) id: string,
  ) {
    await this.service.assertOwned(actor, id);
    const outcome = await this.service.scan(id);
    const current = await this.service.assertOwned(actor, id);
    return { cvId: id, outcome, status: current.status };
  }

  @Get('cv')
  async listCanonical(@CurrentActor() actor: Actor): Promise<CvResponseDto[]> {
    return mapCvList(await this.service.list(actor));
  }

  @Get('candidate/cvs')
  async listCandidate(@CurrentActor() actor: Actor): Promise<CvResponseDto[]> {
    return mapCvList(await this.service.list(actor));
  }

  @Post('candidate/cvs')
  @UseInterceptors(
    FileInterceptor('file', {
      limits: { fileSize: MAX_CV_BYTES, files: 1 },
    }),
  )
  async uploadCandidateCv(
    @CurrentActor() actor: Actor,
    @UploadedFile() file: UploadedPdfFile | undefined,
  ): Promise<CvResponseDto> {
    if (!file) {
      throw new CvInputError('UNSUPPORTED_MEDIA_TYPE', 'A PDF file is required');
    }
    const originalName = normalizePdfFilename(decodeUploadedFilename(file.originalname));
    if (normalizeMimeType(file.mimetype) !== 'application/pdf') {
      throw new CvInputError('UNSUPPORTED_MEDIA_TYPE', 'PDF MIME type required');
    }
    if (file.size === 0 || file.buffer.byteLength === 0) {
      throw new CvInputError('UNSUPPORTED_MEDIA_TYPE', 'Empty CV');
    }
    if (file.size > MAX_CV_BYTES || file.buffer.byteLength > MAX_CV_BYTES) {
      throw new CvInputError('FILE_TOO_LARGE', 'CV exceeds 10 MiB');
    }
    if (!hasPdfSignature(file.buffer)) {
      throw new CvInputError('UNSUPPORTED_MEDIA_TYPE', 'PDF signature required');
    }

    const init = await this.service.initiate(actor, originalName);
    await this.service.upload(
      actor,
      init.cvId,
      init.attemptId,
      file.mimetype,
      singleChunk(file.buffer),
    );
    const outcome = await this.service.scan(init.cvId);
    const items = await this.service.list(actor);
    const created = mapCvList(items).find((item) => item.id === init.cvId);
    if (!created) {
      throw new NotFoundException('CV not found after upload');
    }
    if (outcome === 'REJECTED' || created.status === 'REJECTED') {
      throw new UnprocessableEntityException(rejectionMessage(created.scanReason));
    }
    return created;
  }

  @Get('cv/:id/download')
  downloadCanonical(
    @CurrentActor() actor: Actor,
    @Param('id', new ParseUUIDPipe({ version: '4' })) id: string,
    @Query() query: DownloadQueryDto,
  ) {
    return this.resolveDownload(actor, id, query.companyId);
  }

  @Get('candidate/cvs/:id/download')
  downloadCandidate(
    @CurrentActor() actor: Actor,
    @Param('id', new ParseUUIDPipe({ version: '4' })) id: string,
    @Query() query: DownloadQueryDto,
  ) {
    return this.resolveDownload(actor, id, query.companyId);
  }

  @Delete('cv/:id')
  @HttpCode(204)
  async deleteCanonical(
    @CurrentActor() actor: Actor,
    @Param('id', new ParseUUIDPipe({ version: '4' })) id: string,
  ): Promise<void> {
    await this.performDelete(actor, id);
  }

  @Delete('candidate/cvs/:id')
  @HttpCode(204)
  async deleteCandidate(
    @CurrentActor() actor: Actor,
    @Param('id', new ParseUUIDPipe({ version: '4' })) id: string,
  ): Promise<void> {
    await this.performDelete(actor, id);
  }

  @PublicRoute()
  @Get('cv/signed/:token')
  async downloadSignedLocal(@Param('token') token: string, @Res() res: Response): Promise<void> {
    if (!this.localStore) {
      throw new NotFoundException('Signed download not found');
    }
    const verified = this.localStore.verifyToken(token);
    if (!verified) {
      throw new NotFoundException('Signed download link is invalid or expired');
    }
    try {
      const bytes = await this.localStore.readVersion(verified.objectKey, verified.versionId);
      res.setHeader('Content-Type', 'application/pdf');
      res.setHeader('Content-Disposition', 'inline; filename="cv.pdf"');
      res.setHeader('X-Content-Type-Options', 'nosniff');
      res.setHeader('Cache-Control', 'private, no-store');
      res.status(200).send(Buffer.from(bytes));
    } catch {
      throw new NotFoundException('Signed download file not found');
    }
  }

  private async resolveDownload(
    actor: Actor,
    cvId: string,
    companyId?: string,
  ): Promise<{ url: string }> {
    const url = companyId
      ? await this.service.downloadForRecruiter(actor, cvId, companyId, this.companyAccess)
      : await this.service.download(actor, cvId);
    return { url };
  }

  private async performDelete(actor: Actor, cvId: string): Promise<void> {
    await this.service.requestDelete(actor, cvId);
    try {
      await this.service.deleteObject(cvId);
    } catch (err: unknown) {
      const errorName = err instanceof Error ? err.name : 'UnknownError';
      this.logger.warn(JSON.stringify({ event: 'cv.delete_object.deferred', cvId, errorName }));
    }
  }
}
