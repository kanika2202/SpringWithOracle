
package projectoracle.example.tiktok.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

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
            .authorizeHttpRequests(auth -> auth

                // PUBLIC: Guest can access
                .requestMatchers(
                    "/",
                    "/search",
                    "/login",
                    "/register",
                    "/admin/login",
                    "/Css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()

                // PUBLIC: Watch published videos
                .requestMatchers(
                    "/videos/**",
                    "/api/videos/**"
                ).permitAll()

                // USER: Login required
                .requestMatchers(
                    "/upload/**",
                    "/profile/**",
                    "/following/**",
                    "/api/likes/**",
                    "/api/comments/**",
                    "/api/follows/**",
                    "/api/saved-videos/**"
                ).hasAnyRole("USER", "ADMIN")

                // ADMIN ONLY
                .requestMatchers(
                    "/admin/**",
                    "/api/admin/**"
                ).hasRole("ADMIN")

                // Other pages
                .anyRequest().permitAll()
            )

            .formLogin(form -> form
                .loginPage("/admin/login")
                .permitAll()
            );

        return http.build();
    }
}
