-- 操作日志表（PostgreSQL / 可用于 TimescaleDB 超表）
CREATE TABLE IF NOT EXISTS ops_log (
  id            BIGSERIAL PRIMARY KEY,
  ts            TIMESTAMPTZ NOT NULL DEFAULT now(),
  level         VARCHAR(10)  NOT NULL DEFAULT 'INFO',
  app           VARCHAR(64)  NOT NULL,
  module        VARCHAR(64)  NOT NULL,
  action        VARCHAR(64)  NOT NULL,
  tenant_id     VARCHAR(64),
  user_id       BIGINT,
  request_id    UUID,
  session_id    VARCHAR(128),
  ip            INET,
  method        VARCHAR(10),
  path          TEXT,
  status_code   INT,
  success       BOOLEAN,
  duration_ms   INT,
  error_code    VARCHAR(64),
  message       TEXT,
  stack         TEXT,
  extra         JSONB,
  tsv           tsvector GENERATED ALWAYS AS (
                  setweight(to_tsvector('simple', coalesce(message, '')), 'B')
                ||setweight(to_tsvector('simple', coalesce(extra::text, '')), 'D')
               ) STORED
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_ops_log_ts            ON ops_log (ts DESC);
CREATE INDEX IF NOT EXISTS idx_ops_log_user_ts       ON ops_log (user_id, ts DESC);
CREATE INDEX IF NOT EXISTS idx_ops_log_module_action ON ops_log (module, action, ts DESC);
CREATE INDEX IF NOT EXISTS idx_ops_log_request       ON ops_log (request_id);
CREATE INDEX IF NOT EXISTS idx_ops_log_tenant_ts     ON ops_log (tenant_id, ts DESC);
CREATE INDEX IF NOT EXISTS idx_ops_log_status_ts     ON ops_log (status_code, ts DESC);
CREATE INDEX IF NOT EXISTS idx_ops_log_duration_ts   ON ops_log (duration_ms DESC, ts DESC);
CREATE INDEX IF NOT EXISTS idx_ops_log_tsv           ON ops_log USING GIN (tsv);
CREATE INDEX IF NOT EXISTS idx_ops_log_extra_gin     ON ops_log USING GIN (extra jsonb_path_ops);

-- 可选：如果安装了 TimescaleDB，可将其转换为 hypertable
-- SELECT create_hypertable('ops_log', 'ts', if_not_exists => TRUE, migrate_data => TRUE);
-- ALTER TABLE ops_log SET (timescaledb.chunk_time_interval = INTERVAL '1 day');
-- ALTER TABLE ops_log SET (timescaledb.compress);
-- SELECT add_compression_policy('ops_log', INTERVAL '7 days');
-- SELECT add_retention_policy('ops_log', INTERVAL '180 days');



