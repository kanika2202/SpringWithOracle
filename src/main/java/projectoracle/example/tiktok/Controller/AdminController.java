
package projectoracle.example.tiktok.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    // Show Admin Login
    @GetMapping("/admin/login")
    public String login() {
        return "admin/login";
    }

    // Show Admin Dashboard
    @GetMapping("/admin/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }
}
