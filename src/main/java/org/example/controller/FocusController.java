package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.FocusRecord;
import org.example.repository.FocusRecordRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/focus")
@RequiredArgsConstructor
public class FocusController {

    private final FocusRecordRepository focusRecordRepository;

    @PostMapping("/record")
    public ResponseEntity<?> record(Authentication auth, @RequestBody Map<String, Object> body) {
        Long userId = (Long) auth.getPrincipal();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        FocusRecord record = FocusRecord.builder()
                .userId(userId)
                .startedAt(LocalDateTime.parse((String) body.get("startedAt"), dtf))
                .endedAt(LocalDateTime.parse((String) body.get("endedAt"), dtf))
                .duration((Integer) body.get("duration"))
                .mode((String) body.get("mode"))
                .tag((String) body.get("tag"))
                .build();
        focusRecordRepository.save(record);

        Map<String, Object> result = new HashMap<>();
        result.put("ok", true);
        result.put("id", record.getId());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(Authentication auth,
                                     @RequestParam(defaultValue = "7") int days) {
        Long userId = (Long) auth.getPrincipal();
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        List<FocusRecord> records = focusRecordRepository
                .findByUserIdAndStartedAtBetweenOrderByStartedAtDesc(userId, since, LocalDateTime.now());

        Long totalMin = records.stream().mapToLong(FocusRecord::getDuration).sum() / 60;
        Long totalSessions = (long) records.size();

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("totalMin", totalMin);
        result.put("totalSessions", totalSessions);
        return ResponseEntity.ok(result);
    }
}
