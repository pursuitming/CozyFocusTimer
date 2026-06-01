package org.example.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String nickname;
    private String email;

    public static AuthResponse of(String token, Long userId, String username, String nickname, String email) {
        return AuthResponse.builder()
                .token(token)
                .userId(userId)
                .username(username)
                .nickname(nickname)
                .email(email)
                .build();
    }
}
