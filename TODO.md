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
