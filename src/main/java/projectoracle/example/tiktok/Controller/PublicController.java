
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.service.VideoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PublicController {

    private final VideoService videoService;

    public PublicController(VideoService videoService) {
        this.videoService = videoService;
    }

    // Public homepage
    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute(
                "videos",
                videoService.getAllPublishedVideos()
        );

        return "public/index";
    }

    // Search videos
    @GetMapping("/search")
    public String search(
            @RequestParam String keyword,
            Model model) {

        model.addAttribute(
                "videos",
                videoService.searchVideos(keyword)
        );

        return "public/index";
    }
}
