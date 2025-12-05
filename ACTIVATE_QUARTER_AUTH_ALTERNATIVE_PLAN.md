# Alternative Authentication Plan for Activate Quarter Endpoint

## Current Problem
- Activate quarter endpoint requires a JWT token for admin authentication.
- Request: Allow activation without token, but still authenticate ADMIN users.

## Proposed Solution Overview
- Use JWT authentication as primary.
- Add fallback authentication mechanism for activate quarter endpoint.
- Accept session or other authentication that recognizes ADMIN users without JWT.
- Adjust security configuration accordingly.

## Detailed Plan

### 1. Modify JwtAuthenticationFilter (or add new filter)
- If JWT token present:
  - Validate and set SecurityContext as usual.
- Else:
  - Check for a session cookie or alternative auth token.
  - Validate user role from session or other store.
  - If ADMIN, create Authentication token and set SecurityContext.

### 2. Adjust Security Configuration (SecurityConfig.kt)
- Change session management from STATELESS to IF_REQUIRED or ALWAYS:
  ```kotlin
  .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED) }
  ```
- Ensure CORS allows credentials and proper origins.
- Keep endpoint authorization:
  ```kotlin
  .requestMatchers(HttpMethod.PATCH, "/api/school-year/quarter/*/activate").hasRole("ADMIN")
  ```
- Add support for HttpSessionSecurityContextRepository if using Spring Session.

### 3. Controller Security
- Keep @PreAuthorize("hasRole('ADMIN')") on activate quarter endpoint.

### 4. Example Filter Snippet (Pseudo Kotlin)
```kotlin
override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
  val jwt = extractJwt(request)
  if (jwt != null) {
    // Token validation as before
  } else {
    // Fallback: check session cookie or other authentication
    val sessionUser = getUserFromSession(request)
    if (sessionUser != null && sessionUser.hasRole("ADMIN")) {
      val authToken = UsernamePasswordAuthenticationToken(sessionUser.id, null,
        listOf(SimpleGrantedAuthority("ROLE_ADMIN")))
      SecurityContextHolder.getContext().authentication = authToken
    }
  }
  filterChain.doFilter(request, response)
}
```

### 5. Security Considerations
- Securely manage session or alternate authentication.
- Review token/session expiration and revocation.
- Log authentication successes and failures.
- Test thoroughly to avoid unauthorized accesses.

---

## Implementation Status
The tasks described in this plan have been implemented successfully:

- JwtAuthenticationFilter.kt includes fallback authentication via session for ADMIN users.
- SecurityConfig.kt sets session management policy to `IF_REQUIRED` and properly secures the activate quarter endpoint requiring ADMIN role.
- SettingsController.kt has the activate quarter endpoint method secured with `@PreAuthorize("hasRole('ADMIN')")`.

This alternative authentication mechanism for the activate quarter endpoint is now functional and in use.
