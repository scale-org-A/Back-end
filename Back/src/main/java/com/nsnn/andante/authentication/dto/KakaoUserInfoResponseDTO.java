package com.nsnn.andante.authentication.dto;

import lombok.Data;
@Data
public class KakaoUserInfoResponseDTO implements UserInfoResponseDTO{
    private Long id;
    private String connected_at;
    private KakaoAccount kakao_account;

    @Data
    public static class KakaoAccount {
        private String email;
        private Profile profile;
        private String name;
        public String birthYear;
        public String birthDay;
        public String gender;
        public String phoneNumber;

        @Data
        public static class Profile {
            private String nickname;
            private String profile_image_url;
            private String thumbnail_image_url;
        }
    }
}
