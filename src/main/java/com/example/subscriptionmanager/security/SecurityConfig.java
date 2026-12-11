package com.example.subscriptionmanager.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChainBuild(HttpSecurity httpSecurity,
                                                 JwtAuthenticationFilter jwtAuthenticationFilter){
        httpSecurity.authorizeHttpRequests(auth->{
            auth.requestMatchers("/login","/register","/error").permitAll();
            auth.requestMatchers(HttpMethod.POST,"/users").hasAuthority("ROLE_ADMIN");
            auth.requestMatchers(HttpMethod.PATCH,"/users/*").hasAuthority("ROLE_ADMIN");
            auth.requestMatchers(HttpMethod.DELETE,"/users/*").hasAuthority("ROLE_ADMIN");
            auth.anyRequest().authenticated();
        }
        );

        httpSecurity.sessionManagement(session ->{
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        });

        httpSecurity.exceptionHandling(exceptions->{
                    exceptions.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));
        });
        httpSecurity.addFilterBefore(jwtAuthenticationFilter,UsernamePasswordAuthenticationFilter.class);

        httpSecurity.csrf(csrf->csrf.disable());
        return httpSecurity.build();

    }
}
