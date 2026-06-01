package org.example.repository;

import org.example.entity.FocusRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FocusRoomRepository extends JpaRepository<FocusRoom, Long> {
    List<FocusRoom> findByOwnerId(Long ownerId);
}
