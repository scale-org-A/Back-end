-- Users 테이블
CREATE TABLE IF NOT EXISTS users
(
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    created_at       DATETIME(6),
    provider         VARCHAR(50),
    provider_user_id VARCHAR(255),
    email            VARCHAR(50),
    nickname         VARCHAR(50),
    img_url          VARCHAR(500),
    level            TINYINT DEFAULT 1,
    exp              INT     DEFAULT 0,
    is_deleted       BIT(1)  DEFAULT 0
);

-- Badges 테이블
CREATE TABLE IF NOT EXISTS badges
(
    id           INT PRIMARY KEY AUTO_INCREMENT,
    challenge_id INT,
    title        VARCHAR(255),
    name         VARCHAR(255) not null,
    description  VARCHAR(255),
    img_url      VARCHAR(255),
    created_at   DATETIME(6),
    exp          INT
);

-- User_Badges 테이블
CREATE TABLE IF NOT EXISTS user_badges
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id    BIGINT NOT NULL,
    badge_id   INT    NOT NULL,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (badge_id) REFERENCES badges (id)
);

-- User_Exps 테이블
CREATE TABLE IF NOT EXISTS user_exps
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    exp         SMALLINT,
    description VARCHAR(255),
    created_at  DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Followers 테이블
CREATE TABLE IF NOT EXISTS followers
(
    follower_id BIGINT NOT NULL,
    followee_id BIGINT NOT NULL,
    created_at  DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    is_active   BOOLEAN     DEFAULT TRUE,
    PRIMARY KEY (follower_id, followee_id),
    FOREIGN KEY (follower_id) REFERENCES users (id),
    FOREIGN KEY (followee_id) REFERENCES users (id)
);

-- Composers 테이블
CREATE TABLE IF NOT EXISTS composers
(
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL
);

-- Instruments 테이블
CREATE TABLE IF NOT EXISTS instruments
(
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL
);

-- Sheets 테이블
CREATE TABLE IF NOT EXISTS sheets
(
    id        INT PRIMARY KEY AUTO_INCREMENT,
    title     VARCHAR(255),
    sheet_url VARCHAR(255)
);

-- Songs 테이블
CREATE TABLE IF NOT EXISTS songs
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    composer_id   INT,
    instrument_id INT,
    sheet_id      INT,
    title         VARCHAR(255) NOT NULL,
    description   TEXT,
    performer     VARCHAR(255),
    runtime       INT,
    level         INT,
    created_at    DATE,
    audio_url     VARCHAR(255),
    FOREIGN KEY (composer_id) REFERENCES composers (id),
    FOREIGN KEY (instrument_id) REFERENCES instruments (id),
    FOREIGN KEY (sheet_id) REFERENCES sheets (id)
);

-- Moods 테이블
CREATE TABLE IF NOT EXISTS moods
(
    id         INT PRIMARY KEY AUTO_INCREMENT,
    type       VARCHAR(255) NOT NULL,
    created_at DATETIME(6)  NOT NULL
);

-- Song_Moods 테이블
CREATE TABLE IF NOT EXISTS song_moods
(
    song_id INT NOT NULL,
    mood_id INT NOT NULL,
    PRIMARY KEY (song_id, mood_id),
    FOREIGN KEY (song_id) REFERENCES songs (id),
    FOREIGN KEY (mood_id) REFERENCES moods (id)
);

-- Challenges 테이블
CREATE TABLE IF NOT EXISTS challenges
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    song_id     INT          NOT NULL,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    challengers INT DEFAULT 0,
    likes       INT DEFAULT 0,
    img_url     VARCHAR(255),
    FOREIGN KEY (song_id) REFERENCES songs (id)
);

-- Records 테이블
CREATE TABLE IF NOT EXISTS records
(
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id            BIGINT NOT NULL,
    challenge_id       INT    NOT NULL,
    challenge_title    VARCHAR(255),
    pitch_similarities TEXT,
    tempo_similarities TEXT,
    similarity         FLOAT,
    ai_feedback        TEXT,
    created_at         DATE,
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (challenge_id) REFERENCES challenges (id)
);

-- Posts 테이블
CREATE TABLE IF NOT EXISTS posts
(
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL,
    record_id     BIGINT,
    song_id       INT,
    instrument_id INT,
    similarity    FLOAT,
    video_url     VARCHAR(500) NOT NULL,
    poster_url    VARCHAR(500),
    content       TEXT,
    likes         INT     DEFAULT 0,
    visibility    BOOLEAN DEFAULT TRUE,
    created_at    DATETIME(6),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (record_id) REFERENCES records (id),
    FOREIGN KEY (song_id) REFERENCES songs (id),
    FOREIGN KEY (instrument_id) REFERENCES instruments (id)
);

-- Comments 테이블
CREATE TABLE IF NOT EXISTS comments
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id    BIGINT NOT NULL,
    post_id    BIGINT NOT NULL,
    parent_id  BIGINT,
    content    TEXT   NOT NULL,
    created_at DATETIME(6),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (post_id) REFERENCES posts (id),
    FOREIGN KEY (parent_id) REFERENCES comments (id)
);

-- User_Challenge_Likes 테이블
CREATE TABLE IF NOT EXISTS user_challenge_likes
(
    user_id      BIGINT NOT NULL,
    challenge_id INT    NOT NULL,
    is_active    BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (user_id, challenge_id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (challenge_id) REFERENCES challenges (id)
);

-- User_Post_Likes 테이블
CREATE TABLE IF NOT EXISTS user_post_likes
(
    user_id  BIGINT NOT NULL,
    post_id  BIGINT NOT NULL,
    is_liked BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (user_id, post_id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (post_id) REFERENCES posts (id)
);

-- Streaks 테이블
CREATE TABLE IF NOT EXISTS streaks
(
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL,
    created_at    DATETIME(6),
    activity_type VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users (id)
);