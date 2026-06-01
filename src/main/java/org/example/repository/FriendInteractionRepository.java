package org.example.repository;

import org.example.entity.FriendInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FriendInteractionRepository extends JpaRepository<FriendInteraction, Long> {

    @Query("SELECT COUNT(f) FROM FriendInteraction f WHERE f.toUserId = :userId AND f.type = 'flower'")
    long countFlowers(@Param("userId") Long userId);

    @Query("SELECT f FROM FriendInteraction f WHERE (f.fromUserId = :userId AND f.toUserId = :friendId) OR (f.fromUserId = :friendId AND f.toUserId = :userId) ORDER BY f.createdAt DESC")
    List<FriendInteraction> findBetween(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
