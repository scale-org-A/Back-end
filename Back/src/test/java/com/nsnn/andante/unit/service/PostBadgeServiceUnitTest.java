package com.nsnn.andante.unit.service;

import com.nsnn.andante.post.service.moduleService.PostBadgeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PostBadgeServiceUnitTest {

    @InjectMocks
    PostBadgeService postBadgeService;

    @Nested
    @DisplayName("유사도 뱃지 획득")
    class GetSimilarityBadges {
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
    @DisplayName("게시글 뱃지????")
    class CalculatePostBadges {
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
