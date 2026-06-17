-- Disaster Management System - Auto Verification Feature Migration
-- This script adds automatic verification fields to disasters and help_requests tables
-- Run this in your Supabase SQL Editor

-- Add verification fields to disasters table
ALTER TABLE disasters
ADD COLUMN IF NOT EXISTS is_verified BOOLEAN DEFAULT false,
ADD COLUMN IF NOT EXISTS verified_by TEXT,
ADD COLUMN IF NOT EXISTS verified_at TIMESTAMP WITH TIME ZONE;

-- Add verification fields to help_requests table
ALTER TABLE help_requests
ADD COLUMN IF NOT EXISTS is_verified BOOLEAN DEFAULT false,
ADD COLUMN IF NOT EXISTS verified_by TEXT,
ADD COLUMN IF NOT EXISTS verified_at TIMESTAMP WITH TIME ZONE;

-- Add user_name field to help_requests (for reference without FK lookup)
ALTER TABLE help_requests
ADD COLUMN IF NOT EXISTS user_name TEXT;

-- Add user_name field to disasters (for reference without FK lookup)
ALTER TABLE disasters
ADD COLUMN IF NOT EXISTS user_name TEXT;

-- Add address field to help_requests (for location reference)
ALTER TABLE help_requests
ADD COLUMN IF NOT EXISTS address TEXT;

-- Add address field to disasters (for location reference)
ALTER TABLE disasters
ADD COLUMN IF NOT EXISTS address TEXT;

-- Create index on is_verified for faster filtering
CREATE INDEX IF NOT EXISTS idx_disasters_verified ON disasters(is_verified);
CREATE INDEX IF NOT EXISTS idx_help_requests_verified ON help_requests(is_verified);

-- Create index on verified_at for sorting
CREATE INDEX IF NOT EXISTS idx_disasters_verified_at ON disasters(verified_at DESC);
CREATE INDEX IF NOT EXISTS idx_help_requests_verified_at ON help_requests(verified_at DESC);

-- Update existing records to be verified by system (optional - uncomment if needed)
-- UPDATE disasters SET is_verified = true, verified_by = 'SYSTEM', verified_at = NOW() WHERE is_verified = false;
-- UPDATE help_requests SET is_verified = true, verified_by = 'SYSTEM', verified_at = NOW() WHERE is_verified = false;

-- Add comments describing the new columns
COMMENT ON COLUMN disasters.is_verified IS 'Indicates if the disaster report has been verified by the system';
COMMENT ON COLUMN disasters.verified_by IS 'System or admin who verified the report (default: SYSTEM for auto-verification)';
COMMENT ON COLUMN disasters.verified_at IS 'Timestamp when the disaster report was verified';

COMMENT ON COLUMN help_requests.is_verified IS 'Indicates if the help request has been verified by the system';
COMMENT ON COLUMN help_requests.verified_by IS 'System or admin who verified the request (default: SYSTEM for auto-verification)';
COMMENT ON COLUMN help_requests.verified_at IS 'Timestamp when the help request was verified';

-- Verify the changes
SELECT 'Verification fields added successfully!' AS status;
