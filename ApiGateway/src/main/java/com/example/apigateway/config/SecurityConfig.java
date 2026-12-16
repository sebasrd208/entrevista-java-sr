package com.example.apigateway.config;

import org.springframework.http.HttpMethod;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    JWTAuthenticationFilter jwtFilter;

    @Bean
    @Order(1)
    SecurityFilterChain authFilterChain(HttpSecurity http) throws Exception {

        http.securityMatcher("/auth/token");
        http.csrf(csrf -> csrf.disable());
        http.sessionManagement(session ->{
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        });
        http.authorizeHttpRequests(auth -> {
            auth.anyRequest().authenticated();
        });
        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }

    // Segunda cadena: autenticación JWT
    @Bean
    @Order(2)
    SecurityFilterChain applicationFilterChain(HttpSecurity http) throws Exception {

        http.securityMatcher("/**");
        http.cors(Customizer.withDefaults());
        http.csrf(csrf ->{
            csrf.disable();
        });
        http.sessionManagement(session ->{
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        });
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/usuarios/**").permitAll();
            auth.requestMatchers("/h2-console/**", "/h2-console").permitAll();
            auth.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/**").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/conductores/**", "/ordenes/**", "/asignaciones/**").hasRole("USER");
            auth.requestMatchers("/conductores/**", "/ordenes/**", "/asignaciones/**").hasRole("ADMIN");
            auth.anyRequest().authenticated();
        });
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /*@Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception{

        http.cors(Customizer.withDefaults());
        http.csrf(csrf -> {
            csrf.disable();
        });
        http.authorizeHttpRequests(auth -> {
           auth.requestMatchers("/usuarios/**").permitAll();
           auth.requestMatchers("/h2-console/**", "/h2-console").permitAll();
           auth.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/**").permitAll();
           auth.requestMatchers(HttpMethod.GET, "/conductores/**", "/ordenes/**", "/asignaciones/**").hasRole( "USER");
           auth.requestMatchers( "/conductores/**", "/ordenes/**", "/asignaciones/**").hasRole("ADMIN");
           auth.anyRequest().authenticated();
        });
        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }*/

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
