-- Initial schema migrated from monolith V1
CREATE EXTENSION IF NOT EXISTS postgis;

-- simplified users table
CREATE TABLE IF NOT EXISTS users (
  id BIGSERIAL PRIMARY KEY,
  first_name VARCHAR(255),
  last_name VARCHAR(255),
  email VARCHAR(255) UNIQUE,
  created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE IF NOT EXISTS blocked_addresses (
  id BIGSERIAL PRIMARY KEY,
  address TEXT,
  normalized_address TEXT,
  block_reason TEXT,
  blocked_at TIMESTAMP DEFAULT now(),
  blocked_by VARCHAR(255),
  is_active BOOLEAN DEFAULT true
);

CREATE TABLE IF NOT EXISTS document_storage (
  id BIGSERIAL PRIMARY KEY,
  document_id VARCHAR(255),
  file_name VARCHAR(1024),
  content_type VARCHAR(255),
  size BIGINT,
  storage_path TEXT
);

CREATE TABLE IF NOT EXISTS document_uploads (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT,
  driver_id BIGINT,
  document_type VARCHAR(255),
  document_id VARCHAR(255),
  validation_status VARCHAR(20),
  validation_message TEXT,
  validation_confidence DOUBLE PRECISION,
  uploaded_at TIMESTAMP,
  validated_at TIMESTAMP
);
