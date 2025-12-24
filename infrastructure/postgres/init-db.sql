-- Growlyt Database Initialization Script
-- This script runs when the PostgreSQL container first initializes

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";  -- For text search

-- Grant privileges to growlyt user
GRANT ALL PRIVILEGES ON DATABASE growlyt TO growlyt;

-- Create schemas if needed (optional organization)
-- CREATE SCHEMA IF NOT EXISTS audit;
-- CREATE SCHEMA IF NOT EXISTS content;

-- Set default search path
ALTER DATABASE growlyt SET search_path TO public;

-- Set timezone
ALTER DATABASE growlyt SET timezone TO 'UTC';

-- Log completion
DO $$
BEGIN
    RAISE NOTICE 'Growlyt database initialized successfully';
END $$;
