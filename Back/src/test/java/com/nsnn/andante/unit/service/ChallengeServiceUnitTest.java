package com.nsnn.andante.unit.service;

import com.nsnn.andante.challenge.dto.*;
import com.nsnn.andante.challenge.entity.Challenge;
import com.nsnn.andante.challenge.entity.UserChallengeLike;
import com.nsnn.andante.challenge.entity.UserChallengeLikeId;
import com.nsnn.andante.challenge.exception.ChallengeErrorCode;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.challenge.repository.UserChallengeLikeRepository;
import com.nsnn.andante.challenge.service.ChallengeService;
import com.nsnn.andante.challenge.util.ChallengeMapper;
import com.nsnn.andante.challenge.util.RecordMapper;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.challenge.entity.Record;
import com.nsnn.andante.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// TODO ChallengeService 단위 테스트 작성
@ExtendWith(MockitoExtension.class)
class ChallengeServiceUnitTest {
    @Mock
    private ChallengeRepository challengeRepository;
    @Mock
    private UserChallengeLikeRepository userChallengeLikeRespository;
    @Mock
    private RecordRepository recordRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ChallengeMapper challengeMapper;
    @Mock
    private RecordMapper recordMapper;
    @InjectMocks
    ChallengeService challengeService;

    @Nested
    @DisplayName("전체 챌린지 조회")
    class GetChallenges {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("기본 조회 성공 테스트(모든 정보가 제대로 오는지 확인)")
            void withUserInfo() {
                // given
                Long userId = 1L;

                Challenge challenge1 = new Challenge();
                challenge1.setId(1);
                challenge1.setTitle("제목1");
                challenge1.setLikes(10);
                challenge1.setImgUrl("image1.jpg");

                Challenge challenge2 = new Challenge();
                challenge2.setId(2);
                challenge2.setTitle("제목2");
                challenge2.setLikes(20);
                challenge2.setImgUrl("image2.jpg");

                List<Challenge> challenges = List.of(challenge1, challenge2);

                ChallengeResponseDTO dto1 = new ChallengeResponseDTO();
                dto1.setChallengeId(1);
                dto1.setChallengeTitle("제목1");
                dto1.setLikes(10);
                dto1.setChallengeImgUrl("image1.jpg");
                dto1.setIsLiked(false);

                ChallengeResponseDTO dto2 = new ChallengeResponseDTO();
                dto2.setChallengeId(2);
                dto2.setChallengeTitle("제목2");
                dto2.setLikes(20);
                dto2.setChallengeImgUrl("image2.jpg");
                dto2.setIsLiked(false);

                UserChallengeLikeId likeId = new UserChallengeLikeId();
                likeId.setUserId(userId);
                likeId.setChallengeId(1);

                UserChallengeLike like = new UserChallengeLike();
                like.setId(likeId);
                like.setIsActive(true);

                List<UserChallengeLike> likes = List.of(like);

                Set<MaxSimilarityDTO> similarities = Set.of(
                        new MaxSimilarityDTO(1, 0.8f),
                        new MaxSimilarityDTO(2, 0.6f)
                );

                // stubbing
                when(challengeRepository.findAll()).thenReturn(challenges);
                when(userChallengeLikeRespository.findByIdUserId(userId)).thenReturn(likes);
                when(recordRepository.findMaxSimilarityByUserId(userId)).thenReturn(similarities);
                when(challengeMapper.toDto(challenge1)).thenReturn(dto1);
                when(challengeMapper.toDto(challenge2)).thenReturn(dto2);

                // when
                List<ChallengeResponseDTO> result = challengeService.getChallenges(userId);

                // then
                assertAll(
                        () -> assertThat(result).hasSize(2),
                        () -> assertThat(result.get(0).getChallengeId()).isEqualTo(1),
                        () -> assertThat(result.get(0).getChallengeTitle()).isEqualTo("제목1"),
                        () -> assertThat(result.get(0).getIsLiked()).isTrue(),
                        () -> assertThat(result.get(0).getMaxSimilarity()).isEqualTo(0.8f),
                        () -> assertThat(result.get(1).getChallengeId()).isEqualTo(2),
                        () -> assertThat(result.get(1).getChallengeTitle()).isEqualTo("제목2"),
                        () -> assertThat(result.get(1).getIsLiked()).isFalse(),
                        () -> assertThat(result.get(1).getMaxSimilarity()).isEqualTo(0.6f),
                        () -> verify(challengeRepository).findAll(),
                        () -> verify(userChallengeLikeRespository).findByIdUserId(userId),
                        () -> verify(recordRepository).findMaxSimilarityByUserId(userId)
                );
            }

