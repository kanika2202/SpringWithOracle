
package projectoracle.example.tiktok.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            .authorizeHttpRequests(auth -> auth

                // Public access
                .requestMatchers(
                    "/",
                    "/search",
                    "/videos/**",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/api/public/**"
                ).permitAll()

                // Admin login page
                .requestMatchers("/admin/login").permitAll()

                // Admin only
                .requestMatchers(
                    "/admin/**",
                    "/api/admin/**"
                ).hasRole("ADMIN")

                // Registered users
                .requestMatchers("/api/user/**")
                    .hasAnyRole("USER", "ADMIN")

                // Other pages
                .anyRequest().authenticated()
            )

            // Admin login
            .formLogin(form -> form
                .loginPage("/admin/login")
                .loginProcessingUrl("/admin/login")
                .defaultSuccessUrl("/admin/dashboard", true)
                .failureUrl("/admin/login?error")
                .permitAll()
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/admin/logout")
                .logoutSuccessUrl("/")
                .permitAll()
            );

        return http.build();
    }
}
