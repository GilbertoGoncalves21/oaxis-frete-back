package br.com.oaxis.frete.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.userdetails.User
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SwaggerSecurityConfig(
    private val swaggerProperties: AppProperties.Swagger
) {

    @Bean
    fun swaggerUserDetailsManager(): InMemoryUserDetailsManager {
        val encoder = BCryptPasswordEncoder()
        val user = User.withUsername(swaggerProperties.username)
            .password(encoder.encode(swaggerProperties.password))
            .roles("SWAGGER")
            .build()
        return InMemoryUserDetailsManager(user)
    }

    @Bean
    @Order(1)
    fun swaggerFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .securityMatcher("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
            .authorizeHttpRequests { auth ->
                auth.anyRequest().hasRole("SWAGGER")
            }
            .httpBasic { }
            .csrf { it.disable() }
            .userDetailsService(swaggerUserDetailsManager())

        return http.build()
    }
}

