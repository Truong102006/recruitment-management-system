# Java database migrations

`V1` through `V6` are byte-for-byte ports of the ordered SQL files in `prisma/migrations` at the migration start point. Prisma remains the schema writer during the transition. Spring Flyway is disabled by default and must only be enabled for a verified new database or the planned, backed-up handover. Do not run these versions against a populated Prisma database before the P0/P8 baseline and upgrade rehearsal.

`V7` mirrors Prisma migration `20261221162000_cloud_cv_object_storage`, which adds optional PostgreSQL PDF storage for the cloud demo. The NestJS driver is selected with `CV_STORAGE_DRIVER=postgres`. The corresponding Java storage driver remains to be implemented. The cloud database continues to use Prisma migration history during the transition.
