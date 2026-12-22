
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.Repository.UserRepository;
import projectoracle.example.tiktok.entity.User;
import projectoracle.example.tiktok.service.VideoFileService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
public class VideoController {

    private final VideoFileService videoFileService;
    private final UserRepository userRepository;

    public VideoController(
            VideoFileService videoFileService,
            UserRepository userRepository) {

        this.videoFileService = videoFileService;
        this.userRepository = userRepository;
    }

    // Open upload form
    @GetMapping("/upload")
    public String showUploadForm() {
        return "videos";
    }

    // Upload video
    @PostMapping("/upload")
    public String uploadVideo(
            @RequestParam("videoFile") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "caption", required = false)
                    String caption,
            @RequestParam("videoCategory") String videoCategory,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            // Get logged-in username
            String username = authentication.getName();

            // Find logged-in user
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() ->
                        new RuntimeException("User not found")
                    );

            // Upload video using logged-in user's ID
            String fileName = videoFileService.uploadVideo(
                    file,
                    user.getUserId(),
                    title,
                    caption,
                    videoCategory
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Video uploaded successfully!"
            );

            return "redirect:/dashboard";

        } catch (Exception e) {

    e.printStackTrace();

    Throwable root = e;
    while (root.getCause() != null) {
        root = root.getCause();
    }

    redirectAttributes.addFlashAttribute(
            "errorMessage",
            root.getMessage()
    );

    return "redirect:/upload";
        }
    }
}
