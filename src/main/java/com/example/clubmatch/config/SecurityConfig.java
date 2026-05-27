package com.example.clubmatch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.frameoptions.XFrameOptionsHeaderWriter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((authorize) -> authorize
                        // 1. 로그인 없이 들어갈 수 있는 길 (H2 콘솔 포함)
                        .requestMatchers("/h2-console/**", "/", "/club/list", "/club/{id}", "/css/**", "/join", "/login").permitAll()
                        // 2. 글쓰기는 로그인 필수
                        .requestMatchers("/club/new").authenticated()
                        .anyRequest().authenticated()
                )
                // 3. 로그인 설정: 우리가 만든 /login 화면 사용
                .formLogin((form) -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/")
                        .permitAll()
                )
                // 4. 로그아웃 설정: AntPathRequestMatcher 없이 단순 주소 지정
                .logout((logout) -> logout
                        .logoutUrl("/logout") // 로그아웃을 처리할 주소
                        .logoutSuccessUrl("/") // 로그아웃 성공 시 이동할 곳
                        .invalidateHttpSession(true) // 세션 삭제
                        .permitAll()
                )
                // 5. H2 콘솔 및 보안 설정
                .csrf((csrf) -> csrf.ignoringRequestMatchers("/h2-console/**").disable())
                .headers((headers) -> headers
                        .addHeaderWriter(new XFrameOptionsHeaderWriter(
                                XFrameOptionsHeaderWriter.XFrameOptionsMode.SAMEORIGIN))
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}