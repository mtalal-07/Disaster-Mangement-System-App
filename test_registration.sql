-- Test 1: Check if we can insert a test user profile
-- This simulates what the app does during registration

-- First, let's see what's in the users table
SELECT id, email, name, phone, created_at FROM users LIMIT 5;

-- Test 2: Try inserting a test profile (this will fail if RLS is blocking it)
-- Note: This uses the anon key context, so it should work if policies are correct
INSERT INTO users (id, email, name, phone) 
VALUES (gen_random_uuid(), 'test-registration@example.com', 'Test User', '1234567890')
RETURNING id, email, name, phone, created_at;

-- Test 3: Check the users table again
SELECT COUNT(*) as total_users FROM users;

-- Test 4: Check for any errors in the logs
-- (This depends on your Supabase plan - may not be available)
