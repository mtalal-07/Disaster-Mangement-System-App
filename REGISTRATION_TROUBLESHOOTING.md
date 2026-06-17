# Registration Function - Troubleshooting Guide

## Problem
Users see "Registration failed. Please try again." error when attempting to sign up.

## Root Causes Fixed

### 1. **Inadequate Error Logging**
- **Issue**: The original code didn't log the actual Supabase Auth API response, making it impossible to debug failures
- **Fix**: Added detailed logging to see:
  - The auth request body being sent
  - The exact response from Supabase Auth API
  - Error messages from the API
  - Missing fields in the response

### 2. **Missing Error Response Handling**
- **Issue**: If Supabase Auth API returned an error response, the code didn't check for it
- **Fix**: Added explicit checks for `error` and `error_description` fields in the JSON response

### 3. **Poor Input Validation**
- **Issue**: Special characters (quotes, backslashes) in email/password weren't properly escaped in JSON
- **Fix**: Added proper JSON string escaping:
  - First escape backslashes: `\` → `\\`
  - Then escape quotes: `"` → `\"`

### 4. **Incomplete Null Checks**
- **Issue**: Missing null checks for intermediate results
- **Fix**: Added validation for:
  - Empty auth responses
  - Null JSON objects
  - Missing user ID
  - Missing access token

## How to Debug

### View Logs
When users encounter the registration error, check the Android Logcat with tag `SupabaseService`:

```
adb logcat | grep -i SupabaseService
```

You'll see logs like:
- `PostAuth URL: https://coqnlmlstaegkxhbcjzo.supabase.co/auth/v1/signup`
- `PostAuth Response Code: 200` (or error code)
- `Auth API returned error: [error message]`

### Common Errors and Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| `Invalid email format` | Email validation failed on Supabase side | Ensure email format is valid |
| `Password too weak` | Password doesn't meet Supabase requirements | Use password with min 6 chars (or per Supabase settings) |
| `User already exists` | Email is already registered | Ask user to use different email or reset password |
| `Auth response missing 'user' field` | Supabase returned unexpected response format | Check if Supabase project is correctly configured |
| `Profile insertion returned empty response` | User created in Auth but failed to create profile | Check database permissions and USERS table status |

## Files Modified

1. **SupabaseService.java**
   - Enhanced `signUpUser()` method with comprehensive error handling
   - Enhanced `signInUser()` method with same improvements
   - Added proper JSON string escaping
   - Added detailed logging at each step

2. **SupabaseClient.java**
   - Improved `postAuth()` method logging
   - Better error messages with response codes

## Testing the Fix

1. **Test with valid credentials**:
   - Email: `test@example.com`
   - Password: `Test@12345`
   - Name: `Test User`
   - Phone: `1234567890`

2. **Check Logcat for detailed flow**:
   ```
   D/SupabaseService: Sending auth request to signup endpoint
   D/SupabaseClient: PostAuth Response Code: 200
   D/SupabaseService: Successfully authenticated user: [UUID]
   D/SupabaseService: Inserting user profile with userId: [UUID]
   D/SupabaseService: Profile Insert Response: [user_data]
   ```

3. **Verify in Supabase Dashboard**:
   - Check `Auth` section for new user
   - Check `users` table for user profile
   - Check user's `email_confirmed_at` status

## Additional Checks

1. **Verify Supabase Configuration**
   - Constants.SUPABASE_URL is correct
   - Constants.SUPABASE_ANON_KEY is valid
   - Auth is enabled in Supabase project

2. **Check Database Permissions**
   - Ensure `users` table has proper RLS policies
   - Anon users should be able to INSERT their own profiles

3. **Network Connectivity**
   - Ensure device has internet access
   - Check if firewall blocks Supabase domain

## Next Steps if Issues Persist

1. Export Logcat output showing the exact error
2. Check Supabase project auth settings
3. Verify database RLS policies allow profile insertion
4. Contact Supabase support if Auth API is unresponsive
