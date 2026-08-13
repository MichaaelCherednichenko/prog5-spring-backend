package be.kdg.prog5.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auths -> auths
                        .requestMatchers("/css/**", "/images/**", "/js/**", "/fonts/**", "/favicon.ico")
                        .permitAll()
                        .requestMatchers("/astronauts/add", "/astronauts/upload", "/missions/add")
                        .hasRole("ADMIN")
                        // Public only so the separate Week 10 Client can test its search and add calls.
                        .requestMatchers(HttpMethod.GET, "/api/astronauts")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/astronauts")
                        .permitAll()
                        .requestMatchers("/api/**")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/", "/login", "/astronauts", "/astronauts/filter",
                                "/astronauts/*", "/missions", "/missions/filter", "/missions/*", "/sealion", "/sealion/*")
                        .permitAll()
                        .anyRequest()
                        .authenticated()
                )
                .cors(cors -> {})
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        // CSRF is ignored only for the POST called by the separate Week 10 Client.
                        pathPattern(HttpMethod.POST, "/api/astronauts")
                ))
                .formLogin(formLogin -> formLogin
                        .loginPage("/login")
                        .defaultSuccessUrl("/astronauts", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/astronauts")
                        .permitAll()
                )
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling.authenticationEntryPoint((request, response, exception) -> {
                            if (request.getRequestURI().startsWith("/api")) {
                                response.setStatus(HttpStatus.FORBIDDEN.value());
                            } else {
                                response.sendRedirect(request.getContextPath() + "/login");
                            }
                        })
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/astronauts")
                        .allowedOrigins("http://localhost:9000")
                        .allowedMethods(HttpMethod.GET.name(), HttpMethod.POST.name());
            }
        };
    }
}
