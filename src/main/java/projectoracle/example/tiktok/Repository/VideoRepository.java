package projectoracle.example.tiktok.Repository;
import projectoracle.example.tiktok.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
     // Get all published videos
    List<Video> findByStatusOrderByCreatedAtDesc(
            String status
    );

    // Get videos uploaded by a user
    List<Video> findByUser_UserId(Long userId);

    // Search video by title
    List<Video> findByTitleContainingIgnoreCase(
            String title
    );
}
