-- Migration Script for Disaster Management System
-- Run this SQL in your Supabase SQL Editor to fix all issues

-- 1. Add user_name column to help_requests table if it doesn't exist
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'help_requests' AND column_name = 'user_name'
    ) THEN
        ALTER TABLE help_requests ADD COLUMN user_name TEXT;
    END IF;
END $$;

-- 2. Add user_name column to disasters table if it doesn't exist
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'disasters' AND column_name = 'user_name'
    ) THEN
        ALTER TABLE disasters ADD COLUMN user_name TEXT;
    END IF;
END $$;

-- 3. Update Row Level Security policies to allow anonymous access (for demo purposes)

-- Drop ALL existing policies first
DROP POLICY IF EXISTS "Allow anonymous inserts on help_requests" ON help_requests;
DROP POLICY IF EXISTS "Allow anonymous reads on help_requests" ON help_requests;
DROP POLICY IF EXISTS "Allow anonymous reads on helplines" ON helplines;
DROP POLICY IF EXISTS "Allow authenticated inserts on helplines" ON helplines;
DROP POLICY IF EXISTS "Allow anonymous reads on disasters" ON disasters;
DROP POLICY IF EXISTS "Allow anonymous inserts on disasters" ON disasters;
DROP POLICY IF EXISTS "Users can view their own help requests" ON help_requests;
DROP POLICY IF EXISTS "Users can create help requests" ON help_requests;
DROP POLICY IF EXISTS "Anyone can view helplines" ON helplines;
DROP POLICY IF EXISTS "Anyone can view disasters" ON disasters;
DROP POLICY IF EXISTS "Authenticated users can report disasters" ON disasters;
DROP POLICY IF EXISTS "Users can view their own profile" ON users;
DROP POLICY IF EXISTS "Users can update their own profile" ON users;
DROP POLICY IF EXISTS "Anyone can register" ON users;

-- Create permissive policies for help_requests
CREATE POLICY "Allow anonymous inserts on help_requests" ON help_requests
    FOR INSERT
    TO anon
    WITH CHECK (true);

CREATE POLICY "Allow anonymous reads on help_requests" ON help_requests
    FOR SELECT
    TO anon
    USING (true);

-- Create permissive policies for helplines
CREATE POLICY "Allow anonymous reads on helplines" ON helplines
    FOR SELECT
    TO anon
    USING (true);

CREATE POLICY "Allow authenticated inserts on helplines" ON helplines
    FOR INSERT
    TO authenticated
    WITH CHECK (true);

-- Create permissive policies for disasters
CREATE POLICY "Allow anonymous reads on disasters" ON disasters
    FOR SELECT
    TO anon
    USING (true);

CREATE POLICY "Allow anonymous inserts on disasters" ON disasters
    FOR INSERT
    TO anon
    WITH CHECK (true);

-- Create permissive policies for users
CREATE POLICY "Allow anonymous reads on users" ON users
    FOR SELECT
    TO anon
    USING (true);

CREATE POLICY "Allow anonymous inserts on users" ON users
    FOR INSERT
    TO anon
    WITH CHECK (true);

-- 4. Delete old sample data (India helplines)
DELETE FROM helplines;

-- 5. Insert Pakistan Emergency Helpline Numbers
INSERT INTO helplines (name, type, phone_number, latitude, longitude, address) VALUES
-- National Emergency Services
('Police Emergency (15)', 'Police', '15', 33.6844, 73.0479, 'Islamabad, Pakistan'),
('Rescue Services (1122)', 'Rescue', '1122', 33.6844, 73.0479, 'Punjab Emergency Service, Pakistan'),
('Fire Brigade (16)', 'Fire Station', '16', 33.6844, 73.0479, 'Islamabad Fire Services, Pakistan'),
('Ambulance (115)', 'Hospital', '115', 33.6844, 73.0479, 'Pakistan Medical Emergency Services'),

-- Provincial Emergency Services
('Punjab Rescue 1122', 'Rescue', '1122', 31.5204, 74.3587, 'Lahore, Punjab, Pakistan'),
('Sindh Rescue Service', 'Rescue', '1122', 24.8607, 67.0011, 'Karachi, Sindh, Pakistan'),
('KPK Rescue 1122', 'Rescue', '1122', 34.0151, 71.5249, 'Peshawar, KPK, Pakistan'),
('Balochistan Rescue', 'Rescue', '1122', 30.1780, 66.9697, 'Quetta, Balochistan, Pakistan'),

