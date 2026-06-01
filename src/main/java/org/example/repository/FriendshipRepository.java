package org.example.repository;

import org.example.entity.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("SELECT f FROM Friendship f WHERE (f.userId = :userId OR f.friendId = :userId) AND f.status = 'accepted'")
    List<Friendship> findAcceptedFriends(@Param("userId") Long userId);

    @Query("SELECT f FROM Friendship f WHERE f.friendId = :userId AND f.status = 'pending'")
    List<Friendship> findPendingRequests(@Param("userId") Long userId);

    @Query("SELECT f FROM Friendship f WHERE f.userId = :userId AND f.friendId = :friendId")
    Optional<Friendship> findByUserAndFriend(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Query("SELECT f FROM Friendship f WHERE (f.userId = :userId AND f.friendId = :friendId) OR (f.userId = :friendId AND f.friendId = :userId)")
    Optional<Friendship> findAnyBetween(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM Friendship f WHERE ((f.userId = :a AND f.friendId = :b) OR (f.userId = :b AND f.friendId = :a)) AND f.status = 'accepted'")
    boolean areFriends(@Param("a") Long a, @Param("b") Long b);
}
