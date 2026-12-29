package com.nsnn.andante.integration;

import com.nsnn.andante.util.BaseIntegrationTest;
import com.nsnn.andante.util.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

//TODO: 인증 & 인가 관련 통합 테스트 작성
@IntegrationTest
class AuthIntegrationTest extends BaseIntegrationTest {
    @Nested
    @DisplayName("네이버 로그인")
    class NaverLogin{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("카카오 로그인")
    class KakaoLogin{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("토큰 재발급")
    class Reissue{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("로그아웃")
    class Logout{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }
}
