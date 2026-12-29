package com.nsnn.andante.unit.service;

import com.nsnn.andante.authentication.dto.LoginResponseDTO;
import com.nsnn.andante.authentication.dto.TokenResponseDTO;
import com.nsnn.andante.authentication.entity.AuthUser;
import com.nsnn.andante.authentication.repository.AuthUserRepository;
import com.nsnn.andante.authentication.service.AuthService;
import com.nsnn.andante.authentication.util.JwtTokenProvider;
import com.nsnn.andante.common.exception.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

// TODO AuthService 단위 테스트 작성
@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {
    @Mock
    private AuthUserRepository userRepository;
    @Mock
    private RedisTemplate<String, String> redisTemplate;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Nested
    @DisplayName("로그인/회원가입")
    class LoginOrRegister {
        @Test
        @DisplayName("기존 회원 로그인 성공")
        void loginExistingUser() {
            // given
            String provider = "naver";
            String providerId = "12345";
            TokenResponseDTO tokenDTO = new TokenResponseDTO();
            tokenDTO.setRefresh_token("refresh_token");
            tokenDTO.setRefresh_token_expires_in(2592000);

            AuthUser existingUser = new AuthUser();
            existingUser.setId(1L);

            when(userRepository.findByProviderAndProviderUserId(provider, providerId))
                    .thenReturn(Optional.of(existingUser));
            when(jwtTokenProvider.generateToken(existingUser.getId()))
                    .thenReturn("jwt_token");

            // when
            LoginResponseDTO result = authService.loginOrRegister(provider, providerId, tokenDTO, any());

            // then
            assertAll(
                    () -> assertThat(result.isNewUser()).isFalse(),
                    () -> assertThat(result.getJwtToken()).isEqualTo("jwt_token"),
                    () -> verify(redisTemplate.opsForValue()).set(
                            eq("refreshToken:1"),
                            eq("refresh_token"),
                            eq(2592000L),
                            eq(TimeUnit.SECONDS)
                    )
            );
        }

        @Test
        @DisplayName("신규 회원 가입 성공")
        void registerNewUser() {
            // given
            String provider = "kakao";
            String providerId = "67890";
            TokenResponseDTO tokenDTO = new TokenResponseDTO();
            tokenDTO.setRefresh_token("refresh_token");
            tokenDTO.setRefresh_token_expires_in(2592000);

            AuthUser newUser = new AuthUser();
            newUser.setId(1L);
            newUser.setProvider(provider);
            newUser.setProviderUserId(providerId);

            when(userRepository.findByProviderAndProviderUserId(provider, providerId))
                    .thenReturn(Optional.empty());
            when(userRepository.save(any(AuthUser.class)))
                    .thenAnswer(invocation -> {
                        AuthUser savedUser = invocation.getArgument(0);
                        savedUser.setId(1L);
                        return savedUser;
                    });
            when(jwtTokenProvider.generateToken(anyLong()))
                    .thenReturn("jwt_token");
            when(redisTemplate.opsForValue())
                    .thenReturn(valueOperations);

            // when
            LoginResponseDTO result = authService.loginOrRegister(provider, providerId, tokenDTO, any());

            // then
            assertAll(
                    () -> assertThat(result.isNewUser()).isTrue(),
                    () -> assertThat(result.getJwtToken()).isEqualTo("jwt_token"),
                    () -> assertThat(result.getTokenType()).isEqualTo("Bearer"),
                    () -> verify(userRepository).save(any(AuthUser.class)),
                    () -> verify(valueOperations).set(
                            eq("refreshToken:1"),
                            eq("refresh_token"),
                            eq(2592000L),
                            eq(TimeUnit.SECONDS)
                    )
            );
        }
    }

    @Nested
    @DisplayName("JWT 토큰 재발급")
    class ReissueJwtToken {
        @Test
        @DisplayName("유효한 리프레시 토큰으로 재발급 성공")
        void reissueSuccess() {
            // given
            Long userId = 1L;
            String refreshToken = "valid_refresh_token";

            when(redisTemplate.opsForValue().get("refreshToken:1"))
                    .thenReturn("valid_refresh_token");
            when(jwtTokenProvider.generateToken(userId))
                    .thenReturn("new_jwt_token");

            // when
            LoginResponseDTO result = authService.reissueJwtToken(userId, refreshToken);

            // then
            assertThat(result.getJwtToken()).isEqualTo("new_jwt_token");
        }

        @Test
        @DisplayName("리프레시 토큰 누락 시 예외 발생")
        void throwExceptionWhenRefreshTokenMissing() {
            // given
            Long userId = 1L;

            when(redisTemplate.opsForValue().get("refreshToken:1"))
                    .thenReturn("asdasfawf");

            // when & then
            assertThrows(CustomException.class, () ->
                    authService.reissueJwtToken(userId, "Dgrrg")
            );
        }

        @Test
        @DisplayName("저장된 리프레시 토큰과 불일치 시 예외 발생")
        void throwExceptionWhenRefreshTokenMismatch() {
            // given
            Long userId = 1L;
            String refreshToken = "invalid_refresh_token";

            when(redisTemplate.opsForValue().get("refreshToken:1"))
                    .thenReturn("different_token");

            // when & then
            assertThrows(CustomException.class, () ->
                    authService.reissueJwtToken(userId, refreshToken)
            );
        }
    }

    @Nested
    @DisplayName("로그아웃")
    class Logout {
        @Test
        @DisplayName("로그아웃 성공")
        void logoutSuccess() {
            // given
            Long userId = 1L;
            String token = "jwt_token";

            // when
            authService.logout(userId, token);

            // then
            verify(redisTemplate.opsForValue()).set(
                    eq("jwt:blacklist:jwt_token"),
                    eq("1"),
                    anyLong(),
                    eq(TimeUnit.SECONDS)
            );
            verify(redisTemplate).delete("refreshToken:1");
        }
    }
}
