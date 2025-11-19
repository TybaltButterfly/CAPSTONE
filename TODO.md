<<<<<<< HEAD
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
=======
# Fix Login Deserialization Error

## Problem
The login API is returning a 500 error with "Type definition error: [simple type, class com.kapston.CTU_DB_API.domain.dto.request.LoginRequest]". This indicates a Jackson deserialization failure when trying to bind the JSON request body to the LoginRequest data class.

## Root Cause Analysis
- The LoginRequest data class has @field: annotations for validation, which may be interfering with Jackson deserialization.
- The class includes a toEntity() method that is not used in the controller but may be causing issues.
- The GlobalExceptionHandler does not handle MethodArgumentNotValidException, which could lead to 500 errors for validation failures instead of proper 400 responses.

## Solution Steps
1. **Modify LoginRequest.kt**
   - Remove @field: prefixes from validation annotations
   - Remove the unused toEntity() method

2. **Update GlobalExceptionHandler.kt**
   - Add handler for MethodArgumentNotValidException to return proper 400 responses for validation errors

3. **Test the fix**
   - Attempt login with valid credentials
   - Verify that the request is properly deserialized and authentication proceeds

## Files to Edit
- CTU_DB_API/src/main/kotlin/com/kapston/CTU_DB_API/domain/dto/request/LoginRequest.kt
- CTU_DB_API/src/main/kotlin/com/kapston/CTU_DB_API/api/GlobalExceptionHandler.kt

## Expected Outcome
- Login requests should be properly deserialized
- Validation errors should return 400 Bad Request instead of 500 Internal Server Error
- Authentication should work correctly
>>>>>>> 7e1e08e7c1781a085f0c14e522845a9ed2927baa
