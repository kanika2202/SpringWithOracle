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
    //Get all published videos
    public List<Video> getAllPublishedVideos() {
        return videoRepository.findByStatusOrderByCreatedAtDesc("published");
    }
     // Get video by ID
    public Video getVideoById(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Video not found"));
    }

    // Get videos by user
    public List<Video> getVideosByUser(Long userId) {
        return videoRepository.findByUser_UserId(userId);
    }

    // Search videos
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
