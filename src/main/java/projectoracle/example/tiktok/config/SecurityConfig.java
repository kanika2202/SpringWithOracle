
package projectoracle.example.tiktok.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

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
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
            )

            .authorizeHttpRequests(auth -> auth

                // Public pages - GUEST can access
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

                // Public registration
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/users",
                    "/api/users/"
                ).permitAll()

                // Public authentication API
                .requestMatchers("/api/auth/**").permitAll()

                // Public videos
                .requestMatchers(
                    HttpMethod.GET,
                    "/videos/**",
                    "/api/videos/**"
                ).permitAll()

                // USER personal features
                .requestMatchers(
                    "/dashboard",
                    "/dashboard/**",
                    "/upload",
                    "/upload/**",
                    "/profile/**",
                    "/following/**",
                    "/api/likes/**",
                    "/api/comments/**",
                    "/api/follows/**",
                    "/api/saved-videos/**",
                    "/api/users/**"
                ).hasRole("USER")

                // Other pages require login
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )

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
