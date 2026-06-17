# Auto-Verification Feature - Testing Plan

## Test Environment Setup

### Prerequisites
- ✅ Android Studio installed
- ✅ Supabase project active
- ✅ SQL migration applied to database
- ✅ Latest app code compiled
- ✅ Test user accounts created

---

## Unit Testing

### Test Case 1: Disaster Model Verification Fields

**Objective:** Verify the Disaster model correctly handles verification fields

```java
@Test
public void testDisasterVerificationFields() {
    Disaster disaster = new Disaster();
    
    // Test setters
    disaster.setVerified(true);
    disaster.setVerifiedBy("SYSTEM");
    disaster.setVerifiedAt("2024-01-15 14:30:22");
    
    // Test getters
    assertTrue(disaster.isVerified());
    assertEquals("SYSTEM", disaster.getVerifiedBy());
    assertEquals("2024-01-15 14:30:22", disaster.getVerifiedAt());
}
```

**Expected Result:** ✅ All assertions pass

---

### Test Case 2: HelpRequest Model Verification Fields

**Objective:** Verify the HelpRequest model correctly handles verification fields

```java
@Test
public void testHelpRequestVerificationFields() {
    HelpRequest request = new HelpRequest();
    
    // Test setters
    request.setVerified(true);
    request.setVerifiedBy("SYSTEM");
    request.setVerifiedAt("2024-01-15 14:31:45");
    
    // Test getters
    assertTrue(request.isVerified());
    assertEquals("SYSTEM", request.getVerifiedBy());
    assertEquals("2024-01-15 14:31:45", request.getVerifiedAt());
}
```

**Expected Result:** ✅ All assertions pass

---

## Integration Testing

### Test Case 3: Report Disaster Auto-Verification

**Objective:** Verify that disaster reports are auto-verified on submission

**Setup:**
1. Login to app with test user account
2. Have test account created in database

**Steps:**
```
1. Navigate to "Report Disaster"
2. Fill in form:
   - Disaster Type: Flood
   - Description: Water level rising rapidly in downtown area
   - Severity: High
3. Tap Submit
4. Wait for response
5. Check for success message
6. Verify database record
```

**Expected Results:**

✅ **App Side:**
- Success message appears: "Disaster reported and verified!"
- User directed back to home screen
- No errors in Logcat

✅ **Database Side:**
```sql
SELECT * FROM disasters 
WHERE reported_by = 'test_user_id' 
ORDER BY created_at DESC LIMIT 1;

Expected columns:
- is_verified = true
- verified_by = "SYSTEM"
- verified_at = CURRENT_TIMESTAMP
- status = "Active"
```

**Verification Query:**
```sql
SELECT 
    id, 
    disaster_type, 
    is_verified, 
    verified_by, 
    verified_at
FROM disasters 
WHERE is_verified = true 
ORDER BY verified_at DESC 
LIMIT 5;
```

---

### Test Case 4: Send Help Request Auto-Verification

**Objective:** Verify that help requests are auto-verified on submission

**Setup:**
1. Login to app with test user account
2. Have test account created in database

**Steps:**
```
1. Navigate to "Send Help Request"
2. Fill in form:
   - Message: Need urgent rescue - water level rising
3. Tap Send Help Request
4. Wait for response
5. Check for success message
6. Verify database record
```

**Expected Results:**

✅ **App Side:**
- Success message appears: "Help request sent and verified!"
- User directed back to home screen
- No errors in Logcat

✅ **Database Side:**
```sql
SELECT * FROM help_requests 
WHERE user_id = 'test_user_id' 
ORDER BY created_at DESC LIMIT 1;

Expected columns:
- is_verified = true
- verified_by = "SYSTEM"
- verified_at = CURRENT_TIMESTAMP
- status = "Pending"
```

**Verification Query:**
```sql
SELECT 
    id, 
    message, 
    is_verified, 
    verified_by, 
    verified_at
FROM help_requests 
WHERE is_verified = true 
ORDER BY verified_at DESC 
LIMIT 5;
```

---

### Test Case 5: Timestamp Format Validation

**Objective:** Verify timestamps are in correct format

**Setup:**
1. Submit disaster or help request
2. Query database

**Verification Query:**
```sql
SELECT 
    id,
    verified_at,
    EXTRACT(YEAR FROM verified_at) as year,
    EXTRACT(MONTH FROM verified_at) as month,
    EXTRACT(DAY FROM verified_at) as day
FROM disasters 
WHERE is_verified = true 
LIMIT 1;
```

