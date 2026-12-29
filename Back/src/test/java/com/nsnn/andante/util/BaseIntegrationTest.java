package com.nsnn.andante.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

import com.nsnn.andante.authentication.util.JwtTokenProvider;

@IntegrationTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseIntegrationTest {
    @Container
    @ServiceConnection
    protected static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withInitScript("sql/schema.sql");

    @Container
    @ServiceConnection
    protected static final GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:alpine"))
            .withExposedPorts(6379);
            
    // 동기
    @Autowired
    protected TestRestTemplate template;

    // 비동기
    @Autowired
    protected WebTestClient client;

    @Autowired
    protected JwtTokenProvider provider;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @LocalServerPort
    protected int port;

    protected HttpHeaders headers = new HttpHeaders();

    @BeforeEach
    protected void setup(ApplicationContext context) {
        // 기본 헤더만 설정
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        client = WebTestClient
                .bindToServer()
                .baseUrl("http://localhost:" + port + "/api")
                .build();

        // 테스트용 사용자 생성
//        User user = User.builder()
//                .email("test3@test.com")
//                .userId(3)
//                .role("USER")
//                .generationId(2)
//                .build();

        // JWT 토큰 생성
//        String accessToken = jwtService.generateAccessToken(user);
//        String refreshToken = jwtService.generateRefreshToken(user);

        // RestTemplate에 토큰 설정
//        restTemplate.getRestTemplate().getInterceptors().clear();
//        restTemplate.getRestTemplate().getInterceptors().add((request, body, execution) -> {
//            String cookieValue = String.format("access_token=%s; refresh_token=%s",
//                    accessToken, refreshToken);
//            request.getHeaders().add("Cookie", cookieValue);
//            return execution.execute(request, body);
//        });

        // SecurityContext에 인증 정보 설정
//        SecurityContext context = SecurityContextHolder.createEmptyContext();
//        Authentication authentication = new UsernamePasswordAuthenticationToken(
//                user,
//                null,
//                Collections.singleton(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
//        context.setAuthentication(authentication);
//        SecurityContextHolder.setContext(context);
    }

}
