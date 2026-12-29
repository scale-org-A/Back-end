package com.nsnn.andante.integration;

import com.nsnn.andante.util.BaseIntegrationTest;
import com.nsnn.andante.util.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

//TODO: 업로드 관련 통합 테스트 작성
@IntegrationTest
class UploadIntegrationTest extends BaseIntegrationTest {
    @Nested
    @DisplayName("업로드용 임시 URL 발급")
    class PresignedUrl{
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