            @Test
            @DisplayName("사용자가 일부 챌린지만 좋아요 누름")
            void withLikes() {
                // given
                Long userId = 1L;

                Challenge challenge1 = new Challenge();
                challenge1.setId(1);
                challenge1.setTitle("제목1");

                Challenge challenge2 = new Challenge();
                challenge2.setId(2);
                challenge2.setTitle("제목2");

                List<Challenge> challenges = List.of(challenge1, challenge2);

                UserChallengeLikeId likeId = new UserChallengeLikeId();
                likeId.setUserId(userId);
                likeId.setChallengeId(1);

                UserChallengeLike like = new UserChallengeLike();
                like.setId(likeId);
                like.setIsActive(true);

                List<UserChallengeLike> likes = List.of(like);

                ChallengeResponseDTO dto1 = new ChallengeResponseDTO();
                dto1.setChallengeId(1);
                ChallengeResponseDTO dto2 = new ChallengeResponseDTO();
                dto2.setChallengeId(2);

                when(challengeRepository.findAll()).thenReturn(challenges);
                when(userChallengeLikeRespository.findByIdUserId(userId)).thenReturn(likes);
                when(challengeMapper.toDto(challenge1)).thenReturn(dto1);
                when(challengeMapper.toDto(challenge2)).thenReturn(dto2);

                // when
                List<ChallengeResponseDTO> result = challengeService.getChallenges(userId);

                // then
                assertAll(
                        () -> assertThat(result.get(0).getIsLiked()).isTrue(),
                        () -> assertThat(result.get(1).getIsLiked()).isFalse(),
                        () -> verify(challengeRepository).findAll(),
                        () -> verify(userChallengeLikeRespository).findByIdUserId(userId),
                        () -> verify(recordRepository).findMaxSimilarityByUserId(userId)
                );
            }

            @Test
            @DisplayName("챌린지 목록 비어있음")
            void empty() {
                // given
                Long userId = 1L;
                when(challengeRepository.findAll()).thenReturn(List.of());

                // when
                List<ChallengeResponseDTO> result = challengeService.getChallenges(userId);

                // then
                assertAll(
                        () -> assertThat(result).isEmpty(),
                        () -> verify(challengeRepository).findAll(),
                        () -> verify(userChallengeLikeRespository).findByIdUserId(userId),
                        () -> verify(recordRepository).findMaxSimilarityByUserId(userId)

                );
            }

            @Test
            @DisplayName("사용자가 아무 챌린지도 좋아요 누르지 않음(모든 isLiked 가 false)")
            void noLikes() {
                // given
                Long userId = 1L;
                Challenge challenge = new Challenge();
                challenge.setId(1);

                List<Challenge> challenges = List.of(challenge);
                List<UserChallengeLike> likes = List.of();

                ChallengeResponseDTO dto = new ChallengeResponseDTO();
                dto.setChallengeId(1);

                when(challengeRepository.findAll()).thenReturn(challenges);
                when(userChallengeLikeRespository.findByIdUserId(userId)).thenReturn(likes);
                when(challengeMapper.toDto(challenge)).thenReturn(dto);

                // when
                List<ChallengeResponseDTO> result = challengeService.getChallenges(userId);

                // then
                assertAll(
                        () -> assertThat(result.get(0).getIsLiked()).isFalse(),
                        () -> verify(challengeRepository).findAll(),
                        () -> verify(userChallengeLikeRespository).findByIdUserId(anyLong()),
                        () -> verify(recordRepository).findMaxSimilarityByUserId(anyLong())
                );
            }

