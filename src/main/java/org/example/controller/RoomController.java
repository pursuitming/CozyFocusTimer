package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.RoomDTO;
import org.example.entity.RoomMessage;
import org.example.repository.RoomMessageRepository;
import org.example.service.RoomService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;
    private final RoomMessageRepository messageRepository;

    @PostMapping
    public ResponseEntity<?> create(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        String name = body.getOrDefault("name", "专注小窝");
        try {
            RoomDTO room = roomService.createRoom(userId, name);
            return ResponseEntity.ok(room);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoom(Authentication auth, @PathVariable Long id) {
        try {
            RoomDTO room = roomService.getRoom(id);
            return ResponseEntity.ok(room);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<?> join(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        try {
            roomService.joinRoom(id, userId);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<?> leave(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        roomService.leaveRoom(id, userId);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @GetMapping("/my")
    public ResponseEntity<List<RoomDTO>> myRooms(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(roomService.getMyRooms(userId));
    }

    @GetMapping("/public")
    public ResponseEntity<List<RoomDTO>> publicRooms(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(roomService.getPublicRooms(userId));
    }

    @PostMapping("/{id}/focus")
    public ResponseEntity<?> updateFocus(Authentication auth, @PathVariable Long id, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        String task = body.get("task");
        try {
            roomService.updateFocusStatus(id, userId, task);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<?> getMessages(Authentication auth, @PathVariable Long id,
                                         @RequestParam(defaultValue = "50") int limit) {
        List<RoomMessage> messages = messageRepository.findByRoomIdOrderByCreatedAtDesc(id, PageRequest.of(0, limit));
        List<Map<String, Object>> result = messages.stream().map(m -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", m.getId());
            map.put("userId", m.getUserId());
            map.put("nickname", m.getNickname());
            map.put("content", m.getContent());
            map.put("type", m.getType());
            map.put("createdAt", m.getCreatedAt().toString());
            return map;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}
