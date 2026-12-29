package com.nsnn.andante.integration;

import com.nsnn.andante.util.BaseIntegrationTest;
import com.nsnn.andante.util.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

//TODO: 챌린지 관련 통합 테스트 작성
@IntegrationTest
public class ChallengeIntegrationTest extends BaseIntegrationTest {
    @Test
    void dd() {
        assertTrue(mysql.isRunning());
    }

    @Nested
    @DisplayName("전체 챌린지 조회")
    class GetChallengeList {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("로그인한 사용자가 챌린지 목록 조회 시 좋아요와 유사도 정보 포함")
            void getChallengesWithAuth() {
                // given
                String token = provider.generateToken(1L);

                WebTestClient.ResponseSpec spec = client
                        .get()
                        .uri("/challenges")  // API 엔드포인트
                        .exchange();

                assertAll(
                        () -> spec.expectStatus().isOk(),
                        () -> spec.expectBody().jsonPath("$").isArray(),
                        () -> spec.expectBody().jsonPath("$[0].challengeId").isNumber(),
                        () -> spec.expectBody().jsonPath("$[0].challengeTitle").exists(),
                        () -> spec.expectBody().jsonPath("$[0].challengeTitle").isNotEmpty(),
                        () -> spec.expectBody().jsonPath("$[0].song").exists(),
                        () -> spec.expectBody().jsonPath("$[0].likes").isNumber(),
                        () -> spec.expectBody().jsonPath("$[0].challengeImgUrl").exists(),
                        () -> spec.expectBody().jsonPath("$[0].challengeImgUrl").isNotEmpty(),
                        () -> spec.expectBody().jsonPath("$[0].isLiked").isBoolean(),
                        () -> spec.expectBody().jsonPath("$[0].maxSimilarity").isNumber()
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("추천 챌린지 조회")
    class GetChallengeRecommendations {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("챌린지 상세 조회")
    class GetChallengeById {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("챌린지 좋아요")
    class LikesChallenge {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("챌린지 검색")
    class GetChallengeSearchResults {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }
}