            @Test
            @DisplayName("사용자가 참여한 챌린지가 없음(모든 maxSimilarity 가 null)")
            void noSimilarity() {
                // given
                Long userId = 1L;
                Challenge challenge = new Challenge();
                challenge.setId(1);

                List<Challenge> challenges = List.of(challenge);
                Set<MaxSimilarityDTO> similarities = Set.of();

                ChallengeResponseDTO dto = new ChallengeResponseDTO();
                dto.setChallengeId(1);

                when(challengeRepository.findAll()).thenReturn(challenges);
                when(recordRepository.findMaxSimilarityByUserId(userId)).thenReturn(similarities);
                when(challengeMapper.toDto(challenge)).thenReturn(dto);

                // when
                List<ChallengeResponseDTO> result = challengeService.getChallenges(userId);

                // then
                assertAll(
                        () -> assertThat(result.get(0).getMaxSimilarity()).isNull(),
                        () -> verify(challengeRepository).findAll(),
                        () -> verify(userChallengeLikeRespository).findByIdUserId(anyLong()),
                        () -> verify(recordRepository).findMaxSimilarityByUserId(anyLong())
                );
            }

            @Test
            @DisplayName("사용자가 일부 챌린지만 참여함")
            void withSimilarity() {
                // given
                Long userId = 1L;
                Challenge challenge1 = new Challenge();
                challenge1.setId(1);
                Challenge challenge2 = new Challenge();
                challenge2.setId(2);

                List<Challenge> challenges = List.of(challenge1, challenge2);
                Set<MaxSimilarityDTO> similarities = Set.of(
                        new MaxSimilarityDTO(1, 0.8f)
                );

                ChallengeResponseDTO dto1 = new ChallengeResponseDTO();
                dto1.setChallengeId(1);
                ChallengeResponseDTO dto2 = new ChallengeResponseDTO();
                dto2.setChallengeId(2);

                when(challengeRepository.findAll()).thenReturn(challenges);
                when(recordRepository.findMaxSimilarityByUserId(userId)).thenReturn(similarities);
                when(challengeMapper.toDto(challenge1)).thenReturn(dto1);
                when(challengeMapper.toDto(challenge2)).thenReturn(dto2);

                // when
                List<ChallengeResponseDTO> result = challengeService.getChallenges(userId);

                // then
                assertAll(
                        () -> assertThat(result.get(0).getMaxSimilarity()).isEqualTo(0.8f),
                        () -> assertThat(result.get(1).getMaxSimilarity()).isNull(),
                        () -> verify(challengeRepository).findAll(),
                        () -> verify(userChallengeLikeRespository).findByIdUserId(anyLong()),
                        () -> verify(recordRepository).findMaxSimilarityByUserId(anyLong())
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @ParameterizedTest
            @DisplayName("잘못된 사용자 ID 형식")
            @ValueSource(longs = {0L, -1L})
            void invalidUserId(Long userId) {
                // when & then
                CustomException exception = assertThrows(CustomException.class, () -> challengeService.getChallenges(userId));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(UserErrorCode.INVALID_USER_ID),

                        () -> verify(challengeRepository, never()).findAll(),
                        () -> verifyNoInteractions(userChallengeLikeRespository),
                        () -> verifyNoInteractions(recordRepository)
                );
            }
        }
    }

    // TODO: 아직 완전하지 않은 비즈니스 로직!
    @Nested
    @DisplayName("추천 챌린지 조회")
    class GetRecommendations {
        @Test
        @DisplayName("기본 조회 성공 테스트")
        void name() {
        }
    }