**Expected Result:**
- Timestamp format: YYYY-MM-DD HH:MM:SS
- Year >= 2024
- Month between 1-12
- Day between 1-31
- Example: 2024-01-15 14:30:22

---

## UI Testing

### Test Case 6: User Messages Display

**Objective:** Verify correct success messages display to user

**Test Scenario A - Disaster Report:**
```
1. Report disaster
2. Check message text
```

**Expected:** 
- Message contains: "Disaster reported and verified"
- Message contains: "Authorities have been notified"
- Message type: Success (green color)

**Test Scenario B - Help Request:**
```
1. Send help request
2. Check message text
```

**Expected:**
- Message contains: "Help request sent and verified"
- Message contains: "Rescue team will contact you soon"
- Message type: Success (green color)

---

### Test Case 7: User Navigation After Verification

**Objective:** Verify correct user flow after verification

**Steps:**
```
1. Submit disaster/help request
2. See success message
3. Wait for page transition
4. Observe where user is directed
```

**Expected:**
- After 2 seconds, user is taken back to home/dashboard
- No errors or crashes
- User can perform other actions

---

## Database Testing

### Test Case 8: Bulk Verification Status Check

**Objective:** Verify all new submissions are marked verified

**Query:**
```sql
-- Count verified vs unverified disasters
SELECT 
    COUNT(*) as total,
    SUM(CASE WHEN is_verified = true THEN 1 ELSE 0 END) as verified,
    SUM(CASE WHEN is_verified = false THEN 1 ELSE 0 END) as unverified
FROM disasters;

-- Expected output:
-- All recent submissions should have is_verified = true
```

**Expected Result:**
- All new disasters have is_verified = true
- All new help_requests have is_verified = true

---

### Test Case 9: Verified By Field Validation

**Objective:** Verify all submissions show "SYSTEM" as verifier

**Query:**
```sql
SELECT 
    COUNT(*) as total,
    COUNT(CASE WHEN verified_by = 'SYSTEM' THEN 1 END) as system_verified,
    COUNT(CASE WHEN verified_by IS NULL THEN 1 END) as null_count
FROM disasters 
WHERE is_verified = true;
```

**Expected Result:**
- All verified records have verified_by = "SYSTEM"
- No NULL values in verified_by column

---

### Test Case 10: Index Performance Check

**Objective:** Verify indexes are working for performance

**Query:**
```sql
-- Check index on is_verified
SELECT * FROM disasters 
WHERE is_verified = true 
ORDER BY verified_at DESC 
LIMIT 10;
```

**Expected Result:**
- Query completes quickly
- Uses index (check EXPLAIN ANALYZE)
- Returns correct results

---

## Stress Testing

### Test Case 11: Multiple Rapid Submissions

**Objective:** Verify auto-verification works with multiple submissions

**Steps:**
```
1. Create test loop (5-10 submissions)
2. Submit disaster/help request rapidly
3. Monitor database for verification
4. Check timestamps for accuracy
```

**Expected Results:**
- All submissions verify successfully
- Timestamps increase correctly
- No duplicate IDs
- No data corruption

**Verification Query:**
```sql
SELECT COUNT(*) as total_verified
FROM disasters 
WHERE is_verified = true
AND verified_at > NOW() - INTERVAL '5 minutes'
AND verified_by = 'SYSTEM';
```

---

### Test Case 12: Concurrent Submissions

**Objective:** Verify thread safety of verification process

**Steps:**
```
1. Use multiple test user accounts
2. Submit simultaneously from different devices
3. Check database for conflicts
4. Verify all are marked verified
```

**Expected Results:**
- All submissions successfully verified
- No conflicts or errors
- Each has unique ID
- Correct timestamps

---

## Edge Case Testing

### Test Case 13: Missing Location

**Objective:** Verify submissions work even if location fails

**Setup:**
1. Disable GPS on device
2. Try to submit

**Expected:**
- Submission may still succeed
- Latitude/longitude might be 0 or empty
- Still marked as verified
- App handles gracefully

---

### Test Case 14: Null/Empty Fields

**Objective:** Verify handling of optional fields

**Scenarios:**
- Empty description
- Null severity
- Missing user_name

**Expected:**
- Submission succeeds if required fields present
- Verified fields still populated
- No errors in database

---

### Test Case 15: Timestamp Edge Cases

