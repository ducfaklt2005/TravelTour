package com.traveltour.traveltour2.dto.user.response;

public class AuthEmailReponse {
    private String token;

    private String type = "Bearer";

    private UserResponse user;

    public AuthEmailReponse(String token, UserResponse user) {
        this.token = token;
        this.user = user;
    }
}
