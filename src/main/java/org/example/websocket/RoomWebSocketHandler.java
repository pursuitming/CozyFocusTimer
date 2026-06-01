package org.example.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.entity.RoomMessage;
import org.example.entity.User;
import org.example.repository.RoomMessageRepository;
import org.example.repository.UserRepository;
import org.example.security.JwtUtil;
import org.example.service.RoomService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriTemplate;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class RoomWebSocketHandler extends TextWebSocketHandler {

    private final JwtUtil jwtUtil;
    private final RoomService roomService;
    private final RoomMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // roomId -> Set<WebSocketSession>
    private final Map<Long, Set<WebSocketSession>> roomSessions = new ConcurrentHashMap<>();
    // session -> userId
    private final Map<WebSocketSession, Long> sessionUser = new ConcurrentHashMap<>();
    // session -> roomId
    private final Map<WebSocketSession, Long> sessionRoom = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        String token = null;
        if (query != null) {
            for (String param : query.split("&")) {
                if (param.startsWith("token=")) {
                    token = param.substring(6);
                    break;
                }
            }
        }

        if (token == null || !jwtUtil.validateToken(token)) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }

        Long userId = jwtUtil.getUserId(token);
        String path = session.getUri() != null ? session.getUri().getPath() : "";
        Map<String, String> vars = new UriTemplate("/ws/room/{roomId}").match(path);
        Long roomId = vars.containsKey("roomId") ? Long.parseLong(vars.get("roomId")) : null;

        if (roomId == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }

        sessionUser.put(session, userId);
        sessionRoom.put(session, roomId);
        roomSessions.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(session);

        // 广播：用户加入
        broadcast(roomId, Map.of("type", "join", "userId", userId));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long userId = sessionUser.get(session);
        Long roomId = sessionRoom.get(session);
        if (userId == null || roomId == null) return;

        Map<String, Object> msg = objectMapper.readValue(message.getPayload(), Map.class);
        String type = (String) msg.get("type");

        if ("focus-start".equals(type)) {
            String task = (String) msg.get("task");
            roomService.updateFocusStatus(roomId, userId, task);
            broadcast(roomId, Map.of("type", "focus-start", "userId", userId, "task", task != null ? task : ""));
        } else if ("focus-end".equals(type)) {
            roomService.updateFocusStatus(roomId, userId, null);
            broadcast(roomId, Map.of("type", "focus-end", "userId", userId));
        } else if ("chat".equals(type)) {
            String content = (String) msg.get("content");
            if (content != null && !content.trim().isEmpty()) {
                User user = userRepository.findById(userId).orElse(null);
                String nickname = user != null ? user.getNickname() : "匿名";
                RoomMessage roomMsg = RoomMessage.builder()
                        .roomId(roomId).userId(userId).nickname(nickname)
                        .content(content.trim()).type("text").build();
                messageRepository.save(roomMsg);
                broadcast(roomId, Map.of("type", "chat", "userId", userId,
                        "nickname", nickname, "content", content.trim(),
                        "createdAt", roomMsg.getCreatedAt().toString()));
            }
        } else if ("flower".equals(type)) {
            User user = userRepository.findById(userId).orElse(null);
            String nickname = user != null ? user.getNickname() : "匿名";
            RoomMessage roomMsg = RoomMessage.builder()
                    .roomId(roomId).userId(userId).nickname(nickname)
                    .content("🌸").type("flower").build();
            messageRepository.save(roomMsg);
            broadcast(roomId, Map.of("type", "flower", "userId", userId, "nickname", nickname));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = sessionUser.remove(session);
        Long roomId = sessionRoom.remove(session);
        if (roomId != null) {
            Set<WebSocketSession> sessions = roomSessions.get(roomId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) roomSessions.remove(roomId);
            }
            if (userId != null) {
                roomService.updateFocusStatus(roomId, userId, null);
                try {
                    broadcast(roomId, Map.of("type", "leave", "userId", userId));
                } catch (Exception ignored) {}
            }
        }
    }

    private void broadcast(Long roomId, Map<String, Object> message) {
        Set<WebSocketSession> sessions = roomSessions.get(roomId);
        if (sessions == null) return;
        String json;
        try {
            json = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            return;
        }
        TextMessage textMsg = new TextMessage(json);
        for (WebSocketSession s : sessions) {
            if (s.isOpen()) {
                try {
                    s.sendMessage(textMsg);
                } catch (IOException ignored) {}
            }
        }
    }
}