-- Major Hospitals
('PIMS Hospital Islamabad', 'Hospital', '051-9261170', 33.7294, 73.0931, 'G-8/3, Islamabad, Pakistan'),
('Aga Khan University Hospital', 'Hospital', '021-111-911-911', 24.8607, 67.0011, 'Stadium Road, Karachi, Pakistan'),
('Services Hospital Lahore', 'Hospital', '042-99203021', 31.5497, 74.3436, 'Jail Road, Lahore, Pakistan'),
('Lady Reading Hospital', 'Hospital', '091-9211401', 34.0082, 71.5785, 'Hayatabad, Peshawar, Pakistan'),

-- Disaster Management Authorities
('National Disaster Management Authority (NDMA)', 'Rescue', '051-9262262', 33.6844, 73.0479, 'Islamabad, Pakistan'),
('Provincial Disaster Management Authority - Punjab', 'Rescue', '042-99202205', 31.5204, 74.3587, 'Lahore, Pakistan'),
('Provincial Disaster Management Authority - Sindh', 'Rescue', '021-99211726', 24.8607, 67.0011, 'Karachi, Pakistan'),

-- Police Helplines
('Islamabad Police Control Room', 'Police', '15', 33.6844, 73.0479, 'Islamabad, Pakistan'),
('Lahore Police Control Room', 'Police', '15', 31.5204, 74.3587, 'Lahore, Pakistan'),
('Karachi Police Control Room', 'Police', '15', 24.8607, 67.0011, 'Karachi, Pakistan'),
('National Highway Patrol', 'Police', '130', 33.6844, 73.0479, 'Pakistan Highways'),

-- Special Helplines
('Women Helpline (1099)', 'Rescue', '1099', 33.6844, 73.0479, 'Pakistan Women Protection Services'),
('Child Protection Helpline', 'Rescue', '1098', 33.6844, 73.0479, 'Pakistan Child Protection Services'),
('Edhi Foundation Ambulance', 'Hospital', '115', 24.8607, 67.0011, 'Karachi, Pakistan (Nationwide Service)'),
('Chhipa Welfare Association', 'Hospital', '1020', 24.8607, 67.0011, 'Karachi, Pakistan');

-- 6. Verify the data
SELECT COUNT(*) as total_helplines FROM helplines;
SELECT type, COUNT(*) as count FROM helplines GROUP BY type;

-- ============================================================
-- Notifications table for admin broadcast alerts
-- Run this in your Supabase SQL Editor
-- ============================================================

CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    type TEXT DEFAULT 'General',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

ALTER TABLE notifications ENABLE ROW LEVEL SECURITY;

-- Allow admin (anon key) to insert and read notifications
CREATE POLICY "Allow anon reads on notifications" ON notifications
    FOR SELECT TO anon USING (true);

CREATE POLICY "Allow anon inserts on notifications" ON notifications
    FOR INSERT TO anon WITH CHECK (true);

-- Allow authenticated users to read notifications
CREATE POLICY "Allow authenticated reads on notifications" ON notifications
    FOR SELECT TO authenticated USING (true);

-- ============================================================
-- Make FK columns nullable so users without a DB account
-- (demo/admin) can still submit reports and help requests
-- Run this in your Supabase SQL Editor
-- ============================================================

-- Allow reported_by to be NULL in disasters
ALTER TABLE disasters ALTER COLUMN reported_by DROP NOT NULL;

-- Allow user_id to be NULL in help_requests  
ALTER TABLE help_requests ALTER COLUMN user_id DROP NOT NULL;

-- Allow anonymous UPDATE on disasters and help_requests (for admin status changes)
CREATE POLICY "Allow anon updates on disasters" ON disasters
    FOR UPDATE TO anon USING (true) WITH CHECK (true);

CREATE POLICY "Allow anon updates on help_requests" ON help_requests
    FOR UPDATE TO anon USING (true) WITH CHECK (true);

CREATE POLICY "Allow anon deletes on disasters" ON disasters
    FOR DELETE TO anon USING (true);

CREATE POLICY "Allow anon deletes on helplines" ON helplines
    FOR DELETE TO anon USING (true);

CREATE POLICY "Allow anon updates on helplines" ON helplines
    FOR UPDATE TO anon USING (true) WITH CHECK (true);
