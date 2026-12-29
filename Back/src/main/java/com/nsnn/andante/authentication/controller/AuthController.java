package com.nsnn.andante.authentication.controller;

import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nsnn.andante.authentication.dto.KakaoTokenResponseDTO;
import com.nsnn.andante.authentication.dto.KakaoUserInfoResponseDTO;
import com.nsnn.andante.authentication.dto.LoginResponseDTO;
import com.nsnn.andante.authentication.dto.NaverTokenResponseDTO;
import com.nsnn.andante.authentication.dto.NaverUserInfoResponseDTO;
import com.nsnn.andante.authentication.exception.AuthErrorCode;
import com.nsnn.andante.authentication.service.AuthService;
import com.nsnn.andante.authentication.util.JwtTokenProvider;
import com.nsnn.andante.common.exception.CustomException;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthService authService, JwtTokenProvider jwtTokenProvider) {
        this.authService = authService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // 사용자가 naver login 성공 시 해당 컨트롤러로 redirect
    @GetMapping("/login/naver")
    public ResponseEntity<LoginResponseDTO> naverLogin(@RequestParam("code") @Size(max = 200) String code, @RequestParam("state") @Size(max = 100) String state, HttpServletResponse response) {

        // oauth provider에서 받은 code로 access token, refresh token 발급 받음
        NaverTokenResponseDTO naverTokenResponseDTO = authService.getNaverTokens(code, state);
        
        // access token으로 provider id 확인
        NaverUserInfoResponseDTO naverUserInfoResponseDTO = authService.getNaverUserInfo(naverTokenResponseDTO.getAccess_token());

        LoginResponseDTO loginResponseDTO = authService.loginOrRegister("Naver", naverUserInfoResponseDTO.getResponse().getId(), naverTokenResponseDTO, naverUserInfoResponseDTO);

        Cookie refreshTokenCookie = new Cookie("refreshToken", naverTokenResponseDTO.getRefresh_token());
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true);         // HTTPS 환경에서만 전송 (https 설정이 아직 안된 상태라 꺼놨음)
        refreshTokenCookie.setPath("/");           // 필요한 경로 지정
        refreshTokenCookie.setDomain("adte.site");  // ✅ 도메인 설정 필요
        refreshTokenCookie.setAttribute("SameSite", "Lax"); // CSRF 방지
        response.addCookie(refreshTokenCookie);

        return ResponseEntity.ok(loginResponseDTO);
    }

    // 사용자가 kakao login 성공 시 해당 컨트롤러로 redirect
    @GetMapping("/login/kakao")
    public ResponseEntity<LoginResponseDTO> kakaoLogin(@RequestParam("code") @Size(max = 200) String code, HttpServletResponse response) {

        // oauth provider에서 받은 code로 access token, refresh token 발급 받음
        KakaoTokenResponseDTO kakaoTokenResponseDTO = authService.getKakaoTokens(code);

        // access token으로 provider id 확인
        KakaoUserInfoResponseDTO kakaoUserInfoResponseDTO = authService.getKakaoUserInfo(kakaoTokenResponseDTO.getAccess_token());
        System.out.println(kakaoUserInfoResponseDTO);

        LoginResponseDTO loginResponseDTO = authService.loginOrRegister("Kakao", kakaoUserInfoResponseDTO.getId().toString(), kakaoTokenResponseDTO, kakaoUserInfoResponseDTO);

        Cookie refreshTokenCookie = new Cookie("refreshToken", kakaoTokenResponseDTO.getRefresh_token());
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true);
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setDomain("adte.site");  // ✅ 도메인 설정 필요
        refreshTokenCookie.setAttribute("SameSite", "Lax"); // CSRF 방지
        response.addCookie(refreshTokenCookie);

        return ResponseEntity.ok(loginResponseDTO);
    }

    @PostMapping("/reissue")
    public ResponseEntity<LoginResponseDTO> reissue(@CookieValue(value = "refreshToken", required = false) @Size(max = 500) String refreshToken,
                                                    @RequestHeader(value = "Authorization", required = false) @Size(max = 500) String expiredJwtToken) {
        if (expiredJwtToken != null && expiredJwtToken.startsWith("Bearer ")) {
            expiredJwtToken = expiredJwtToken.substring(7);
        }

        // 만료된 액세스 토큰에서 userId 추출
        Long userId = jwtTokenProvider.getUserIdFromExpiredToken(expiredJwtToken);
        if (userId == null) {
            throw new CustomException(AuthErrorCode.USER_NOT_FOUND);
        }

        LoginResponseDTO loginResponseDTO = authService.reissueJwtToken(userId, refreshToken);

        return ResponseEntity.ok(loginResponseDTO);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String token = (String) request.getAttribute("token");
        authService.logout(userId, token);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
