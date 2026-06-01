package org.example.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomDTO {
    private Long id;
    private String name;
    private Long ownerId;
    private String ownerName;
    private Integer maxMembers;
    private Integer currentMembers;
    private List<MemberDTO> members;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MemberDTO {
        private Long userId;
        private String nickname;
        private Boolean isFocusing;
        private String focusTask;
        private Long focusMinutes;
    }
}
