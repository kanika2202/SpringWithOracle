package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.entity.Video;
import projectoracle.example.tiktok.service.VideoService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.file.Path;

@Controller
public class VideoStreamController {

    private final VideoService videoService;

    @Value("${app.video.storage-path}")
    private String storagePath;

    public VideoStreamController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping("/videos/{id}/stream")
    public ResponseEntity<Resource> stream(@PathVariable("id") Long id) {

        Video video = videoService.getVideoById(id);

        Resource file = new FileSystemResource(
                Path.of(storagePath, video.getVideoName()));

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(video.getVideoType()))
                .body(file);
    }
}