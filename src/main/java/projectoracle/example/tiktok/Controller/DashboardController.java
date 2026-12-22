
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.Repository.UserRepository;
import projectoracle.example.tiktok.Repository.VideoRepository;
import projectoracle.example.tiktok.Repository.FollowRepository;
import projectoracle.example.tiktok.entity.User;
import projectoracle.example.tiktok.entity.Video;
import projectoracle.example.tiktok.service.EmailReportService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final VideoRepository videoRepository;
    private final FollowRepository followRepository;
    private final EmailReportService emailReportService;
    private final JdbcTemplate jdbcTemplate;

    @Value("${app.video.storage-path}")
    private String storagePath;

    public DashboardController(
            UserRepository userRepository,
            VideoRepository videoRepository,
            FollowRepository followRepository,
            EmailReportService emailReportService,
            JdbcTemplate jdbcTemplate) {

        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
        this.followRepository = followRepository;
        this.emailReportService = emailReportService;
        this.jdbcTemplate = jdbcTemplate;
    }

    // =========================
    // USER DASHBOARD
    // =========================

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        User user = getAuthenticatedUser(authentication);

        List<Video> myVideos =
                videoRepository.findByUser_UserIdOrderByCreatedAtDesc(
                        user.getUserId()
                );

        long totalVideos =
                videoRepository.countByUser_UserId(user.getUserId());

        Long totalViews =
                videoRepository.getTotalViewsByUserId(user.getUserId());

        // Get videos saved by this user
        String savedSql = """
                SELECT
                    v.VIDEO_ID AS "videoId",
                    v.TITLE AS "title",
                    DBMS_LOB.SUBSTR(v.CAPTION, 4000, 1) AS "caption",
                    v.VIEW_COUNT AS "viewCount"
                FROM SAVED_VIDEOS sv
                JOIN VIDEOS v
                    ON sv.VIDEO_ID = v.VIDEO_ID
                WHERE sv.USER_ID = ?
                ORDER BY sv.CREATED_AT DESC
                """;

        List<Map<String, Object>> savedVideos =
                jdbcTemplate.queryForList(
                        savedSql,
                        user.getUserId()
                );

        // Get videos liked by this user
        String likedSql = """
                SELECT
                    v.VIDEO_ID AS "videoId",
                    v.TITLE AS "title",
                    DBMS_LOB.SUBSTR(v.CAPTION, 4000, 1) AS "caption",
                    v.VIEW_COUNT AS "viewCount"
                FROM LIKES l
                JOIN VIDEOS v
                    ON l.VIDEO_ID = v.VIDEO_ID
                WHERE l.USER_ID = ?
                ORDER BY l.CREATED_AT DESC
                """;

        List<Map<String, Object>> likedVideos =
                jdbcTemplate.queryForList(
                        likedSql,
                        user.getUserId()
                );

        // Send data to dashboard HTML
        model.addAttribute("user", user);
        model.addAttribute("myVideos", myVideos);
        model.addAttribute("totalVideos", totalVideos);
        model.addAttribute("totalViews", totalViews);

        model.addAttribute(
                "followingCount",
                followRepository.countByFollower_UserId(user.getUserId())
        );

        model.addAttribute(
                "followerCount",
                followRepository.countByFollowing_UserId(user.getUserId())
        );

        model.addAttribute(
                "categoryReport",
                buildCategoryReport(myVideos)
        );

        model.addAttribute("savedVideos", savedVideos);
        model.addAttribute("likedVideos", likedVideos);

        return "dashboard";
    }

    // =========================
    // FOLLOWING PAGE
    // =========================

    @GetMapping("/dashboard/following")
    public String following(
            Authentication authentication,
            Model model) {

        User user = getAuthenticatedUser(authentication);

        List<User> followingUsers =
                followRepository.findFollowingUsers(user.getUserId());

        model.addAttribute("user", user);
        model.addAttribute("followingUsers", followingUsers);
        model.addAttribute("followingCount", followingUsers.size());

        return "following";
    }

    // =========================
    // UNFOLLOW USER
    // =========================

    @PostMapping("/dashboard/following/{userId}/unfollow")
    @Transactional
    public String unfollow(
            @PathVariable Long userId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getAuthenticatedUser(authentication);

        if (user.getUserId().equals(userId)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You cannot unfollow yourself."
            );

            return "redirect:/dashboard/following";
        }

        if (!followRepository.existsByFollower_UserIdAndFollowing_UserId(
                user.getUserId(), userId)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You are not following this account."
            );

            return "redirect:/dashboard/following";
        }

        followRepository.unfollow(user.getUserId(), userId);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Unfollowed successfully."
        );

        return "redirect:/dashboard/following";
    }

    // =========================
    // EMAIL VIDEO REPORT
    // =========================

    @PostMapping("/dashboard/report/email")
    public String emailReport(
            @RequestParam("recipientEmail") String recipientEmail,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (recipientEmail == null || recipientEmail.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Recipient email is required."
            );

            return "redirect:/dashboard";
        }

        User user = getAuthenticatedUser(authentication);

        List<Video> myVideos =
                videoRepository.findByUser_UserIdOrderByCreatedAtDesc(
                        user.getUserId()
                );

        List<CategorySummary> categoryReport =
                buildCategoryReport(myVideos);

        StringBuilder report = new StringBuilder();

        long totalViews = myVideos.stream()
                .mapToLong(video ->
                        video.getViewCount() == null
                                ? 0L : video.getViewCount())
                .sum();

        report.append("Dashboard Video Report\n")
                .append("User: ").append(user.getUsername()).append('\n')
                .append("Total videos: ").append(myVideos.size()).append('\n')
                .append("Total views: ").append(totalViews).append("\n\n");

        for (CategorySummary summary : categoryReport) {
            report.append(summary.category())
                    .append(": ")
                    .append(summary.videoCount())
                    .append(" videos, ")
                    .append(summary.views())
                    .append(" views\n");
        }

        try {
            emailReportService.sendReport(
                    recipientEmail.trim(),
                    "TikTok Dashboard Video Report",
                    report.toString()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Report sent to " + recipientEmail.trim()
            );

        } catch (IllegalStateException | MailException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/dashboard";
    }

    // =========================
    // EDIT VIDEO
    // =========================

    @PostMapping("/dashboard/videos/{videoId}/edit")
    public String editVideo(
            @PathVariable Long videoId,
            @RequestParam("title") String title,
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam("videoCategory") String videoCategory,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getAuthenticatedUser(authentication);

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() ->
                        new RuntimeException("Video not found"));

        if (!video.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException(
                    "You can only edit your own videos"
            );
        }

        if (title == null || title.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Video title is required."
            );

            return "redirect:/dashboard";
        }

        if (videoCategory == null || videoCategory.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Video category is required."
            );

            return "redirect:/dashboard";
        }

        video.setTitle(title.trim());
        video.setCaption(caption);
        video.setVideoCategory(videoCategory.trim());

        videoRepository.save(video);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Video updated successfully."
        );

        return "redirect:/dashboard";
    }

    // =========================
    // DELETE VIDEO
    // =========================

    @PostMapping("/dashboard/videos/{videoId}/delete")
    public String deleteVideo(
            @PathVariable Long videoId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getAuthenticatedUser(authentication);

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() ->
                        new RuntimeException("Video not found"));

        if (!video.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException(
                    "You can only delete your own videos"
            );
        }

        String videoName = video.getVideoName();

        videoRepository.delete(video);

        if (videoName != null && !videoName.isBlank()) {
            try {
                Path file = Paths.get(storagePath)
                        .toAbsolutePath()
                        .normalize()
                        .resolve(videoName);

                Files.deleteIfExists(file);

            } catch (IOException ignored) {
                // Database record is already deleted.
            }
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Video deleted successfully."
        );

        return "redirect:/dashboard";
    }

    // =========================
    // GET AUTHENTICATED USER
    // =========================

    private User getAuthenticatedUser(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("User is not logged in.");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // =========================
    // CATEGORY REPORT
    // =========================

    private List<CategorySummary> buildCategoryReport(
            List<Video> videos) {

        Map<String, long[]> totals = new LinkedHashMap<>();

        for (Video video : videos) {

            String category = video.getVideoCategory();

            if (category == null || category.isBlank()) {
                category = "Uncategorized";
            } else {
                category = category.trim();
            }

            long[] values = totals.computeIfAbsent(
                    category,
                    key -> new long[2]
            );

            values[0]++;

            values[1] += video.getViewCount() == null
                    ? 0L : video.getViewCount();
        }

        List<CategorySummary> report = new ArrayList<>();

        totals.forEach((category, values) ->
                report.add(
                        new CategorySummary(
                                category,
                                values[0],
                                values[1]
                        )
                )
        );

        return report;
    }

    public record CategorySummary(
            String category,
            long videoCount,
            long views) {
    }
}
