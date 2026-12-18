package com.example.oauth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain chain(HttpSecurity http, CustomOAuth2UserService userService) throws Exception {
        http.authorizeHttpRequests(a -> a.requestMatchers("/", "/error").permitAll().anyRequest().authenticated())
            .oauth2Login(o -> o.userInfoEndpoint(u -> u.userService(userService)).defaultSuccessUrl("/", true))
            .logout(l -> l.logoutSuccessUrl("/"));
        return http.build();
    }
}