    @Nested
    @DisplayName("PK로 챌린지 조회")
    class GetChallengeById {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("도전, 좋아요 이력 모두 있는 조회")
            void success1() {
                // given
                Long userId = 1L;
                Integer challengeId = 1;

                Challenge challenge = new Challenge();
                challenge.setId(challengeId);
                challenge.setTitle("제목1");
                challenge.setLikes(10);
                challenge.setImgUrl("image1.jpg");

                ChallengeDetailResponseDTO cdto = new ChallengeDetailResponseDTO();
                cdto.setChallengeId(challengeId);
                cdto.setChallengeTitle("제목1");
                cdto.setLikes(10);
                cdto.setChallengeImgUrl("image1.jpg");
                cdto.setIsLiked(false);

                UserChallengeLike like = new UserChallengeLike();
                like.setIsActive(true);

                Set<MaxSimilarityDTO> similarities = Set.of(
                        new MaxSimilarityDTO(challengeId, 0.8f)
                );

                when(challengeRepository.findById(challengeId)).thenReturn(java.util.Optional.of(challenge));
                when(userChallengeLikeRespository.existsByUserIdAndChallengeId(userId, challengeId))
                        .thenReturn(true);
                when(recordRepository.findByChallengeIdAndUserId(challengeId, userId))
                        .thenReturn(List.of(new Record()));
                when(challengeMapper.toDetailDto(challenge)).thenReturn(cdto);

                // when
                ChallengeDetailResponseDTO result = challengeService.getChallengeById(challengeId, userId);

                // then
                assertAll(
                        () -> assertThat(result.getChallengeId()).isEqualTo(challengeId),
                        () -> assertThat(result.getChallengeTitle()).isEqualTo("제목1"),
                        () -> assertThat(result.getIsLiked()).isTrue(),
                        () -> verify(challengeRepository).findById(challengeId),
                        () -> verify(userChallengeLikeRespository).existsByUserIdAndChallengeId(userId, challengeId),
                        () -> verify(recordRepository).findByChallengeIdAndUserId(challengeId, userId),
                        () -> verify(challengeMapper).toDetailDto(challenge)
                );
            }

            @Test
            @DisplayName("도전 이력만 있는 조회")
            void success2() {
                // given
                Long userId = 1L;
                Integer challengeId = 1;

                Challenge challenge = new Challenge();
                challenge.setId(challengeId);

                ChallengeDetailResponseDTO dto = new ChallengeDetailResponseDTO();
                dto.setChallengeId(challengeId);
                dto.setIsLiked(false);

                when(challengeRepository.findById(challengeId)).thenReturn(java.util.Optional.of(challenge));
                when(userChallengeLikeRespository.existsByUserIdAndChallengeId(userId, challengeId))
                        .thenReturn(false);
                when(recordRepository.findByChallengeIdAndUserId(challengeId, userId))
                        .thenReturn(List.of(new Record()));
                when(challengeMapper.toDetailDto(challenge)).thenReturn(dto);

                // when
                ChallengeDetailResponseDTO result = challengeService.getChallengeById(challengeId, userId);

                // then
                assertAll(
                        () -> assertThat(result.getIsLiked()).isFalse(),
                        () -> verify(challengeRepository).findById(challengeId),
                        () -> verify(userChallengeLikeRespository).existsByUserIdAndChallengeId(userId, challengeId),
                        () -> verify(recordRepository).findByChallengeIdAndUserId(challengeId, userId),
                        () -> verify(challengeMapper).toDetailDto(challenge)
                );
            }

