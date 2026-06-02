package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.FriendDTO;
import org.example.entity.FriendInteraction;
import org.example.entity.User;
import org.example.repository.FriendInteractionRepository;
import org.example.repository.UserRepository;
import org.example.service.FriendService;
import org.example.websocket.NotificationWebSocketHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;
    private final FriendInteractionRepository interactionRepository;
    private final NotificationWebSocketHandler notificationHandler;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<FriendDTO>> getFriends(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(friendService.getFriends(userId));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendDTO>> getRequests(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(friendService.getPendingRequests(userId));
    }

    @PostMapping("/request/{friendId}")
    public ResponseEntity<?> sendRequest(Authentication auth, @PathVariable Long friendId) {
        Long userId = (Long) auth.getPrincipal();
        try {
            friendService.sendRequest(userId, friendId);
            return ResponseEntity.ok(Map.of("ok", true, "message", "请求已发送"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/accept/{requestId}")
    public ResponseEntity<?> accept(Authentication auth, @PathVariable Long requestId) {
        Long userId = (Long) auth.getPrincipal();
        try {
            friendService.acceptRequest(requestId, userId);
            return ResponseEntity.ok(Map.of("ok", true, "message", "已接受"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/reject/{requestId}")
    public ResponseEntity<?> reject(Authentication auth, @PathVariable Long requestId) {
        Long userId = (Long) auth.getPrincipal();
        try {
            friendService.rejectRequest(requestId, userId);
            return ResponseEntity.ok(Map.of("ok", true, "message", "已拒绝"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{friendId}")
    public ResponseEntity<?> remove(Authentication auth, @PathVariable Long friendId) {
        Long userId = (Long) auth.getPrincipal();
        try {
            friendService.removeFriend(userId, friendId);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<FriendDTO>> search(Authentication auth, @RequestParam String q) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(friendService.searchUsers(q, userId));
    }

    @PostMapping("/{friendId}/flower")
    public ResponseEntity<?> sendFlower(Authentication auth, @PathVariable Long friendId) {
        Long userId = (Long) auth.getPrincipal();
        FriendInteraction interaction = FriendInteraction.builder()
                .fromUserId(userId)
                .toUserId(friendId)
                .type("flower")
                .build();
        interactionRepository.save(interaction);
        long flowers = interactionRepository.countFlowers(friendId);

        // 推送通知给接收方
        User sender = userRepository.findById(userId).orElse(null);
        String nickname = sender != null ? sender.getNickname() : "好友";
        notificationHandler.sendToUser(friendId, Map.of(
                "type", "flower",
                "fromUserId", userId,
                "fromNickname", nickname,
                "message", nickname + " 送了你一朵花 🌸"
        ));

        return ResponseEntity.ok(Map.of("ok", true, "flowers", flowers));
    }

    @PostMapping("/{friendId}/like")
    public ResponseEntity<?> sendLike(Authentication auth, @PathVariable Long friendId) {
        Long userId = (Long) auth.getPrincipal();
        FriendInteraction interaction = FriendInteraction.builder()
                .fromUserId(userId)
                .toUserId(friendId)
                .type("like")
                .build();
        interactionRepository.save(interaction);

        // 推送通知给接收方
        User sender = userRepository.findById(userId).orElse(null);
        String nickname = sender != null ? sender.getNickname() : "好友";
        notificationHandler.sendToUser(friendId, Map.of(
                "type", "like",
                "fromUserId", userId,
                "fromNickname", nickname,
                "message", nickname + " 给你点了赞 👍"
        ));

        return ResponseEntity.ok(Map.of("ok", true));
    }

    @GetMapping("/{friendId}/flowers")
    public ResponseEntity<?> getFlowers(Authentication auth, @PathVariable Long friendId) {
        long flowers = interactionRepository.countFlowers(friendId);
        return ResponseEntity.ok(Map.of("flowers", flowers));
    }
}
