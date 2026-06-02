package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.RoomDTO;
import org.example.entity.FocusRoom;
import org.example.entity.RoomMember;
import org.example.entity.User;
import org.example.repository.FocusRoomRepository;
import org.example.repository.RoomMemberRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final FocusRoomRepository roomRepository;
    private final RoomMemberRepository memberRepository;
    private final UserRepository userRepository;

    @Transactional
    public RoomDTO createRoom(Long userId, String name) {
        User owner = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        FocusRoom room = FocusRoom.builder().name(name).ownerId(userId).build();
        room = roomRepository.save(room);

        // 创建者自动加入
        RoomMember member = RoomMember.builder()
                .roomId(room.getId()).userId(userId).nickname(owner.getNickname()).build();
        memberRepository.save(member);

        return toDTO(room);
    }

    @Transactional
    public void joinRoom(Long roomId, Long userId) {
        FocusRoom room = roomRepository.findById(roomId).orElseThrow(() -> new RuntimeException("房间不存在"));
        if (memberRepository.findByRoomIdAndUserId(roomId, userId).isPresent()) {
            throw new RuntimeException("已在房间中");
        }
        if (memberRepository.countByRoomId(roomId) >= room.getMaxMembers()) {
            throw new RuntimeException("房间已满");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        RoomMember member = RoomMember.builder()
                .roomId(roomId).userId(userId).nickname(user.getNickname()).build();
        memberRepository.save(member);
    }

    @Transactional
    public void leaveRoom(Long roomId, Long userId) {
        memberRepository.deleteByRoomIdAndUserId(roomId, userId);
        // 如果房间空了，删除房间
        if (memberRepository.countByRoomId(roomId) == 0) {
            roomRepository.deleteById(roomId);
        }
    }

    public RoomDTO getRoom(Long roomId) {
        FocusRoom room = roomRepository.findById(roomId).orElseThrow(() -> new RuntimeException("房间不存在"));
        return toDTO(room);
    }

    public List<RoomDTO> getMyRooms(Long userId) {
        List<RoomMember> memberships = memberRepository.findByUserId(userId);
        return memberships.stream().map(m -> {
            FocusRoom room = roomRepository.findById(m.getRoomId()).orElse(null);
            if (room == null) return null;
            return toDTO(room);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public List<RoomDTO> getPublicRooms(Long userId) {
        // 查询用户已加入的房间ID
        List<Long> myRoomIds = memberRepository.findByUserId(userId).stream()
                .map(RoomMember::getRoomId)
                .collect(Collectors.toList());
        // 返回用户未加入的房间
        return roomRepository.findAll().stream()
                .filter(room -> !myRoomIds.contains(room.getId()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateFocusStatus(Long roomId, Long userId, String task) {
        RoomMember member = memberRepository.findByRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new RuntimeException("不在房间中"));
        if (task != null) {
            member.setIsFocusing(true);
            member.setFocusTask(task);
            member.setFocusStartedAt(LocalDateTime.now());
        } else {
            member.setIsFocusing(false);
            member.setFocusTask(null);
            member.setFocusStartedAt(null);
        }
        memberRepository.save(member);
    }

    private RoomDTO toDTO(FocusRoom room) {
        User owner = userRepository.findById(room.getOwnerId()).orElse(null);
        List<RoomMember> members = memberRepository.findByRoomId(room.getId());
        List<RoomDTO.MemberDTO> memberDTOs = members.stream().map(m -> {
            Long focusMin = 0L;
            if (m.getFocusStartedAt() != null && m.getIsFocusing()) {
                focusMin = java.time.Duration.between(m.getFocusStartedAt(), LocalDateTime.now()).toMinutes();
            }
            return RoomDTO.MemberDTO.builder()
                    .userId(m.getUserId())
                    .nickname(m.getNickname())
                    .isFocusing(m.getIsFocusing())
                    .focusTask(m.getFocusTask())
                    .focusMinutes(focusMin)
                    .build();
        }).collect(Collectors.toList());

        return RoomDTO.builder()
                .id(room.getId())
                .name(room.getName())
                .ownerId(room.getOwnerId())
                .ownerName(owner != null ? owner.getNickname() : null)
                .maxMembers(room.getMaxMembers())
                .currentMembers(members.size())
                .members(memberDTOs)
                .build();
    }
}
