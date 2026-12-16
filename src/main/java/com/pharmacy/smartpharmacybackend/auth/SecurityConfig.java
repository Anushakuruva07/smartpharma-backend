//
//
//package com.pharmacy.smartpharmacybackend.auth;
//
//import java.util.List;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.CorsConfigurationSource;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    private final CustomUserDetailsService userDetailsService;
//    private final PasswordEncoder passwordEncoder;
//
//    public SecurityConfig(
//            CustomUserDetailsService userDetailsService,
//            PasswordEncoder passwordEncoder) {
//
//        this.userDetailsService = userDetailsService;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    @Bean
//    public DaoAuthenticationProvider authenticationProvider() {
//
//        DaoAuthenticationProvider provider =
//                new DaoAuthenticationProvider(userDetailsService);
//
//        provider.setPasswordEncoder(passwordEncoder);
//
//        return provider;
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http) throws Exception {
//
//        http
//            .authenticationProvider(authenticationProvider())
//
//            .cors(Customizer.withDefaults())
//
//            .csrf(csrf -> csrf.disable())
//
//            .sessionManagement(session -> session
//                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//
//            .authorizeHttpRequests(auth -> auth
//
//                    // Allow browser preflight requests
//                    .requestMatchers(HttpMethod.OPTIONS, "/**")
//                    .permitAll()
//
//                    // Signup and signin are public
//                    .requestMatchers(
//                            HttpMethod.POST,
//                            "/api/auth/signup",
//                            "/api/auth/signin"
//                    ).permitAll()
//
//                    // Only Admin can create employees
//                    .requestMatchers(
//                            HttpMethod.POST,
//                            "/api/auth/create-employee"
//                    ).hasRole("ADMIN")
//
//                    // USERS MANAGEMENT - ADMIN ONLY
//                    .requestMatchers(
//                            HttpMethod.GET,
//                            "/api/auth/users"
//                    ).hasRole("ADMIN")
//
//                    .requestMatchers(
//                            HttpMethod.PUT,
//                            "/api/auth/users/**"
//                    ).hasRole("ADMIN")
//
//                    // MEDICINES
//                    .requestMatchers(
//                            HttpMethod.GET,
//                            "/api/medicines",
//                            "/api/medicines/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")
//
//                    .requestMatchers(
//                            HttpMethod.POST,
//                            "/api/medicines",
//                            "/api/medicines/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.PUT,
//                            "/api/medicines",
//                            "/api/medicines/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.DELETE,
//                            "/api/medicines",
//                            "/api/medicines/**"
//                    ).hasRole("ADMIN")
//
//                    // SUPPLIERS
//                    .requestMatchers(
//                            HttpMethod.GET,
//                            "/api/suppliers",
//                            "/api/suppliers/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.POST,
//                            "/api/suppliers",
//                            "/api/suppliers/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.PUT,
//                            "/api/suppliers",
//                            "/api/suppliers/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.DELETE,
//                            "/api/suppliers",
//                            "/api/suppliers/**"
//                    ).hasRole("ADMIN")
//
//                    // PURCHASES
//                    .requestMatchers(
//                            HttpMethod.GET,
//                            "/api/purchases",
//                            "/api/purchases/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")
//
//                    .requestMatchers(
//                            HttpMethod.POST,
//                            "/api/purchases",
//                            "/api/purchases/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.PUT,
//                            "/api/purchases",
//                            "/api/purchases/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST")
//
//                    .requestMatchers(
//                            HttpMethod.DELETE,
//                            "/api/purchases",
//                            "/api/purchases/**"
//                    ).hasRole("ADMIN")
//
//                    // ALERTS
//                    .requestMatchers(
//                            HttpMethod.GET,
//                            "/api/alerts",
//                            "/api/alerts/**"
//                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")
//
//                    // All other requests require authentication
//                    .anyRequest().authenticated()
//            )
//
//            .httpBasic(Customizer.withDefaults());
//
//        return http.build();
//    }
//
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//
//        CorsConfiguration configuration =
//                new CorsConfiguration();
//
//        configuration.setAllowedOrigins(
//                List.of("http://localhost:5173"));
//
//        configuration.setAllowedMethods(
//                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//
//        configuration.setAllowedHeaders(
//                List.of("Authorization", "Content-Type"));
//
//        configuration.setAllowCredentials(false);
//
//        UrlBasedCorsConfigurationSource source =
//                new UrlBasedCorsConfigurationSource();
//
//        source.registerCorsConfiguration(
//                "/**", configuration);
//
//        return source;
//    }
//}

package com.pharmacy.smartpharmacybackend.auth;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            .authenticationProvider(authenticationProvider())

            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                    // Allow browser preflight requests
                    .requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()

                    // Signup and signin are public
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/signup",
                            "/api/auth/signin"
                    ).permitAll()

                    // Only Admin can create employees
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/create-employee"
                    ).hasRole("ADMIN")

                    // USERS MANAGEMENT - ADMIN ONLY
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/auth/users"
                    ).hasRole("ADMIN")

                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/auth/users/**"
                    ).hasRole("ADMIN")

                    // MEDICINES
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/medicines",
                            "/api/medicines/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/medicines",
                            "/api/medicines/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/medicines",
                            "/api/medicines/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/medicines",
                            "/api/medicines/**"
                    ).hasRole("ADMIN")

                    // SUPPLIERS
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/suppliers",
                            "/api/suppliers/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/suppliers",
                            "/api/suppliers/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/suppliers",
                            "/api/suppliers/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/suppliers",
                            "/api/suppliers/**"
                    ).hasRole("ADMIN")

                    // PURCHASES
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/purchases",
                            "/api/purchases/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/purchases",
                            "/api/purchases/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/purchases",
                            "/api/purchases/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/purchases",
                            "/api/purchases/**"
                    ).hasRole("ADMIN")

                    // ALERTS
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/alerts",
                            "/api/alerts/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")

                    // SALES & BILLING
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/sales",
                            "/api/sales/**"
                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/sales/drafts"
                    ).hasAnyRole("ADMIN", "PHARMACIST", "STAFF")

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/sales/*/complete"
                    ).hasAnyRole("ADMIN", "PHARMACIST")

                    // All other requests require authentication
                    .anyRequest().authenticated()
            )

            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173"));

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type"));

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**", configuration);

        return source;
    }
}
