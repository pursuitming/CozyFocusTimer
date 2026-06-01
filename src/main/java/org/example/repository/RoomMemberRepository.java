package org.example.repository;

import org.example.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RoomMemberRepository extends JpaRepository<RoomMember, Long> {
    List<RoomMember> findByRoomId(Long roomId);
    Optional<RoomMember> findByRoomIdAndUserId(Long roomId, Long userId);
    List<RoomMember> findByUserId(Long userId);
    void deleteByRoomIdAndUserId(Long roomId, Long userId);

    @Query("SELECT COUNT(r) FROM RoomMember r WHERE r.roomId = :roomId")
    long countByRoomId(@Param("roomId") Long roomId);
}
