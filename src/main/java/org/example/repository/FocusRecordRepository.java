package org.example.repository;

import org.example.entity.FocusRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface FocusRecordRepository extends JpaRepository<FocusRecord, Long> {
    List<FocusRecord> findByUserIdAndStartedAtBetweenOrderByStartedAtDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(f.duration), 0) FROM FocusRecord f WHERE f.userId = :userId AND f.startedAt >= :since")
    Long sumDurationSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(f) FROM FocusRecord f WHERE f.userId = :userId AND f.startedAt >= :since")
    Long countSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
