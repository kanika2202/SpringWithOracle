package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.service.VideoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicController {

    private final VideoService videoService;

    public PublicController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("videos", videoService.getAllPublishedVideos());
        addAuthenticationAttributes(authentication, model);
        return "public/index";
    }

    @GetMapping("/search")
    public String search(@RequestParam("keyword") String keyword,
                         Authentication authentication,
                         Model model) {
        model.addAttribute("videos", videoService.searchVideos(keyword));
        model.addAttribute("keyword", keyword);
        addAuthenticationAttributes(authentication, model);
        return "public/index";
    }

    private void addAuthenticationAttributes(Authentication authentication,
                                             Model model) {
        boolean loggedIn = authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName());

        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("username", loggedIn ? authentication.getName() : "");
    }
}