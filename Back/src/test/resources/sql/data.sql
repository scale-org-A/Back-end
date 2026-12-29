-- Users 테이블 데이터
INSERT INTO users (created_at, provider, provider_user_id, nickname, img_url, level, exp, is_deleted)
VALUES ('2024-02-01 10:00:00', 'Kakao', 'kakao123', '안단테1', 'https://example.com/img1.jpg', 1, 0, false),
       ('2024-02-01 11:00:00', 'Naver', 'naver123', '안단테2', 'https://example.com/img2.jpg', 2, 150, false),
       ('2024-02-01 12:00:00', 'Kakao', 'kakao456', '안단테3', 'https://example.com/img3.jpg', 3, 300, false);

-- Composers 테이블 데이터
INSERT INTO composers (name)
VALUES ('모차르트'),
       ('베토벤'),
       ('쇼팽');

-- Instruments 테이블 데이터
INSERT INTO instruments (name)
VALUES ('피아노'),
       ('바이올린'),
       ('첼로');

-- Moods 테이블 데이터
INSERT INTO moods (type, created_at)
VALUES ('잔잔한', '2024-02-01 10:00:00'),
       ('경쾌한', '2024-02-01 10:00:00'),
       ('웅장한', '2024-02-01 10:00:00');

-- Sheets 테이블 데이터
INSERT INTO sheets (title, sheet_url)
VALUES ('악보1', 'https://example.com/sheet1.pdf'),
       ('악보2', 'https://example.com/sheet2.pdf'),
       ('악보3', 'https://example.com/sheet3.pdf');

-- Songs 테이블 데이터
INSERT INTO songs (composer_id, instrument_id, sheet_id, title, description, performer, runtime, level, created_at,
                   audio_url)
VALUES (1, 1, 1, '작은별', '모차르트의 작은별 변주곡', '안단테', 180, 1, '2024-02-01', 'https://example.com/audio1.mp3'),
       (2, 2, 2, '엘리제를 위하여', '베토벤의 엘리제를 위하여', '안단테', 240, 2, '2024-02-01', 'https://example.com/audio2.mp3'),
       (3, 1, 3, '녹턴', '쇼팽의 녹턴', '안단테', 300, 3, '2024-02-01', 'https://example.com/audio3.mp3');

-- Song_Moods 테이블 데이터
INSERT INTO song_moods (song_id, mood_id)
VALUES (1, 1),
       (1, 2),
       (2, 2),
       (3, 1);

-- Challenges 테이블 데이터
INSERT INTO challenges (song_id, title, description, challengers, likes, img_url)
VALUES (1, '작은별 챌린지', '작은별을 연주해보세요', 10, 5, 'https://example.com/challenge1.jpg'),
       (2, '엘리제 챌린지', '엘리제를 위하여를 연주해보세요', 15, 8, 'https://example.com/challenge2.jpg'),
       (3, '녹턴 챌린지', '녹턴을 연주해보세요', 20, 12, 'https://example.com/challenge3.jpg');

-- Badges 테이블 데이터
INSERT INTO badges (id, challenge_id, title, name, description, img_url, created_at, exp)
VALUES (1, 1, '작은별 뱃지', '작은별 뱃지', '작은별 챌린지 완료', 'https://example.com/badge1.jpg', '2024-02-01 10:00:00', 100),
       (2, 2, '엘리제 뱃지', '엘리제 뱃지', '엘리제 챌린지 완료', 'https://example.com/badge2.jpg', '2024-02-01 11:00:00', 150),
       (3, 3, '녹턴 뱃지', '녹턴 뱃지', '녹턴 챌린지 완료', 'https://example.com/badge3.jpg', '2024-02-01 12:00:00', 200);

-- Records 테이블 데이터
INSERT INTO records (user_id, challenge_id, challenge_title, pitch_similarities, tempo_similarities, similarity,
                     ai_feedback, created_at)
VALUES (1, 1, '작은별 챌린지', '[0.8, 0.9, 0.85]', '[0.75, 0.8, 0.85]', 0.85, 'tempo를 조금 더 일정하게 유지해보세요', '2024-02-01'),
       (2, 2, '엘리제 챌린지', '[0.9, 0.85, 0.9]', '[0.8, 0.85, 0.9]', 0.90, '전체적으로 잘 연주했습니다', '2024-02-01'),
       (3, 3, '녹턴 챌린지', '[0.95, 0.9, 0.95]', '[0.9, 0.95, 0.9]', 0.95, '감정 표현이 훌륭합니다', '2024-02-01');

-- Posts 테이블 데이터
INSERT INTO posts (user_id, record_id, song_id, instrument_id, similarity, video_url, poster_url, content, likes,
                   visibility, created_at)
VALUES (1, 1, 1, 1, 0.85, 'https://example.com/video1.mp4', 'https://example.com/poster1.jpg', '작은별 연주했어요', 5, true,
        '2024-02-01 10:00:00'),
       (2, 2, 2, 2, 0.90, 'https://example.com/video2.mp4', 'https://example.com/poster2.jpg', '엘리제 연주했어요', 8, true,
        '2024-02-01 11:00:00'),
       (3, 3, 3, 1, 0.95, 'https://example.com/video3.mp4', 'https://example.com/poster3.jpg', '녹턴 연주했어요', 12, true,
        '2024-02-01 12:00:00');

-- Comments 테이블 데이터
INSERT INTO comments (user_id, post_id, parent_id, content, created_at)
VALUES (2, 1, NULL, '잘 들었습니다!', '2024-02-01 10:30:00'),
       (3, 1, 1, '저도 동의합니다', '2024-02-01 10:35:00'),
       (1, 2, NULL, '멋진 연주네요', '2024-02-01 11:30:00');

-- User_Challenge_Likes 테이블 데이터
INSERT INTO user_challenge_likes (user_id, challenge_id, is_active)
VALUES (1, 1, true),
       (2, 1, true),
       (3, 2, true);

-- User_Post_Likes 테이블 데이터
INSERT INTO user_post_likes (user_id, post_id, is_liked)
VALUES (1, 2, true),
       (2, 1, true),
       (3, 1, true);

-- Followers 테이블 데이터
INSERT INTO followers (follower_id, followee_id, created_at, is_active)
VALUES (1, 2, '2024-02-01 10:00:00', true),
       (2, 3, '2024-02-01 11:00:00', true),
       (3, 1, '2024-02-01 12:00:00', true);

-- User_Badges 테이블 데이터
INSERT INTO user_badges (user_id, badge_id, created_at)
VALUES (1, 1, '2024-02-01 10:00:00'),
       (2, 2, '2024-02-01 11:00:00'),
       (3, 3, '2024-02-01 12:00:00');

-- User_Exps 테이블 데이터
INSERT INTO user_exps (user_id, exp, description, created_at)
VALUES (1, 100, '챌린지 완료', '2024-02-01 10:00:00'),
       (2, 150, '뱃지 획득', '2024-02-01 11:00:00'),
       (3, 200, '연속 스트릭', '2024-02-01 12:00:00');

-- Streaks 테이블 데이터
INSERT INTO streaks (user_id, created_at, activity_type)
VALUES (1, '2024-02-01 10:00:00', 'PRACTICE'),
       (2, '2024-02-01 11:00:00', 'POST'),
       (3, '2024-02-01 12:00:00', 'CHALLENGE');