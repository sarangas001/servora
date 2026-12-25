package com.saranga.config;

import com.saranga.filters.JWTFilter;
import com.saranga.security.JsonAuthHandlers;
import com.saranga.service.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private MyUserDetailsService userDetailsService;

    @Autowired
    private JWTFilter jwtFilter;

    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
    {
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        auth -> auth
                                // public
                                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login", "/api/auth/forget-pass").permitAll()
                                .requestMatchers("/error", "/actuator/health").permitAll()
                                .requestMatchers(HttpMethod.GET, "/api/public/**",
                                        "/api/users/get/{id}",
                                        "/api/service/{id}"
                                        ,"/api/service/get-all",
                                        "/api/category/get/{id}"
                                        ,"/api/category/get-all",
                                        "/api/business/all"
                                        ,"/api/business/me/{id}",
                                        "/api/business/{id}/services"
                                        ,"/api/branch/{id}/services").permitAll()

                                // CUSTOMER, BUSINESS, ADMIN
                                .requestMatchers("/api/users/me/{id}", "/api/users/profile/{id}", "/api/users/me").hasAnyRole("CUSTOMER", "BUSINESS", "ADMIN")

                                // BUSINESS, ADMIN
                                .requestMatchers("/api/business/{id}/branch", "/api/business/{id}/{status}").hasAnyRole("BUSINESS", "ADMIN")

                                // CUSTOMER
                                .requestMatchers(HttpMethod.GET, "/api/users/bookings").hasRole("CUSTOMER")
                                .requestMatchers(HttpMethod.POST, "/api/bookings/**").hasRole("CUSTOMER")
                                .requestMatchers(HttpMethod.PUT, "/api/bookings/**").hasRole("CUSTOMER")

                                //ADMIN
                                .requestMatchers("/api/users/admin/**","/api/service/admin/**", "/api/category/admin/**").hasRole("ADMIN")

                                // BUSINESS
                                .requestMatchers("/api/business/own/**", "/api/business/{id}/services", "/api/business/branch", "/api/business/update/branch").hasRole("BUSINESS")
                                .requestMatchers(HttpMethod.PATCH, "/api/bookings/**").hasRole("BUSINESS")
                                .requestMatchers(HttpMethod.PUT, "/api/bookings/**").hasRole("BUSINESS")



                                .anyRequest().authenticated()
                )
                .exceptionHandling(
                        ex -> ex.
                                authenticationEntryPoint(JsonAuthHandlers.unauthorized())
                                .accessDeniedHandler(JsonAuthHandlers.forbidden())
                )
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .authenticationProvider(authenticationProvider())
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource()
    {
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider()
    {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
    {
        return configuration.getAuthenticationManager();
    }

}
