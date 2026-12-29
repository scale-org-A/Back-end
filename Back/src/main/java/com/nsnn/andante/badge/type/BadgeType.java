package com.nsnn.andante.badge.type;

import lombok.Getter;

@Getter
public enum BadgeType {
    // 일일 챌린지 끝날 때 관련
    DAILY_FIRST             ("챔피언", "일일 챌린지에서 영광스러운 1위를 달성했습니다!", 5000),
    DAILY_SECOND            ("은메달", "일일 챌린지에서 빛나는 2위를 달성했습니다!", 4000),
    DAILY_THIRD             ("동메달", "일일 챌린지에서 값진 3위를 달성했습니다!", 3000),

    // 챌린지 업로드 관련
    FIRST_UPLOAD            ("시작이 반이다", "챌린지에 처음으로 참여한 당신의 성장을 응원합니다 :)", 500),
    SIMILARITY_70           ("더 높은 층으로", "유사도 70%를 달성하여 실력이 한층 성장했습니다!", 1500),
    SIMILARITY_80           ("연주의 정석", "유사도 80%를 달성하여 뛰어난 실력을 보여주었습니다!", 2000),
    SIMILARITY_90           ("음악의 신", "유사도 90%를 달성하여 거의 완벽한 연주를 선보였습니다!", 2500),
    FIRST_BEETHOVEN         ("베토벤 주니어", "베토벤의 곡에 첫 도전했습니다!", 500),
    FIRST_CHOPIN            ("쇼팽 주니어", "쇼팽의 곡에 첫 도전했습니다!", 500),
    FIRST_BACH              ("바흐 주니어", "바흐의 곡에 첫 도전했습니다!", 500),
    FIRST_SCHUBERT          ("슈베르트 주니어", "슈베르트의 곡에 첫 도전했습니다!", 500),
    FIRST_MOZART            ("모차르트 주니어", "모차르트의 곡에 첫 도전했습니다!", 500),
    CHALLENGE_ENTHUSIAST    ("장인정신", "한 챌린지에 5번 도전하여 끈기를 보여주었습니다!", 1500),
    ALL_CHALLENGES          ("챌린저", "모든 챌린지에 참여하여 진정한 마스터가 되었습니다!", 20000),
    FIRST_EASY              ("새싹 연주러", "초급 곡에 첫 도전하여 피아노 여정을 시작했습니다!", 100),
    FIRST_MEDIUM            ("중급 연주러", "중급 곡에 도전하여 실력이 한층 성장했습니다!", 300),
    FIRST_HARD              ("프로 연주러", "고급 곡에 도전하여 진정한 실력자의 면모를 보였습니다!", 500),
                // 유저 활동 관련
    FIRST_JOIN              ("첫 무대", "Andante의 새로운 연주자가 되신 것을 환영합니다!", 500),
    FIRST_FOLLOWING         ("첫인상이 참 좋으세요", "첫 팔로잉으로 다른 연주자와 교류를 시작했습니다!", 300),
    FIRST_FOLLOWER          ("떠오르는 샛별", "첫 팔로워를 얻어 주목받는 연주자가 되었습니다!", 300),
    WEEKLY_STREAK           ("이제는 익숙해!", "7일 연속 도전하여 꾸준한 열정을 보여주었습니다!", 1500),
    LIKE_ANGEL              ("치어리더", "100개의 좋아요를 누르며 따뜻한 응원을 전했습니다!", 500),
    POPULAR                 ("슈퍼스타", "100명의 팔로워를 얻어 인기 연주자가 되었습니다!", 1000),
    LIKED_POSTS             ("사랑둥이", "총 100개의 좋아요를 받아 사랑받는 연주자가 되었습니다!", 2000),

    ;

    private final String title;
    private final String description;
    private final int exp;

    BadgeType(String title, String description, int exp) {
        this.title = title;
        this.description = description;
        this.exp = exp;
    }
}