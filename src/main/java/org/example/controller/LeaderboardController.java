package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.FriendDTO;
import org.example.entity.User;
import org.example.repository.FocusRecordRepository;
import org.example.repository.UserRepository;
import org.example.service.FriendService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final FriendService friendService;
    private final FocusRecordRepository focusRecordRepository;
    private final UserRepository userRepository;

    @GetMapping("/weekly")
    public ResponseEntity<?> weekly(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        LocalDateTime weekStart = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1).atStartOfDay();

        // 获取好友列表
        List<FriendDTO> friends = friendService.getFriends(userId);
        List<Long> userIds = new ArrayList<>();
        userIds.add(userId);
        friends.forEach(f -> userIds.add(f.getFriendId()));

        // 计算每个用户的本周专注分钟数
        List<Map<String, Object>> ranking = userIds.stream().map(uid -> {
            User user = userRepository.findById(uid).orElse(null);
            if (user == null) return null;
            Long totalSec = focusRecordRepository.sumDurationSince(uid, weekStart);
            Long totalMin = totalSec != null ? totalSec / 60 : 0;
            Long sessions = focusRecordRepository.countSince(uid, weekStart);
            Map<String, Object> entry = new HashMap<>();
            entry.put("userId", uid);
            entry.put("nickname", user.getNickname());
            entry.put("username", user.getUsername());
            entry.put("totalMin", totalMin);
            entry.put("sessions", sessions);
            entry.put("isMe", uid.equals(userId));
            return entry;
        }).filter(Objects::nonNull)
          .sorted((a, b) -> Long.compare((Long) b.get("totalMin"), (Long) a.get("totalMin")))
          .collect(Collectors.toList());

        return ResponseEntity.ok(ranking);
    }
}
