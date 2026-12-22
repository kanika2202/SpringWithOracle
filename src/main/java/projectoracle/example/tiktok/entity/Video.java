
package projectoracle.example.tiktok.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "VIDEOS")
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "VIDEO_ID")
    private Long videoId;

    // Relationship with User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Column(name = "TITLE", length = 255)
    private String title;

    // CLOB
    @Lob
    @Column(name = "CAPTION")
    private String caption;

    // BFILE is handled separately using JDBC
    @Column(name = "VIDEO_NAME", nullable = false)
    private String videoName;

    // Video Type: SHORT_VIDEO, LONG_VIDEO, TUTORIAL
    @Column(name = "VIDEO_TYPE", nullable = false)
    private String videoType;

    // Video Category: EDUCATION, COMEDY, MUSIC, GAMING...
    @Column(name = "VIDEO_CATEGORY", length = 100)
    private String videoCategory;

    @Column(name = "VIDEO_SIZE", nullable = false)
    private Long videoSize;

    @Column(name = "VIEW_COUNT")
    private Long viewCount = 0L;

    @Column(name = "STATUS")
    private String status = "PUBLISHED";

    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (viewCount == null) {
            viewCount = 0L;
        }

        if (status == null) {
            status = "PUBLISHED";
        }
    }

    // Getters and Setters

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getVideoName() {
        return videoName;
    }

    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }

    public String getVideoType() {
        return videoType;
    }

    public void setVideoType(String videoType) {
        this.videoType = videoType;
    }

    // Video Category Getter and Setter
    public String getVideoCategory() {
        return videoCategory;
    }

    public void setVideoCategory(String videoCategory) {
        this.videoCategory = videoCategory;
    }

    public Long getVideoSize() {
        return videoSize;
    }

    public void setVideoSize(Long videoSize) {
        this.videoSize = videoSize;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}