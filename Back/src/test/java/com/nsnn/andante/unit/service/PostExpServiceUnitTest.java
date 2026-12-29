package com.nsnn.andante.unit.service;

import com.nsnn.andante.post.service.PostDetailService;
import com.nsnn.andante.post.service.moduleService.PostExpService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

// TODO: PostExpService 단위 테스트 작성
@ExtendWith(MockitoExtension.class)
public class PostExpServiceUnitTest {
    @InjectMocks
    PostExpService postExpService;

    @Nested
    @DisplayName("매일 첫 게시글 작성 경험치 획득")
    class GetDailyFirstPostExp {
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
    @DisplayName("유사도 경험치 획득")
    class GetSimilarityExp {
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
    @DisplayName("게시글 경험치 계산")
    class CalculatePostExp {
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
