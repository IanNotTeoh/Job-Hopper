package nz.ac.canterbury.seng302.homehelper.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * Service class for business logic of uploading files
 */
@Service
public class FileUploadService {
    private static final Map<String, String> contentTypeToExtension = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/svg+xml", ".svg"
    );
    private final Logger logger = LoggerFactory.getLogger(FileUploadService.class);

    @Value("${app.image-path-directory}")
    private String imagePathDirectory;

    @Value("${app.profile-image-path-directory}")
    private String profileImagePathDirectory;

    @Value("${app.job-image-path-directory}")
    private String jobImagePathDirectory;

    /**
     * Uploads files into external directory /tmp/uploads
     * Filepath is saved in local storage. If directory doesn't exist, its created
     *
     * @param file   uploaded file
     * @param userId the user id for the user
     * @return filepath of where file is saved to
     * @throws IOException if file upload fails
     */
    public String uploadProfileImage(MultipartFile file, Long userId) throws IOException {
        String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();

        // Check directory exists, otherwise make one
        File uploadDir = new File(currentDir, imagePathDirectory + profileImagePathDirectory);
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            logger.error("Could not create profile image directory");
        }

        File destinationFile = new File(uploadDir, "user_" + userId + contentTypeToExtension.get(file.getContentType()));

        file.transferTo(destinationFile);

        return destinationFile.getAbsolutePath();
    }

    public String uploadJobImage(MultipartFile file, Long jobId) throws IOException {
        String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();
        File uploadDir = new File(currentDir, imagePathDirectory + jobImagePathDirectory);
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            logger.error("Could not create job image directory");
        }

        File destinationFile = new File(uploadDir, jobId + "_" + UUID.randomUUID() + contentTypeToExtension.get(file.getContentType()));
        file.transferTo(destinationFile);
        return destinationFile.getAbsolutePath();
    }
}
