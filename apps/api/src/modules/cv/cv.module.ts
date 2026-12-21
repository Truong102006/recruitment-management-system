import { Module, ServiceUnavailableException } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import os from 'node:os';
import path from 'node:path';
import type { IdentityCandidatePort, OutboxPort } from '../../../../../libs/contracts/backend';
import { PORTS } from '../../../../../libs/contracts/backend';
import type { ParameterizedSqlClient } from '../../../../../libs/platform/database/sql-client';
import { TransactionSql } from '../../../../../libs/platform/database/sql-client';
import type {
  ManagedUnitOfWork,
  UnitOfWork,
} from '../../../../../libs/platform/database/unit-of-work';
import { UNIT_OF_WORK } from '../../../../../libs/platform/database/unit-of-work';
import { PdfSafetyInspector } from '../../../../../libs/platform/scanner/pdf-safety.inspector';
import { LocalQuarantineStore } from '../../../../../libs/platform/storage/local-quarantine.store';
import { S3QuarantineStore } from '../../../../../libs/platform/storage/s3-quarantine.store';
import { PostgresQuarantineStore } from '../../../../../libs/platform/storage/postgres-quarantine.store';
import { PrismaService } from '../../common/prisma/prisma.service';
import { IdentityModule } from '../identity/identity.module';
import { CompanyModule } from '../company/company.module';
import { CvController, LOCAL_CV_STORE } from './controllers/cv.controller';
import { PrismaCvRepository } from './cv.repository';
import {
  CvWarehouseService,
  type CvSafetyInspector,
  type QuarantineStore,
} from './cv-warehouse.service';

const CV_SQL = Symbol('cv.transaction-sql');
const CV_OUTBOX = Symbol('cv.optional-outbox');
const CV_STORE = Symbol('cv.quarantine-store');
const CV_INSPECTOR = Symbol('cv.safety-inspector');

const unavailableOutbox: OutboxPort = {
  append: async () => {
    throw new ServiceUnavailableException('BE3 provider is not connected');
  },
};

function useS3Storage(config: ConfigService): boolean {
  const driver = (config.get<string>('CV_STORAGE_DRIVER') ?? '').trim().toLowerCase();
  if (driver === 'local' || driver === 'postgres') return false;
  const endpoint = (config.get<string>('S3_ENDPOINT') ?? '').trim();
  const bucket = (config.get<string>('S3_BUCKET') ?? '').trim();
  return Boolean(endpoint && bucket);
}

@Module({
  imports: [IdentityModule, CompanyModule],
  controllers: [CvController],
  providers: [
    {
      provide: CV_SQL,
      useFactory: (uow: UnitOfWork) =>
        new TransactionSql(uow as ManagedUnitOfWork<ParameterizedSqlClient>),
      inject: [UNIT_OF_WORK],
    },
    {
      provide: PrismaCvRepository,
      useFactory: (sql: TransactionSql) => new PrismaCvRepository(sql),
      inject: [CV_SQL],
    },
    {
      provide: CV_OUTBOX,
      useFactory: (port?: OutboxPort) => port ?? unavailableOutbox,
      inject: [{ token: PORTS.outbox, optional: true }],
    },
    {
      provide: LOCAL_CV_STORE,
      useFactory: (
        config: ConfigService,
        prisma: PrismaService,
      ): LocalQuarantineStore | PostgresQuarantineStore | undefined => {
        if (useS3Storage(config)) return undefined;
        const rootDir =
          (config.get<string>('CV_LOCAL_STORAGE_DIR') ?? '').trim() ||
          path.join(os.tmpdir(), 'rms-cv-storage');
        const signingSecret =
          config.get<string>('environment.sessionSecret') ||
          config.get<string>('SESSION_SECRET') ||
          'default_session_secret_for_development_min_32_chars';
        const publicBaseUrl = (config.get<string>('CV_PUBLIC_BASE_URL') ?? '').trim();
        if ((config.get<string>('CV_STORAGE_DRIVER') ?? '').trim().toLowerCase() === 'postgres') {
          return new PostgresQuarantineStore(prisma, { signingSecret, publicBaseUrl });
        }
        return new LocalQuarantineStore({ rootDir, signingSecret, publicBaseUrl });
      },
      inject: [ConfigService, PrismaService],
    },
    {
      provide: CV_STORE,
      useFactory: (
        config: ConfigService,
        localStore?: LocalQuarantineStore | PostgresQuarantineStore,
      ): QuarantineStore => {
        if (!useS3Storage(config) && localStore) {
          return localStore;
        }
        const endpoint = (config.get<string>('S3_ENDPOINT') ?? '').trim();
        const bucket = (config.get<string>('S3_BUCKET') ?? '').trim();
        const region = (config.get<string>('S3_REGION') ?? 'us-east-1').trim();
        const accessKeyId = (config.get<string>('S3_ACCESS_KEY_ID') ?? '').trim();
        const secretAccessKey = (config.get<string>('S3_SECRET_ACCESS_KEY') ?? '').trim();
        const nodeEnv = config.get<string>('environment.nodeEnv') ?? 'development';
        return new S3QuarantineStore({
          endpoint,
          region,
          bucket,
          accessKeyId,
          secretAccessKey,
          autoCreateBucket: nodeEnv !== 'production',
        });
      },
      inject: [ConfigService, { token: LOCAL_CV_STORE, optional: true }],
    },
    {
      provide: CV_INSPECTOR,
      useFactory: (config: ConfigService): CvSafetyInspector => {
        const enabled =
          (config.get<string>('SCANNER_ENABLED') ?? '').trim().toLowerCase() === 'true';
        if (!enabled) {
          return new PdfSafetyInspector();
        }
        const host = (config.get<string>('SCANNER_HOST') ?? '127.0.0.1').trim();
        const port = parseInt(config.get<string>('SCANNER_PORT') ?? '3310', 10);
        return new PdfSafetyInspector({ clamav: { host, port } });
      },
      inject: [ConfigService],
    },
    {
      provide: CvWarehouseService,
      useFactory: (
        uow: UnitOfWork,
        identity: IdentityCandidatePort,
        repo: PrismaCvRepository,
        store: QuarantineStore,
        inspector: CvSafetyInspector,
        outbox: OutboxPort,
      ) => new CvWarehouseService(uow, identity, repo, store, inspector, outbox),
      inject: [
        UNIT_OF_WORK,
        PORTS.identityCandidate,
        PrismaCvRepository,
        CV_STORE,
        CV_INSPECTOR,
        CV_OUTBOX,
      ],
    },
  ],
  exports: [CvWarehouseService],
})
export class CvModule {}
