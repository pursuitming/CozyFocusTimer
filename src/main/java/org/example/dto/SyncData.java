package org.example.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SyncData {
    private List<TaskDTO> tasks;
    private List<FocusRecordDTO> focusRecords;
    private List<String> achievements;
    private List<JournalDTO> journal;
    private Map<String, Object> settings;
    private Map<String, DayStat> history;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class FocusRecordDTO {
        private String startedAt;
        private String endedAt;
        private Integer duration;
        private String mode;
        private String tag;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class JournalDTO {
        private String date;
        private String time;
        private String text;
        private String tag;
        private Integer sessions;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DayStat {
        private Integer min;
        private Integer sessions;
    }
}
