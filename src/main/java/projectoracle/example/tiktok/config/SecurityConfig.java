
package projectoracle.example.tiktok.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
public class SecurityConfig {

    // Password Encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Security Configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // CSRF
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
            )

            // Authorization
            .authorizeHttpRequests(auth -> auth

                // 1. Public pages - GUEST
                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/register.html",
                    "/search",
                    "/Css/**",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico",
                    "/error"
                ).permitAll()

                // 2. Public registration
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/users",
                    "/api/users/"
                ).permitAll()

                // 3. Public authentication API
                .requestMatchers(
                    "/api/auth/**"
                ).permitAll()

                // 4. Public video viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/videos/**",
                    "/api/videos/**"
                ).permitAll()

                // 5. USER personal features
                .requestMatchers(
                    "/dashboard",
                    "/dashboard/**",
                    "/upload",
                    "/upload/**",
                    "/profile",
                    "/profile/**",
                    "/following",
                    "/following/**",
                    "/api/likes/**",
                    "/api/comments/**",
                    "/api/follows/**",
                    "/api/saved-videos/**",
                    "/api/users/**"
                ).hasRole("USER")

                // 6. Other pages require authentication
                .anyRequest().authenticated()
            )

            // Return HTTP 401 for unauthenticated API requests
            .exceptionHandling(exception -> exception
    .defaultAuthenticationEntryPointFor(
        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
        (RequestMatcher) request ->
            request.getRequestURI()
                .startsWith(request.getContextPath() + "/api/")
    )
)

            // Login
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
