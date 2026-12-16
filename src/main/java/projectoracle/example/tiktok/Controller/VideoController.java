
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.service.VideoFileService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/admin/videos")
public class VideoController {

    private final VideoFileService videoFileService;

    public VideoController(VideoFileService videoFileService) {
        this.videoFileService = videoFileService;
    }

    // Upload video
    @PostMapping("/upload")
    public ResponseEntity<?> uploadVideo(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId,
            @RequestParam("title") String title,
            @RequestParam(value = "caption", required = false)
                    String caption) {

        try {
            String fileName = videoFileService.uploadVideo(
                    file,
                    userId,
                    title,
                    caption
            );

            return ResponseEntity.ok(
                    "Video uploaded successfully: " + fileName
            );

        } catch (IOException | IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }
}
