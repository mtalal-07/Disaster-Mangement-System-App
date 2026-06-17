-- Verify RLS is enabled on all tables
SELECT tablename, rowsecurity FROM pg_tables 
WHERE tablename IN ('users', 'disasters', 'helplines', 'help_requests')
ORDER BY tablename;

-- Test 1: Check users table structure
SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;

-- Test 2: Count existing users
SELECT COUNT(*) as total_users FROM users;

-- Test 3: Try inserting a test user (simulating app registration)
INSERT INTO users (id, email, name, phone) 
VALUES (gen_random_uuid(), 'final-test@example.com', 'Final Test', '1234567890')
RETURNING id, email, name, phone, created_at;

-- Test 4: Verify the insert worked
SELECT * FROM users WHERE email = 'final-test@example.com';

-- Test 5: Check helplines are populated
SELECT COUNT(*) as total_helplines FROM helplines;
SELECT name, type, phone_number FROM helplines LIMIT 5;

-- Test 6: Verify all tables exist
SELECT table_name FROM information_schema.tables 
WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
ORDER BY table_name;
