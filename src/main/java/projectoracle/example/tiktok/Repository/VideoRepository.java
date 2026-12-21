
package projectoracle.example.tiktok.Repository;

import projectoracle.example.tiktok.entity.Video;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

    // Get all published videos
    List<Video> findByStatusOrderByCreatedAtDesc(String status);

    // Get videos uploaded by a specific user
    List<Video> findByUser_UserIdOrderByCreatedAtDesc(Long userId);

    // Count videos uploaded by a user
    long countByUser_UserId(Long userId);

    // Calculate total views of a user's videos
    @Query("SELECT COALESCE(SUM(v.viewCount), 0) FROM Video v WHERE v.user.userId = :userId")
    Long getTotalViewsByUserId(@Param("userId") Long userId);

    // Search video by title
    List<Video> findByTitleContainingIgnoreCase(String title);
}