            @Test
            @DisplayName("좋아요 이력만 있는 조회")
            void success3() {
                // given
                Long userId = 1L;
                Integer challengeId = 1;

                Challenge challenge = new Challenge();
                challenge.setId(challengeId);

                ChallengeDetailResponseDTO dto = new ChallengeDetailResponseDTO();
                dto.setChallengeId(challengeId);
                dto.setIsLiked(false);

                when(challengeRepository.findById(challengeId)).thenReturn(java.util.Optional.of(challenge));
                when(userChallengeLikeRespository.existsByUserIdAndChallengeId(userId, challengeId))
                        .thenReturn(true);
                when(recordRepository.findByChallengeIdAndUserId(challengeId, userId))
                        .thenReturn(List.of());
                when(challengeMapper.toDetailDto(challenge)).thenReturn(dto);

                // when
                ChallengeDetailResponseDTO result = challengeService.getChallengeById(challengeId, userId);

                // then
                assertAll(
                        () -> assertThat(result.getIsLiked()).isTrue(),
                        () -> verify(challengeRepository).findById(challengeId),
                        () -> verify(userChallengeLikeRespository).existsByUserIdAndChallengeId(userId, challengeId),
                        () -> verify(recordRepository).findByChallengeIdAndUserId(challengeId, userId),
                        () -> verify(challengeMapper).toDetailDto(challenge)
                );
            }

            @Test
            @DisplayName("좋아요, 도전 이력 모두 없는 조회")
            void success4() {
                // given
                Long userId = 1L;
                Integer challengeId = 1;

                Challenge challenge = new Challenge();
                challenge.setId(challengeId);

                ChallengeDetailResponseDTO dto = new ChallengeDetailResponseDTO();
                dto.setChallengeId(challengeId);
                dto.setIsLiked(false);

                when(challengeRepository.findById(challengeId))
                        .thenReturn(Optional.of(challenge));
                when(userChallengeLikeRespository.existsByUserIdAndChallengeId(userId, challengeId))
                        .thenReturn(false);
                when(recordRepository.findByChallengeIdAndUserId(challengeId, userId))
                        .thenReturn(List.of());
                when(challengeMapper.toDetailDto(challenge)).thenReturn(dto);

                // when
                ChallengeDetailResponseDTO result = challengeService.getChallengeById(challengeId, userId);

                // then
                assertAll(
                        () -> assertThat(result.getIsLiked()).isFalse(),
                        () -> verify(challengeRepository).findById(challengeId),
                        () -> verify(userChallengeLikeRespository).existsByUserIdAndChallengeId(userId, challengeId),
                        () -> verify(recordRepository).findByChallengeIdAndUserId(challengeId, userId),
                        () -> verify(challengeMapper).toDetailDto(challenge)
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @ParameterizedTest
            @DisplayName("잘못된 사용자 ID 형식")
            @ValueSource(longs = {0L, -1L})
            void invalidUserId(Long userId) {
                // given
                Integer challengeId = 1;

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> challengeService.getChallengeById(challengeId, userId));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(UserErrorCode.INVALID_USER_ID),
                        () -> verifyNoInteractions(challengeRepository),
                        () -> verifyNoInteractions(userChallengeLikeRespository),
                        () -> verifyNoInteractions(recordRepository)
                );
            }

