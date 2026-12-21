
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.Repository.UserRepository;
import projectoracle.example.tiktok.Repository.VideoRepository;
import projectoracle.example.tiktok.entity.User;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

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

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        // Get logged-in username
        String username = authentication.getName();

        // Find logged-in user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                    new RuntimeException("User not found")
                );

        // Get videos belonging to this user
        var myVideos = videoRepository
                .findByUser_UserIdOrderByCreatedAtDesc(
                        user.getUserId()
                );

        // Count user's videos
        long totalVideos = videoRepository
                .countByUser_UserId(user.getUserId());

        // Calculate user's total views
        Long totalViews = videoRepository
                .getTotalViewsByUserId(user.getUserId());

        // Send data to dashboard HTML
        model.addAttribute("user", user);
        model.addAttribute("myVideos", myVideos);
        model.addAttribute("totalVideos", totalVideos);
        model.addAttribute("totalViews", totalViews);

        return "dashboard";
    }
}
