
package projectoracle.example.tiktok.Controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/videos/{videoId}")
public class SocialController {

    private final JdbcTemplate db;

    public SocialController(JdbcTemplate db) {
        this.db = db;
    }

    // Get current logged-in user ID
    private Long userId(Principal p) {

        if (p == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Please login first"
            );
        }

        try {
            return db.queryForObject(
                "SELECT USER_ID FROM USERS WHERE USERNAME = ? OR EMAIL = ?",
                Long.class,
                p.getName(),
                p.getName()
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User not found"
            );
        }
    }

    // Check Video ID
    private void checkVideo(Long videoId) {

        Integer count = db.queryForObject(
            "SELECT COUNT(*) FROM VIDEOS WHERE VIDEO_ID = ?",
            Integer.class,
            videoId
        );

        if (count == null || count == 0) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Video not found"
            );
        }
    }

    // =====================================
    // GET LIKE AND COMMENT
    // =====================================
    @GetMapping("/social")
    public Map<String, Object> getSocial(
            @PathVariable("videoId") Long videoId) {

        checkVideo(videoId);

        Integer likes = db.queryForObject(
            "SELECT COUNT(*) FROM LIKES WHERE VIDEO_ID = ?",
            Integer.class,
            videoId
        );

        List<Map<String, Object>> comments = db.query(
            "SELECT u.USERNAME, c.COMMENT_TEXT, c.CREATED_AT " +
            "FROM COMMENTS c " +
            "JOIN USERS u ON u.USER_ID = c.USER_ID " +
            "WHERE c.VIDEO_ID = ? " +
            "ORDER BY c.CREATED_AT ASC",
            (rs, rowNum) -> {

                Map<String, Object> comment = new HashMap<>();

                comment.put("username", rs.getString("USERNAME"));
                comment.put("text", rs.getString("COMMENT_TEXT"));

                java.sql.Timestamp createdAt =
                    rs.getTimestamp("CREATED_AT");

                comment.put(
                    "createdAt",
                    createdAt != null ? createdAt.toString() : ""
                );

                return comment;
            },
            videoId
        );

        return Map.of(
            "likes", likes != null ? likes : 0,
            "comments", comments
        );
    }

    // =====================================
    // LIKE / UNLIKE VIDEO
    // =====================================
    @PostMapping("/like")
    public Map<String, Object> toggleLike(
            @PathVariable("videoId") Long videoId,
            Principal p) {

        checkVideo(videoId);

        Long uid = userId(p);

        int removed = db.update(
            "DELETE FROM LIKES WHERE USER_ID = ? AND VIDEO_ID = ?",
            uid,
            videoId
        );

        boolean liked = false;

        if (removed == 0) {

            db.update(
                "INSERT INTO LIKES (USER_ID, VIDEO_ID) VALUES (?, ?)",
                uid,
                videoId
            );

            liked = true;
        }

        Integer totalLikes = db.queryForObject(
            "SELECT COUNT(*) FROM LIKES WHERE VIDEO_ID = ?",
            Integer.class,
            videoId
        );

        return Map.of(
            "success", true,
            "liked", liked,
            "likes", totalLikes != null ? totalLikes : 0
        );
    }

    // =====================================
    // ADD COMMENT
    // =====================================
    @PostMapping("/comments")
    public Map<String, Object> addComment(
            @PathVariable("videoId") Long videoId,
            @RequestBody Map<String, String> body,
            Principal p) {

        checkVideo(videoId);

        Long uid = userId(p);

        String commentText = body.getOrDefault("text", "").trim();

        if (commentText.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Comment cannot be empty"
            );
        }

        db.update(
            "INSERT INTO COMMENTS (USER_ID, VIDEO_ID, COMMENT_TEXT) " +
            "VALUES (?, ?, ?)",
            uid,
            videoId,
            commentText
        );

        return Map.of(
            "success", true,
            "message", "Comment added successfully"
        );
    }

    // =====================================
    // SAVE VIDEO
    // =====================================
    @PostMapping("/save")
    public Map<String, Object> saveVideo(
            @PathVariable("videoId") Long videoId,
            Principal p) {

        checkVideo(videoId);

        Long uid = userId(p);

        Integer count = db.queryForObject(
            "SELECT COUNT(*) FROM SAVED_VIDEOS " +
            "WHERE USER_ID = ? AND VIDEO_ID = ?",
            Integer.class,
            uid,
            videoId
        );

        if (count == null || count == 0) {

            db.update(
                "INSERT INTO SAVED_VIDEOS (USER_ID, VIDEO_ID) " +
                "VALUES (?, ?)",
                uid,
                videoId
            );
        }

        return Map.of(
            "success", true,
            "saved", true,
            "message", "Video saved successfully"
        );
    }

    // =====================================
    // UNSAVE VIDEO
    // =====================================
    @DeleteMapping("/save")
    public Map<String, Object> unsaveVideo(
            @PathVariable("videoId") Long videoId,
            Principal p) {

        checkVideo(videoId);

        Long uid = userId(p);

        db.update(
            "DELETE FROM SAVED_VIDEOS " +
            "WHERE USER_ID = ? AND VIDEO_ID = ?",
            uid,
            videoId
        );

        return Map.of(
            "success", true,
            "saved", false,
            "message", "Video removed from saved"
        );
    }

    // =====================================
    // CHECK SAVED STATUS
    // =====================================
    @GetMapping("/save")
    public Map<String, Object> checkSaved(
            @PathVariable("videoId") Long videoId,
            Principal p) {

        checkVideo(videoId);

        Long uid = userId(p);

        Integer count = db.queryForObject(
            "SELECT COUNT(*) FROM SAVED_VIDEOS " +
            "WHERE USER_ID = ? AND VIDEO_ID = ?",
            Integer.class,
            uid,
            videoId
        );

        return Map.of(
            "saved", count != null && count > 0
        );
    }

    // =====================================
    // GET ALL SAVED VIDEOS
    // =====================================
    @GetMapping("/saved")
    public List<Map<String, Object>> getSavedVideos(
            @PathVariable("videoId") Long videoId,
            Principal p) {

        Long uid = userId(p);

        return db.query(
            "SELECT v.VIDEO_ID, v.TITLE, v.CAPTION, " +
            "v.VIDEO_NAME, v.VIDEO_TYPE, v.VIDEO_SIZE, " +
            "v.VIEW_COUNT, v.STATUS, v.CREATED_AT, " +
            "u.USERNAME, s.CREATED_AT AS SAVED_AT " +
            "FROM SAVED_VIDEOS s " +
            "JOIN VIDEOS v ON v.VIDEO_ID = s.VIDEO_ID " +
            "JOIN USERS u ON u.USER_ID = v.USER_ID " +
            "WHERE s.USER_ID = ? " +
            "ORDER BY s.CREATED_AT DESC",
            (rs, rowNum) -> {

                Map<String, Object> video = new HashMap<>();

                video.put("videoId", rs.getLong("VIDEO_ID"));
                video.put("title", rs.getString("TITLE"));
                video.put("caption", rs.getString("CAPTION"));
                video.put("videoName", rs.getString("VIDEO_NAME"));
                video.put("videoType", rs.getString("VIDEO_TYPE"));
                video.put("videoSize", rs.getLong("VIDEO_SIZE"));
                video.put("viewCount", rs.getLong("VIEW_COUNT"));
                video.put("status", rs.getString("STATUS"));
                video.put("username", rs.getString("USERNAME"));

                java.sql.Timestamp createdAt =
                    rs.getTimestamp("CREATED_AT");

                video.put(
                    "createdAt",
                    createdAt != null ? createdAt.toString() : ""
                );

                java.sql.Timestamp savedAt =
                    rs.getTimestamp("SAVED_AT");

                video.put(
                    "savedAt",
                    savedAt != null ? savedAt.toString() : ""
                );

                return video;
            },
            uid
        );
    }
}
