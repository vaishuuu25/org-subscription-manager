package com.example.subscriptionmanager.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChainBuild(HttpSecurity httpSecurity){
        httpSecurity.authorizeHttpRequests(auth->{
            auth.requestMatchers("/login","/register").permitAll();
            auth.anyRequest().authenticated();
        }
        );

        httpSecurity.sessionManagement(session ->{
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        });
        return httpSecurity.build();
    }
}
