
package projectoracle.example.tiktok.service;

import projectoracle.example.tiktok.Repository.VideoRepository;
import projectoracle.example.tiktok.entity.Video;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    // Get all published videos
    public List<Video> getAllPublishedVideos() {
        return videoRepository
                .findByStatusOrderByCreatedAtDesc("PUBLISHED");
    }

    // Get video by ID
    public Video getVideoById(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Video not found"));
    }

    // Get videos uploaded by a specific user
    public List<Video> getVideosByUser(Long userId) {
        return videoRepository
                .findByUser_UserIdOrderByCreatedAtDesc(userId);
    }

    // Count videos uploaded by a user
    public long countVideosByUser(Long userId) {
        return videoRepository.countByUser_UserId(userId);
    }

    // Calculate total views of a user's videos
    public Long getTotalViewsByUser(Long userId) {
        Long totalViews =
                videoRepository.getTotalViewsByUserId(userId);

        return totalViews == null ? 0L : totalViews;
    }

    // Search videos by title
    public List<Video> searchVideos(String keyword) {
        return videoRepository
                .findByTitleContainingIgnoreCase(keyword);
    }

    // Save video information
    public Video saveVideo(Video video) {
        return videoRepository.save(video);
    }

    // Delete video information
    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }
}
