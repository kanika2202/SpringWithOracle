
package projectoracle.example.tiktok.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class VideoFileService {

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.video.storage-path}")
    private String storagePath;

    public VideoFileService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public String uploadVideo(
            MultipartFile file,
            Long userId,
            String title,
            String caption,
            String videoCategory) throws IOException {

        // 1. Validate user ID
        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required");
        }

        // 2. Validate title
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Video title is required");
        }

        title = title.trim();

        if (title.length() > 255) {
            throw new IllegalArgumentException(
                    "Title cannot exceed 255 characters");
        }

        if (videoCategory == null || videoCategory.isBlank()) {
            throw new IllegalArgumentException(
                    "Video category is required");
        }

        videoCategory = videoCategory.trim();

        if (videoCategory.length() > 100) {
            throw new IllegalArgumentException(
                    "Video category cannot exceed 100 characters");
        }

        // 3. Validate video file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a video file");
        }

        // Maximum file size: 100 MB
        if (file.getSize() > 100L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Video size cannot exceed 100 MB");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid video filename");
        }

        // 4. Check file extension
        String extension = "";

        int dotIndex = originalName.lastIndexOf(".");

        if (dotIndex >= 0) {
            extension = originalName.substring(dotIndex)
                    .toLowerCase();
        }

        if (!extension.matches("\\.(mp4|webm|mov)")) {
            throw new IllegalArgumentException(
                    "Only MP4, WEBM and MOV are allowed");
        }

        // 5. Generate unique filename
        String newFileName = UUID.randomUUID() + extension;

        // 6. Create storage directory
        Path directory = Paths.get(storagePath)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(directory);

        Path destination = directory.resolve(newFileName);

        boolean fileSaved = false;

        try {

            // 7. Save actual video file
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination);
            }

            fileSaved = true;

            // 8. Insert video information into Oracle
            String sql = """
                INSERT INTO VIDEOS (
                    USER_ID,
                    TITLE,
                    CAPTION,
                    VIDEO_DATA,
                    VIDEO_NAME,
                    VIDEO_TYPE,
                    VIDEO_CATEGORY,
                    VIDEO_SIZE,
                    VIEW_COUNT,
                    STATUS,
                    CREATED_AT
                )
                VALUES (
                    ?,
                    ?,
                    ?,
                    BFILENAME('TIKTOK_DIR', ?),
                    ?,
                    ?,
                    ?,
                    ?,
                    0,
                    'PUBLISHED',
                    SYSTIMESTAMP
                )
                """;

            String contentType = file.getContentType();

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            int result = jdbcTemplate.update(
                    sql,
                    userId,
                    title,
                    caption,
                    newFileName,
                    newFileName,
                    contentType,
                    videoCategory,
                    file.getSize()
            );

            if (result != 1) {
                throw new RuntimeException(
                        "Video upload failed");
            }

            return newFileName;

        } catch (IOException | RuntimeException e) {

            // Remove saved file if database operation fails
            if (fileSaved) {
                try {
                    Files.deleteIfExists(destination);
                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }

            throw e;
        }
    }
}
