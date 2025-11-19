package com.kapston.CTU_DB_API.utility

import com.kapston.CTU_DB_API.CustomException.UnauthorizedException
import com.kapston.CTU_DB_API.service.abstraction.AuthenticationService
import com.kapston.CTU_DB_API.utility.JwtUtils
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val authenticationService: AuthenticationService,
    private val jwtUtils: JwtUtils
) : OncePerRequestFilter() {

    companion object {
        private val logger = org.slf4j.LoggerFactory.getLogger(JwtAuthenticationFilter::class.java)
    }

    private val publicEndpoints = listOf(
        "/api/auth/session",
        "/api/otp/verification",
        "/api/otp",
        "/api/users/reset-password",
        "/api/school-profile",
        "/api/school-year",
        "/api/school-year/active-quarter",
        "/api/school-year/quarter",
        "/api/welcome",
        "/swagger-ui",
        "/v3/api-docs"
    )

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val uri = request.requestURI
        val method = request.method
        val shouldSkip = publicEndpoints.any { uri.startsWith(it) }

        if (shouldSkip) {
            logger.debug("Skipping JWT filter for public endpoint: $method $uri")
        }

        return shouldSkip
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val filterStartTime = System.currentTimeMillis()

        // Skip JWT processing for public endpoints
        if (shouldNotFilter(request)) {
            filterChain.doFilter(request, response)
            return
        }

        try {
            val jwt = extractJwtFromCookie(request)

            jwt
                ?.takeIf { SecurityContextHolder.getContext().authentication == null }
                ?.let {
                    val tokenValidationStart = System.currentTimeMillis()
                    val isValid = authenticationService.validateAccessToken(it)
                    val tokenValidationTime = System.currentTimeMillis() - tokenValidationStart
                    // Performance logging removed for production

                    if (isValid) {
                        // Extract user ID and role from JWT
                        val userId = jwtUtils.getUserIdFromToken(it)
                        val role = jwtUtils.getRoleFromToken(it)

                        // Create authorities based on role
                        val authorities = listOf(SimpleGrantedAuthority("ROLE_${role}"))
                        logger.info("🔐 JWT Auth - User: $userId, Role: $role, Authorities: ${authorities.map { it.authority }}")

                        val authToken = UsernamePasswordAuthenticationToken(
                            userId, // principal is now userId instead of JWT
                            null,
                            authorities
                        )

                        authToken.details = WebAuthenticationDetailsSource().buildDetails(request)

                        SecurityContextHolder.getContext().authentication = authToken

                        // Performance logging removed for production
                    }
                }
        } catch (e: UnauthorizedException) {
            throw e
        }

        filterChain.doFilter(request, response)
    }

    private fun extractJwtFromCookie(request: HttpServletRequest): String? {
        return request.cookies?.find { it.name == "jwt" }?.value
    }
}
