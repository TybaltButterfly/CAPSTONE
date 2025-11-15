package com.kapston.CTU_DB_API.config

import com.kapston.CTU_DB_API.service.CustomUserDetailsService
import com.kapston.CTU_DB_API.utility.JwtAuthenticationFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CorsFilter


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val customUserDetailsService: CustomUserDetailsService
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }





    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain =
        http
            .cors {  }
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it
                    .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/session").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/otp/verification").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/otp").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/users/reset-password").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/school-year/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/school-year").permitAll()
                    .requestMatchers(HttpMethod.PATCH, "/api/school-year/*/activate").permitAll()
                    .requestMatchers(HttpMethod.PATCH, "/api/school-year/*/archive").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/school-profile").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/health/**").permitAll()
                    .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/v3/api-docs.yaml",
                        "/swagger-resources/**",
                        "/webjars/**"
                    ).permitAll()
//                    .requestMatchers(HttpMethod.GET, "/api/profiles").permitAll()
                    .anyRequest().authenticated()
            }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .build()
}
