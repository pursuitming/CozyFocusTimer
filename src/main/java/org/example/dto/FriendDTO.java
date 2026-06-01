package org.example.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FriendDTO {
    private Long id;
    private Long userId;
    private Long friendId;
    private String username;
    private String nickname;
    private String status;
    private Boolean isOnline;
    private Boolean isFocusing;
    private String focusTask;
    private Long todayMin;
    private Long todaySessions;
}
