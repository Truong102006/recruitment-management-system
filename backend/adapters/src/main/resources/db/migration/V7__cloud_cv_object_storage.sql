-- Optional PostgreSQL-backed CV storage for cloud demos. Existing storage drivers are unchanged.
CREATE TABLE cv_object (
  object_key varchar(500) NOT NULL,
  version_id uuid NOT NULL,
  content bytea NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (object_key, version_id),
  CONSTRAINT ck_cv_object_size CHECK (octet_length(content) BETWEEN 1 AND 10485760)
);
