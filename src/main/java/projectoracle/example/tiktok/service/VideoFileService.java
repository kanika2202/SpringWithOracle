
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
import java.nio.file.StandardCopyOption;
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
            String caption) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a video file");
        }

        // Get original filename
        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid video filename");
        }

        // Get file extension
        String extension = "";

        int dotIndex = originalName.lastIndexOf(".");

        if (dotIndex >= 0) {
            extension = originalName.substring(dotIndex)
                    .toLowerCase();
        }

        // Allow supported video formats
        if (!extension.matches("\\.(mp4|webm|mov)")) {
            throw new IllegalArgumentException(
                    "Only MP4, WEBM and MOV are allowed");
        }

        // Generate unique filename
        String newFileName =
                UUID.randomUUID() + extension;

        // External storage directory
        Path directory = Paths.get(storagePath);

        Files.createDirectories(directory);

        Path destination =
                directory.resolve(newFileName);

        // Save actual video file
        try {
            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Insert BFILE reference into Oracle
            String sql = """
                INSERT INTO VIDEOS (
                    USER_ID,
                    TITLE,
                    CAPTION,
                    VIDEO_DATA,
                    VIDEO_NAME,
                    VIDEO_TYPE,
                    VIDEO_SIZE,
                    STATUS
                )
                VALUES (
                    ?,
                    ?,
                    ?,
                    BFILENAME('TIKTOK_DIR', ?),
                    ?,
                    ?,
                    ?,
                    'PUBLISHED'
                )
                """;

            int result = jdbcTemplate.update(
                    sql,
                    userId,
                    title,
                    caption,
                    newFileName,
                    newFileName,
                    file.getContentType() != null
                            ? file.getContentType()
                            : "application/octet-stream",
                    file.getSize()
            );

            if (result != 1) {
                throw new RuntimeException(
                        "Video upload failed");
            }

            return newFileName;

        } catch (IOException | RuntimeException e) {

            // Remove external file if database insert fails
            try {
                Files.deleteIfExists(destination);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw e;
        }
    }
}
