package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "achievements", uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_ach", columnNames = {"user_id", "ach_key"})
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "ach_key", nullable = false, length = 50)
    private String achKey;

    @Column(name = "unlocked_at")
    @Builder.Default
    private LocalDateTime unlockedAt = LocalDateTime.now();
}
