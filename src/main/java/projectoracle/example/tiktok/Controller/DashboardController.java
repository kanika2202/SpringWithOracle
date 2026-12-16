
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.Repository.UserRepository;
import projectoracle.example.tiktok.Repository.VideoRepository;



import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final VideoRepository videoRepository;

    public DashboardController(
            UserRepository userRepository,
            VideoRepository videoRepository) {

        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        // Count all users
        long totalUsers = userRepository.count();

        // Count all videos
        long totalVideos = videoRepository.count();

        // Calculate total views
        long totalViews = videoRepository.findAll()
                .stream()
                .mapToLong(video ->
                    video.getViewCount() == null
                        ? 0L
                        : video.getViewCount()
                )
                .sum();

        // Send statistics to HTML
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalVideos", totalVideos);
        model.addAttribute("totalViews", totalViews);

        return "admin/dashboard";
    }
}
