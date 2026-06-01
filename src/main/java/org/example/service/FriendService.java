package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.FriendDTO;
import org.example.entity.Friendship;
import org.example.entity.User;
import org.example.repository.FocusRecordRepository;
import org.example.repository.FriendshipRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final FocusRecordRepository focusRecordRepository;

    // 在线用户状态（内存）
    private final Map<Long, Boolean> onlineUsers = new HashMap<>();
    private final Map<Long, String> focusingUsers = new HashMap<>();

    public void setOnline(Long userId, boolean online) {
        if (online) onlineUsers.put(userId, true);
        else onlineUsers.remove(userId);
    }

    public void setFocusing(Long userId, String task) {
        if (task != null) focusingUsers.put(userId, task);
        else focusingUsers.remove(userId);
    }

    public boolean isOnline(Long userId) {
        return onlineUsers.containsKey(userId);
    }

    @Transactional
    public void sendRequest(Long userId, Long friendId) {
        if (userId.equals(friendId)) throw new RuntimeException("不能添加自己为好友");
        if (friendshipRepository.findAnyBetween(userId, friendId).isPresent()) {
            throw new RuntimeException("已经是好友或已有请求");
        }
        Friendship f = Friendship.builder().userId(userId).friendId(friendId).status("pending").build();
        friendshipRepository.save(f);
    }

    @Transactional
    public void acceptRequest(Long requestId, Long userId) {
        Friendship f = friendshipRepository.findById(requestId).orElseThrow(() -> new RuntimeException("请求不存在"));
        if (!f.getFriendId().equals(userId)) throw new RuntimeException("无权操作");
        f.setStatus("accepted");
        friendshipRepository.save(f);
    }

    @Transactional
    public void rejectRequest(Long requestId, Long userId) {
        Friendship f = friendshipRepository.findById(requestId).orElseThrow(() -> new RuntimeException("请求不存在"));
        if (!f.getFriendId().equals(userId)) throw new RuntimeException("无权操作");
        friendshipRepository.delete(f);
    }

    @Transactional
    public void removeFriend(Long userId, Long friendId) {
        Friendship f = friendshipRepository.findAnyBetween(userId, friendId)
                .orElseThrow(() -> new RuntimeException("好友关系不存在"));
        friendshipRepository.delete(f);
    }

    public List<FriendDTO> getFriends(Long userId) {
        List<Friendship> friendships = friendshipRepository.findAcceptedFriends(userId);
        return friendships.stream().map(f -> {
            Long otherId = f.getUserId().equals(userId) ? f.getFriendId() : f.getUserId();
            User user = userRepository.findById(otherId).orElse(null);
            if (user == null) return null;
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            Long todayMin = focusRecordRepository.sumDurationSince(otherId, todayStart);
            if (todayMin != null) todayMin = todayMin / 60;
            Long todaySessions = focusRecordRepository.countSince(otherId, todayStart);
            return FriendDTO.builder()
                    .id(f.getId())
                    .userId(userId)
                    .friendId(otherId)
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .status("accepted")
                    .isOnline(isOnline(otherId))
                    .isFocusing(focusingUsers.containsKey(otherId))
                    .focusTask(focusingUsers.get(otherId))
                    .todayMin(todayMin != null ? todayMin : 0)
                    .todaySessions(todaySessions != null ? todaySessions : 0)
                    .build();
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public List<FriendDTO> getPendingRequests(Long userId) {
        List<Friendship> requests = friendshipRepository.findPendingRequests(userId);
        return requests.stream().map(f -> {
            User user = userRepository.findById(f.getUserId()).orElse(null);
            if (user == null) return null;
            return FriendDTO.builder()
                    .id(f.getId())
                    .userId(f.getUserId())
                    .friendId(userId)
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .status("pending")
                    .build();
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public List<FriendDTO> searchUsers(String keyword, Long currentUserId) {
        List<User> users = userRepository.findByUsernameContainingOrNicknameContaining(keyword, keyword);
        return users.stream()
                .filter(u -> !u.getId().equals(currentUserId))
                .map(u -> FriendDTO.builder()
                        .userId(u.getId())
                        .username(u.getUsername())
                        .nickname(u.getNickname())
                        .isOnline(isOnline(u.getId()))
                        .build())
                .collect(Collectors.toList());
    }
}
