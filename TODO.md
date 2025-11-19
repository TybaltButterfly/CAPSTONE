# Login 500 Error Fix Plan

## Current Status
- Backend: Running on http://localhost:8081
- Frontend: Running on http://localhost:3000
- Error: POST /api/auth/session returns 500 Internal Server Error

## Root Cause Analysis
The 500 error occurs because `BadCredentialsException` and other authentication exceptions are not properly handled in the `AuthController.login()` method, causing them to bubble up as unhandled runtime exceptions.

## Files to Fix
1. `CTU_DB_API/src/main/kotlin/com/kapston/CTU_DB_API/controller/AuthController.kt`
2. `CTU_DB_API/src/main/kotlin/com/kapston/CTU_DB_API/service/implementation/UserServiceImpl.kt` (if needed)

## Step-by-Step Fix Plan

### Step 1: Add Proper Exception Handling to AuthController
- [ ] Modify `AuthController.login()` method to catch `BadCredentialsException` and return 401
- [ ] Add logging for debugging authentication failures
- [ ] Ensure other exceptions are handled appropriately

### Step 2: Test Database Connection
- [ ] Verify PostgreSQL database is running and accessible
- [ ] Check application.properties database configuration
- [ ] Test user lookup functionality

### Step 3: Verify User Data
- [ ] Ensure test users exist in database with correct passwords
- [ ] Check user status is ACTIVE
- [ ] Verify password hashing is working correctly

### Step 4: Test Authentication Flow
- [ ] Test with valid credentials
- [ ] Test with invalid credentials (should return 401, not 500)
- [ ] Test with non-existent user
- [ ] Test with inactive user account

### Step 5: Check JWT Token Generation
- [ ] Verify JWT utilities are working correctly
- [ ] Check token storage in database
- [ ] Test cookie creation and setting

## Expected Results After Fix
- Valid login: Returns 200 with LoginResponse JSON
- Invalid credentials: Returns 401 Unauthorized
- Server errors: Returns 500 with proper error logging
- No more 500 errors for authentication failures

## Testing Commands
```bash
# Test valid login
curl -X POST http://localhost:8081/api/auth/session \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@admin.com","password":"admin123"}' \
  --cookie-jar cookies.txt

# Test invalid login
curl -X POST http://localhost:8081/api/auth/session \
  -H "Content-Type: application/json" \
  -d '{"email":"wrong@email.com","password":"wrongpass"}'
