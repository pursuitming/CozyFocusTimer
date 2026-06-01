package org.example.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TaskDTO {
    private Long id;
    private String text;
    private Boolean done;
    private String tag;
    private Integer priority;
    private String remindTime;
    private Integer sortOrder;
}
