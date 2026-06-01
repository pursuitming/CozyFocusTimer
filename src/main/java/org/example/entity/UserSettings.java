package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSettings {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(length = 10)
    @Builder.Default
    private String theme = "dark";

    @Column(length = 20)
    @Builder.Default
    private String scene = "rain";

    @Column(name = "focus_dur")
    @Builder.Default
    private Integer focusDur = 25;

    @Column(name = "short_dur")
    @Builder.Default
    private Integer shortDur = 5;

    @Column(name = "long_dur")
    @Builder.Default
    private Integer longDur = 15;

    @Builder.Default
    private Integer goal = 4;

    @Column(length = 20)
    @Builder.Default
    private String chime = "chime";

    @Column(name = "auto_start")
    @Builder.Default
    private Boolean autoStart = false;

    @Column(name = "settings_json", columnDefinition = "TEXT")
    private String settingsJson;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @MapsId
    private User user;
}
