package com.oow.todowithspirit.config;

import com.oow.todowithspirit.filter.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 로그인 없이 호출 가능한 경로만 명시하고, 나머지는 모두 인증 필요 (기본 차단)
                .authorizeHttpRequests(auth -> auth
                        // 컨테이너 오류 포워드(/error)가 인증 오류(401)로 바뀌지 않도록 허용
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/check-email").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/signup",
                                "/api/auth/login",
                                "/api/auth/reissue",
                                "/api/auth/social/login",
                                "/api/user/email/verify/send",
                                "/api/user/email/verify"
                        ).permitAll()
                        // 비밀번호 찾기: 로그인할 수 없는 사용자가 쓰는 기능이라 하위 경로 전체 허용.
                        // 메서드·경로가 틀려도 401이 아닌 405/404로 응답하게 하기 위함 (이 경로 아래에는 비로그인용 API만 둘 것)
                        .requestMatchers("/api/auth/password-reset", "/api/auth/password-reset/**").permitAll()
                        // 고객 지원(공지·이용 안내·FAQ·약관) 조회: 로그인 전(회원가입 약관 등)에도 필요
                        .requestMatchers(HttpMethod.GET, "/api/support/**").permitAll()
                        .requestMatchers("/api/health", "/actuator/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // CORS 세부 정책 정의 빈(Bean) 추가
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 팀원들의 로컬 프론트엔드 도메인 지정 허용
        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "http://127.0.0.1:3000",
                "http://127.0.0.1:5173",
                "https://todo-with-spirits.vercel.app",
                "https://todorit.cloud",
                "https://www.todorit.cloud"
        ));

        // 전송할 HTTP 메서드 허용
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // 브라우저의 모든 요청 헤더 허용
        configuration.setAllowedHeaders(List.of("*"));

        // 쿠키 및 JWT 인증 헤더(Authorization)를 브라우저가 전송할 수 있도록 허용
        configuration.setAllowCredentials(true);

        // Preflight 캐싱 시간 설정 (1시간)
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 모든 API 경로에 적용
        return source;
    }
}