            @ParameterizedTest
            @DisplayName("잘못된 챌린지 ID 형식")
            @ValueSource(ints = {0, -1})
            void invalidChallengeId(Integer challengeId) {
                // given
                Long userId = 1L;

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> challengeService.getChallengeById(challengeId, userId));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(ChallengeErrorCode.CHALLENGE_ID_BAD_REQUEST),
                        () -> verifyNoInteractions(challengeRepository),
                        () -> verifyNoInteractions(userChallengeLikeRespository),
                        () -> verifyNoInteractions(recordRepository)
                );
            }

            @Test
            @DisplayName("존재하지 않는 챌린지 ID")
            void challengeIdNotFound() {
                // given
                Long userId = 1L;
                Integer challengeId = 999;

                when(challengeRepository.findById(challengeId)).thenReturn(java.util.Optional.empty());

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> challengeService.getChallengeById(challengeId, userId));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(ChallengeErrorCode.CHALLENGE_NOT_FOUND),
                        () -> verify(challengeRepository).findById(challengeId),
                        () -> verifyNoInteractions(userChallengeLikeRespository),
                        () -> verifyNoInteractions(recordRepository)
                );
            }
        }
    }

    @Nested
    @DisplayName("챌린지 좋아요")
    class LikeChallenge {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("성공 - 최초 좋아요")
            void firstLike() {
                // given
                Long userId = 1L;
                Integer challengeId = 1;
                Challenge challenge = new Challenge();
                challenge.setId(challengeId);
                challenge.setLikes(10);

                UserChallengeLike like = new UserChallengeLike();
                UserChallengeLikeId id = new UserChallengeLikeId();
                id.setChallengeId(challengeId);
                id.setUserId(userId);
                like.setId(id);

                when(challengeRepository.existsById(challengeId))
                        .thenReturn(true);
                when(userRepository.existsById(userId))
                        .thenReturn(true);
                when(userChallengeLikeRespository.findById(id))
                        .thenReturn(Optional.empty());
                when(userChallengeLikeRespository.save(any(UserChallengeLike.class)))
                        .thenReturn(new UserChallengeLike());

                // when
                challengeService.likeChallenge(challengeId, userId);

                // then
                assertAll(
                        () -> verify(challengeRepository).existsById(anyInt()),
                        () -> verify(userRepository).existsById(anyLong()),
                        () -> verify(userChallengeLikeRespository).findById(any(UserChallengeLikeId.class)),
                        () -> verify(userChallengeLikeRespository).save(any(UserChallengeLike.class))
                );
            }

            @Test
            @DisplayName("성공 - 좋아요 토글")
            void toggleLike() {
                // given
                Long userId = 1L;
                Integer challengeId = 1;
                Challenge challenge = new Challenge();
                challenge.setId(challengeId);
                challenge.setLikes(10);

                UserChallengeLike like = new UserChallengeLike();
                like.setIsActive(true);

                when(challengeRepository.existsById(challengeId))
                        .thenReturn(true);
                when(userRepository.existsById(userId))
                        .thenReturn(true);
                when(userChallengeLikeRespository.findById(any(UserChallengeLikeId.class)))
                        .thenReturn(Optional.of(like));
                when(userChallengeLikeRespository.save(any(UserChallengeLike.class)))
                        .thenReturn(any(UserChallengeLike.class));

                // when
                challengeService.likeChallenge(challengeId, userId);

                // then
                assertAll(
                        () -> verify(challengeRepository).existsById(anyInt()),
                        () -> verify(userRepository).existsById(anyLong()),
                        () -> verify(userChallengeLikeRespository).findById(any(UserChallengeLikeId.class)),
                        () -> verify(userChallengeLikeRespository).save(any(UserChallengeLike.class))
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @ParameterizedTest
            @DisplayName("실패 - 유효하지 않은 userId")
            @ValueSource(longs = {0L, -1L})
            void invalidUserId(Long userId) {
                // given
                Integer challengeId = 1;

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> challengeService.likeChallenge(challengeId, userId));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(UserErrorCode.INVALID_USER_ID),
                        () -> verifyNoInteractions(challengeRepository),
                        () -> verifyNoInteractions(userChallengeLikeRespository)
                );
            }

            @ParameterizedTest
            @DisplayName("실패 - null userId")
            @NullSource
            void nullUserId(Long userId) {
                // given
                Integer challengeId = 1;

                // when & then
                assertAll(
                        () -> assertThrows(NullPointerException.class,
                                () -> challengeService.likeChallenge(challengeId, userId)),
                        () -> verifyNoInteractions(challengeRepository),
                        () -> verifyNoInteractions(userChallengeLikeRespository)
                );
            }

            @Test
            @DisplayName("실패 - 존재하지 않는 챌린지")
            void challengeNotFound() {
                // given
                Long userId = 1L;
                Integer challengeId = 999;
                when(challengeRepository.existsById(challengeId))
                        .thenReturn(false);

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> challengeService.likeChallenge(challengeId, userId));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(ChallengeErrorCode.CHALLENGE_NOT_FOUND),
                        () -> verify(challengeRepository).existsById(anyInt()),
                        () -> verifyNoInteractions(userChallengeLikeRespository)
                );
            }

            @Test
            @DisplayName("실패 - 존재하지 않는 사용자")
            void userNotFound() {
                // given
                when(challengeRepository.existsById(anyInt()))
                        .thenReturn(true);
                when(userRepository.existsById(anyLong()))
                        .thenReturn(false);

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> challengeService.likeChallenge(999, 1L));

                assertAll(
                        () -> assertThat(exception.getErrorCode()).isEqualTo(UserErrorCode.USER_NOT_FOUND),
                        () -> verify(challengeRepository).existsById(any()),
                        () -> verify(userRepository).existsById(any()),
                        () -> verify(userChallengeLikeRespository, never()).findById(any(UserChallengeLikeId.class)),
                        () -> verify(userChallengeLikeRespository, never()).save(any(UserChallengeLike.class))
                );
            }
        }
    }

    @Nested
    @DisplayName("챌린지 검색")
    class SearchChallenges {

        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("제목과 작곡가로 검색 성공")
            void searchByTitleAndComposer() {
                // given
                Long userId = 1L;
                String keyword = "test";

                Challenge challenge1 = new Challenge();
                challenge1.setId(1);
                challenge1.setTitle("test song");
                Challenge challenge2 = new Challenge();
                challenge2.setId(2);
                challenge2.setTitle("another song");

                ChallengeResponseDTO dto1 = new ChallengeResponseDTO();
                dto1.setChallengeId(1);
                ChallengeResponseDTO dto2 = new ChallengeResponseDTO();
                dto2.setChallengeId(2);

                // 검색 결과 설정
                when(challengeRepository.findByTitleContainingIgnoreCase(keyword))
                        .thenReturn(List.of(challenge1));
                when(challengeRepository.findBySong_Composer_NameContainingIgnoreCase(keyword))
                        .thenReturn(List.of(challenge2));

                // DTO 변환 설정
                when(challengeMapper.toDto(challenge1)).thenReturn(dto1);
                when(challengeMapper.toDto(challenge2)).thenReturn(dto2);

                // 사용자 좋아요 정보 설정
                UserChallengeLike like = new UserChallengeLike();
                UserChallengeLikeId likeId = new UserChallengeLikeId();
                likeId.setUserId(userId);
                likeId.setChallengeId(1);
                like.setId(likeId);
                when(userChallengeLikeRespository.findByIdUserId(userId))
                        .thenReturn(List.of(like));

                // 유사도 정보 설정
                MaxSimilarityDTO similarity = new MaxSimilarityDTO(1, 0.8f);
                when(recordRepository.findMaxSimilarityByUserId(userId))
                        .thenReturn(Set.of(similarity));

                // when
                ChallengeSearchResponseDTO result = challengeService.searchChallenges(userId, keyword);

                // then
                assertAll(
                        () -> assertThat(result.getChallengesFoundByTitle())
                                .hasSize(1),
                        () -> assertThat(result.getChallengesFoundByComposer())
                                .hasSize(1),
                        () -> assertThat(result.getChallengesFoundByTitle().get(0).getIsLiked())
                                .isTrue(),
                        () -> assertThat(result.getChallengesFoundByTitle().get(0).getMaxSimilarity())
                                .isEqualTo(0.8f),
                        () -> verify(challengeRepository).findByTitleContainingIgnoreCase(keyword),
                        () -> verify(challengeRepository).findBySong_Composer_NameContainingIgnoreCase(keyword),
                        () -> verify(challengeMapper, times(2)).toDto(any(Challenge.class))
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @ParameterizedTest
            @DisplayName("잘못된 사용자 ID")
            @ValueSource(longs = {0L, -1L})
            void invalidUserId(Long userId) {
                // given
                String keyword = "test";

                // when & then
                assertThrows(CustomException.class,
                        () -> challengeService.searchChallenges(userId, keyword));

                verifyNoInteractions(challengeRepository);
                verifyNoInteractions(userChallengeLikeRespository);
                verifyNoInteractions(recordRepository);
            }
        }
    }
}
