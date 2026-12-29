package com.nsnn.andante.authentication.dto;

import lombok.Data;

@Data
public class NaverUserInfoResponseDTO implements UserInfoResponseDTO {
    private String resultcode;
    private String message;
    private Response response;

    @Data
    public static class Response {
        private String id;
        private String name;
        private String nickname;
        private String email;
        private String gender;
        private String age;
        private String profile_image;
        private String birthday;
        private String mobile;
    }
}
