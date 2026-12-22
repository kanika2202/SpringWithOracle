
package projectoracle.example.tiktok.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import projectoracle.example.tiktok.entity.Follow;
import projectoracle.example.tiktok.entity.User;

import java.util.List;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {

    // Users I follow
    @Query("""
        SELECT f.following
        FROM Follow f
        WHERE f.follower.userId = :userId
        ORDER BY f.createdAt DESC
    """)
    List<User> findFollowingUsers(@Param("userId") Long userId);

    // Users who follow me
    @Query("""
        SELECT f.follower
        FROM Follow f
        WHERE f.following.userId = :userId
        ORDER BY f.createdAt DESC
    """)
    List<User> findFollowers(@Param("userId") Long userId);

    // Count following
    long countByFollower_UserId(Long userId);

    // Count followers
    long countByFollowing_UserId(Long userId);

    // Check follow relationship
    boolean existsByFollower_UserIdAndFollowing_UserId(
            Long followerId,
            Long followingId
    );

    // Unfollow
    @Modifying
    @Transactional
    @Query("""
        DELETE FROM Follow f
        WHERE f.follower.userId = :followerId
        AND f.following.userId = :followingId
    """)
    void unfollow(
            @Param("followerId") Long followerId,
            @Param("followingId") Long followingId
    );
}