**Objective:** Verify timestamp handling in different scenarios

**Scenarios:**
- Submission at midnight
- Submission across day boundary
- Submission at different timezones

**Expected:**
- Correct timestamp recorded
- Format consistent
- Timezone handled properly

---

## Regression Testing

### Test Case 16: Existing Functionality Not Broken

**Objective:** Verify no existing features are broken

**Test Items:**
- [ ] User login still works
- [ ] User registration still works
- [ ] Dashboard loads correctly
- [ ] All other activities function
- [ ] Existing reports visible
- [ ] Admin functions work
- [ ] Map display works
- [ ] Notifications work

**Expected:** All existing features work as before

---

### Test Case 17: Data Migration Compatibility

**Objective:** Verify old submissions still work with new schema

**Steps:**
1. Query old (pre-verification) records
2. Verify they don't break new system
3. Update them with verification fields (optional)

**Query:**
```sql
-- Check old records
SELECT COUNT(*) FROM disasters 
WHERE created_at < '2024-01-15'
AND is_verified IS NULL;

-- Update them (optional)
UPDATE disasters 
SET is_verified = true, 
    verified_by = 'MIGRATION',
    verified_at = NOW()
WHERE is_verified IS NULL;
```

---

## Performance Testing

### Test Case 18: Query Performance

**Objective:** Verify new indexes improve performance

**Before Index:**
```sql
EXPLAIN ANALYZE 
SELECT * FROM disasters 
WHERE is_verified = true 
ORDER BY verified_at DESC;
-- Should show index usage
```

**Expected:**
- Query completes in <100ms
- Uses idx_disasters_verified index
- Uses idx_disasters_verified_at index

---

### Test Case 19: Data Retrieval Speed

**Objective:** Verify verified data retrieves quickly

**Benchmark:**
```
Query 1000 verified records → Should take < 1 second
Query 10000 verified records → Should take < 5 seconds
```

**Expected:**
- Fast response times
- No timeouts
- Efficient database usage

---

## Deployment Testing

### Test Case 20: Pre-Deployment Checklist

- [ ] All unit tests pass
- [ ] All integration tests pass
- [ ] Database migration successful
- [ ] App builds without errors
- [ ] No new warnings in build
- [ ] Testing on emulator complete
- [ ] Testing on real device complete
- [ ] Admin dashboard updated
- [ ] Documentation reviewed
- [ ] Rollback plan ready

---

## Test Results Summary

### Testing Template

```
TEST CASE: [Test Name]
Date: 2024-01-15
Tester: [Name]
Device: [Device Model, OS Version]
Status: ✅ PASS / ❌ FAIL / ⚠️ WARNING

Description:
[Test description]

Expected Result:
[What should happen]

Actual Result:
[What happened]

Comments:
[Any additional notes]

Screenshot/Log:
[Attach if needed]
```

---

## Test Execution Order

1. **Phase 1 - Unit Tests** (5 min)
   - Model tests (Cases 1-2)

2. **Phase 2 - Integration Tests** (15 min)
   - Disaster verification (Case 3)
   - Help request verification (Case 4)
   - Timestamp validation (Case 5)

3. **Phase 3 - UI Tests** (10 min)
   - Message display (Case 6)
   - Navigation (Case 7)

4. **Phase 4 - Database Tests** (10 min)
   - Bulk checks (Cases 8-10)

5. **Phase 5 - Stress Tests** (15 min)
   - Multiple submissions (Cases 11-12)

6. **Phase 6 - Edge Cases** (10 min)
   - Missing data (Cases 13-15)

7. **Phase 7 - Regression** (10 min)
   - Existing features (Cases 16-17)

8. **Phase 8 - Performance** (10 min)
   - Query speed (Cases 18-19)

9. **Phase 9 - Deployment** (5 min)
   - Final checklist (Case 20)

**Total Test Time: ~90 minutes**

---

## Test Evidence Collection

For each test, collect:
- [ ] Screenshots
- [ ] Database query results
- [ ] App logs (Logcat)
- [ ] Timestamps
- [ ] User feedback (if applicable)
- [ ] Performance metrics

---

## Sign-Off

| Role | Name | Date | Status |
|------|------|------|--------|
| QA Lead | | | ⬜ |
| Developer | | | ⬜ |
| Admin | | | ⬜ |
| Product | | | ⬜ |

---

**This comprehensive testing plan ensures auto-verification feature works perfectly! 🚀**
