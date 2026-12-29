package com.nsnn.andante.authentication.service;

import com.nsnn.andante.authentication.dto.*;
import com.nsnn.andante.authentication.exception.AuthErrorCode;
import com.nsnn.andante.authentication.util.JwtTokenProvider;
import com.nsnn.andante.badge.event.UserEvent;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.user.entity.User;
import com.nsnn.andante.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class AuthService {

    @Value("${naver.oauth.token-url}")
    private String naverTokenUrl;

    @Value("${naver.oauth.client-id}")
    private String naverClientId;

    @Value("${naver.oauth.client-secret}")
    private String naverClientSecret;

    @Value("${naver.oauth.user-info-url}")
    private String naverUserInfoUrl;

    @Value("${kakao.oauth.token-url}")
    private String kakaoTokenUrl;

    @Value("${kakao.oauth.client-id}")
    private String kakaoClientId;

    @Value("${kakao.oauth.redirect-uri}")
    private String redirectUri;

    @Value("${kakao.oauth.user-info-url}")
    private String kakaoUserInfoUrl;

    @Value("${jwt.expireSec}")
    private int jwtExpireSec;

    @Value("${ANDANTE_DEFAULT_IMG_URL}")
    private String defaultImgUrl;

    @Value("${NAVER_DEFAULT_IMG_URL}")
    private String naverDefaultImgUrl;

    private JwtTokenProvider jwtTokenProvider;
    private UserRepository userRepository;
    private StringRedisTemplate stringRedisTemplate;
    private ApplicationEventPublisher eventPublisher;

    public AuthService(JwtTokenProvider jwtTokenProvider, UserRepository userRepository, StringRedisTemplate stringRedisTemplate,ApplicationEventPublisher eventPublisher) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.stringRedisTemplate = stringRedisTemplate;
        this.eventPublisher = eventPublisher;
    }

    // 유저가 네이버로부터 제공받은 code를 다시 네이버 인증 센터에 넘겨 access token과 refresh token을 발급 받음
    public NaverTokenResponseDTO getNaverTokens(String code, String state) {
        RestTemplate restTemplate = new RestTemplate();

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("client_id", naverClientId);
        params.add("client_secret", naverClientSecret);
        params.add("code", code);
        params.add("state", state);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        try {
            ResponseEntity<NaverTokenResponseDTO> response = restTemplate.postForEntity(
                    naverTokenUrl,
                    request,
                    NaverTokenResponseDTO.class
            );

            NaverTokenResponseDTO body = response.getBody();

            // 네이버는 refresh_token_expires_in을 안 보내므로 기본값(30일) 설정
            // 30일 = 30 * 24 * 60 * 60 = 2592000
            if (body.getRefresh_token_expires_in() == null) {
                body.setRefresh_token_expires_in(2592000);
            }

            return body;

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new CustomException(AuthErrorCode.NAVER_SERVER_ERROR);
        }
    }

    // 유저의 access token을 네이버 인증센터로 넘겨 네이버에서 제공하는 provider id를 반환 받음(회원가입 여부 확인에 사용됨)
    public NaverUserInfoResponseDTO getNaverUserInfo(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();

        // 헤더 설정 (Authorization)
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            // 사용자 정보 요청
            ResponseEntity<NaverUserInfoResponseDTO> response = restTemplate.exchange(
                    naverUserInfoUrl,
                    HttpMethod.GET,
                    request,
                    NaverUserInfoResponseDTO.class
            );

            return response.getBody();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new CustomException(AuthErrorCode.NAVER_SERVER_ERROR);
        }
    }

    public KakaoTokenResponseDTO getKakaoTokens(String code) {
        RestTemplate restTemplate = new RestTemplate();

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("client_id", kakaoClientId);
        params.add("redirect_uri", redirectUri);
        params.add("code", code);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        try {
            ResponseEntity<KakaoTokenResponseDTO> response = restTemplate.postForEntity(
                    kakaoTokenUrl,
                    request,
                    KakaoTokenResponseDTO.class
            );

            return response.getBody();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new CustomException(AuthErrorCode.KAKAO_SERVER_ERROR);
        }
    }

    public KakaoUserInfoResponseDTO getKakaoUserInfo(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();

        // 헤더 설정 (Authorization)
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            // 사용자 정보 요청
            ResponseEntity<KakaoUserInfoResponseDTO> response = restTemplate.exchange(
                    kakaoUserInfoUrl,
                    HttpMethod.GET,
                    request,
                    KakaoUserInfoResponseDTO.class
            );

            return response.getBody();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new CustomException(AuthErrorCode.KAKAO_SERVER_ERROR);
        }
    }

    // 네이버/카카오로부터 받은 provider id를 users table에서 찾아 로그인/회원가입 기능 수행
    public LoginResponseDTO loginOrRegister(String provider, String provider_id, TokenResponseDTO tokenResponseDTO, UserInfoResponseDTO userInfoResponseDTO) {
        Optional<User> userOptional = userRepository.findByProviderAndProviderUserId(provider, provider_id);
        User user;
        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        System.out.println(userInfoResponseDTO);

        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            user = new User();
            user.setProvider(provider);
            user.setProviderUserId(provider_id);

            String imgUrl = null;

            if (userInfoResponseDTO instanceof NaverUserInfoResponseDTO) {
                imgUrl = ((NaverUserInfoResponseDTO) userInfoResponseDTO).getResponse().getProfile_image();
                if (imgUrl.equals(naverDefaultImgUrl)) imgUrl = defaultImgUrl;
                user.setNickname(((NaverUserInfoResponseDTO) userInfoResponseDTO).getResponse().getNickname());
            } else if (userInfoResponseDTO instanceof KakaoUserInfoResponseDTO) {
                imgUrl = ((KakaoUserInfoResponseDTO) userInfoResponseDTO).getKakao_account().getProfile().getThumbnail_image_url();
                if (imgUrl == null || imgUrl.equals("")) imgUrl = defaultImgUrl;
                user.setNickname(((KakaoUserInfoResponseDTO) userInfoResponseDTO).getKakao_account().getProfile().getNickname());
            }

            user.setImgUrl(imgUrl);

            User savedUser = userRepository.save(user);
            UserEvent event=new UserEvent(
                    savedUser.getId(),
                    UserEvent.JOIN
            );
            eventPublisher.publishEvent(event);

            loginResponseDTO.setNewUser(true);
            loginResponseDTO.setBadges(event.getAcquiredBadges());
        }

        //redis에 tokenResponseDTO.getRefreshToken() 저장
        String refreshToken = tokenResponseDTO.getRefresh_token();
        long refreshTokenTTL = tokenResponseDTO.getRefresh_token_expires_in();

        String redisKey = "refreshToken:" + user.getId();

        stringRedisTemplate.opsForValue().set(
                redisKey,         // Key
                refreshToken,     // Value
                refreshTokenTTL,  // TTL
                TimeUnit.SECONDS  // 시간 단위
        );

        String jwtToken = jwtTokenProvider.generateToken(user.getId());

        loginResponseDTO.setJwtToken(jwtToken);
        loginResponseDTO.setTokenType("Bearer");
        loginResponseDTO.setExpiresIn(jwtExpireSec);

        return loginResponseDTO;
    }

    public LoginResponseDTO reissueJwtToken(Long userId, String refreshTokenFromRequest) {

        if (refreshTokenFromRequest == null) {
            throw new CustomException(AuthErrorCode.MISSING_REFRESH_TOKEN);
        }

        // 1) Redis에서 저장된 Refresh Token 조회
        String redisKey = "refreshToken:" + userId;
        String savedRefreshToken = stringRedisTemplate.opsForValue().get(redisKey);

        // 2) 토큰 유효성 체크
        if (savedRefreshToken != null && savedRefreshToken.equals(refreshTokenFromRequest)) {
            // Refresh Token 일치 시 Access Token 재발급
            String newJwtToken = jwtTokenProvider.generateToken(userId);

            LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
            loginResponseDTO.setJwtToken(newJwtToken);
            loginResponseDTO.setTokenType("Bearer");
            loginResponseDTO.setExpiresIn(jwtExpireSec);

            return loginResponseDTO;
        } else {
            throw new CustomException(AuthErrorCode.REFRESH_TOKEN_EXPIRED);
        }
    }

    public void logout(Long userId, String token) {
        stringRedisTemplate.opsForValue().set("jwt:blacklist:" + token, "1", jwtExpireSec, TimeUnit.SECONDS);
        stringRedisTemplate.delete("refreshToken:"+userId);
    }
}
