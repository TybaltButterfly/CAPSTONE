package com.kapston.CTU_DB_API.controller

import com.kapston.CTU_DB_API.domain.dto.request.LoginRequest
import com.kapston.CTU_DB_API.domain.dto.response.LoginResponse
import com.kapston.CTU_DB_API.service.abstraction.AuthenticationService
import com.kapston.CTU_DB_API.service.abstraction.UserService
import com.kapston.CTU_DB_API.utility.JwtUtils
import com.kapston.CTU_DB_API.utility.CookieUtils
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["http://localhost:3000"], allowCredentials = "true")
class AuthController(
    private val userService: UserService,
    private val cookieUtils: CookieUtils,
    private val authenticationService: AuthenticationService,
    private val jwtUtils: JwtUtils,
) {
    private val logger = LoggerFactory.getLogger(AuthController::class.java)
    @PostMapping("/session")
    fun login(@Valid @RequestBody user: LoginRequest, response: HttpServletResponse): ResponseEntity<LoginResponse> {
        try {
            logger.info("🔐 Login attempt for email: ${user.email}")

            val userResponse = userService.authenticate(user)

            val accessToken = userResponse.authorization?.hashedAccessToken ?: throw RuntimeException("Authorization tokens are null")

            val cookie = cookieUtils.createJwtCookie(accessToken)
            response.addCookie(cookie)

            authenticationService.saveTokens(userResponse.authorization?.toEntity() ?: throw RuntimeException("Authorization tokens are null"))

            logger.info("✅ Login successful for user: ${user.email}")
            return ResponseEntity.status(HttpStatus.OK).body(userResponse)

        } catch (e: org.springframework.security.authentication.BadCredentialsException) {
            logger.warn("❌ Invalid credentials for email: ${user.email}")
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null)
        } catch (e: Exception) {
            logger.error("💥 Unexpected error during login for email: ${user.email}: ${e.javaClass.simpleName}: ${e.message}", e)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null)
        }
    }

    @PostMapping("/refresh")
    fun refresh(
//        @CookieValue("jwt") jwt: String,
        @RequestParam(required = true) userId: String,
        response: HttpServletResponse
    ): ResponseEntity<String> {
        val idUser = UUID.fromString(userId)
        val newAccessToken = authenticationService.refresh(idUser)
        val cookie = cookieUtils.createJwtCookie(newAccessToken)
        response.addCookie(cookie)

        return ResponseEntity.ok(newAccessToken)
    }

    @PostMapping("/logout")
    fun logout(
        @CookieValue("jwt") jwt: String,
        response: HttpServletResponse
    ): ResponseEntity<String> {
        authenticationService.logout(jwt)
        val cookie = cookieUtils.createExpiredJwtCookie()
        response.addCookie(cookie)
        return ResponseEntity.ok("Logged out successfully")
    }

    @GetMapping("/me")
    fun getCurrentUser(
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<LoginResponse> {
        authenticationService.validateAccessToken(jwt)
        val stringId = jwtUtils.getUserIdFromToken(jwt)
        val userId = UUID.fromString(stringId)

        val user = userService.getUserEntity(userId)
        val loginResponse = LoginResponse(
            userResponse = user.toResponse(),
            authorization = null, // No tokens needed for this endpoint
            profileComplete = user.profile != null
        )

        return ResponseEntity.ok(loginResponse)
    }
}