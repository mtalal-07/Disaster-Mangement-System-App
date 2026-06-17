# Supabase Connection Test

## Step 1: Verify Supabase Project is Active

Go to: https://app.supabase.com

1. Login to your Supabase account
2. Select project: **coqnlmlstaegkxhbcjzo**
3. Check if the project is **ACTIVE** (green status)

---

## Step 2: Run These SQL Tests in Supabase SQL Editor

Copy and paste each query one by one:

### Test 1: Check if tables exist
```sql
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public'
ORDER BY table_name;
```
**Expected Result**: Should show: users, disasters, helplines, help_requests, notifications

---

### Test 2: Check users table structure
```sql
SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;
```
**Expected Result**: Should show columns: id, name, email, phone, address, created_at, updated_at

---

### Test 3: Check RLS policies on users table
```sql
SELECT policyname, permissive, roles, qual, with_check
FROM pg_policies
WHERE tablename = 'users'
ORDER BY policyname;
```
**Expected Result**: Should show policies for INSERT, SELECT, UPDATE

---

### Test 4: Check if RLS is enabled
```sql
SELECT tablename, rowsecurity
FROM pg_tables
WHERE tablename = 'users';
```
**Expected Result**: Should show rowsecurity = true

---

### Test 5: Test direct insert (simulating app registration)
```sql
INSERT INTO users (id, email, name, phone) 
VALUES (gen_random_uuid(), 'supabase-test@example.com', 'Supabase Test', '1234567890')
RETURNING id, email, name, phone, created_at;
```
**Expected Result**: Should return the inserted row with all fields

---

### Test 6: Verify insert worked
```sql
SELECT COUNT(*) as total_users FROM users;
SELECT * FROM users WHERE email = 'supabase-test@example.com';
```
**Expected Result**: Should show the test user

---

### Test 7: Check Auth users
```sql
SELECT id, email, created_at FROM auth.users LIMIT 5;
```
**Expected Result**: Should show auth users (if any exist)

---

## Step 3: Verify API Key

1. Go to **Settings** → **API**
2. Copy the **Project URL**: Should be `https://coqnlmlstaegkxhbcjzo.supabase.co`
3. Copy the **anon/public key**: Should match the one in Constants.java

---

## Step 4: Test API Connection from Command Line

Run this command to test the REST API:

```bash
curl -X GET "https://coqnlmlstaegkxhbcjzo.supabase.co/rest/v1/users" \
  -H "apikey: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNvcW5sbWxzdGFlZ2t4aGJjanpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY2NzU4MzYsImV4cCI6MjA5MjI1MTgzNn0.yWw3WDEU1yPJNdzKBr23baGXOmdzA24JpYBBfLyEBKk" \
  -H "Content-Type: application/json"
```

**Expected Result**: Should return a JSON array of users (or empty array if no users)

---

## Step 5: Test Auth Signup API

```bash
curl -X POST "https://coqnlmlstaegkxhbcjzo.supabase.co/auth/v1/signup" \
  -H "apikey: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNvcW5sbWxzdGFlZ2t4aGJjanpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY2NzU4MzYsImV4cCI6MjA5MjI1MTgzNn0.yWw3WDEU1yPJNdzKBr23baGXOmdzA24JpYBBfLyEBKk" \
  -H "Content-Type: application/json" \
  -d '{"email":"api-test@example.com","password":"Test@12345"}'
```

**Expected Result**: Should return user object with id and access_token

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Tables don't exist | Run supabase_schema.sql in SQL Editor |
| RLS policies missing | Run fix_supabase_schema.sql in SQL Editor |
| API returns 401 | Check API key is correct in Constants.java |
| API returns 403 | Check RLS policies allow anonymous access |
| Insert fails | Check RLS policy allows INSERT for anon role |

---

## Report Results

After running these tests, report:
1. ✅ or ❌ for each test
2. Any error messages
3. The actual results you got

This will help identify exactly what's wrong with the Supabase connection.
