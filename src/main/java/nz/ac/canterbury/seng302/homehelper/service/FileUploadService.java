package nz.ac.canterbury.seng302.homehelper.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * Service class for business logic of uploading files
 */
@Service
public class FileUploadService {

    public static final String RESOURCES_STATIC_IMAGES = "/resources/static/images/";
    private Logger logger = LoggerFactory.getLogger(FileUploadService.class);

    /**
     * Uploads files into external directory /tmp/uploads
     * Filepath is saved in local storage. If directory doesn't exist, its created
     *
     * @param file uploaded file
     * @return filepath of where file is saved to
     * @throws IOException if file upload fails
     */
    public String uploadFile(MultipartFile file) throws IOException {
        String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();

        // Check directory exists, otherwise make one
        File uploadDir = new File(currentDir, RESOURCES_STATIC_IMAGES);
        if (!uploadDir.exists()) {
            if (uploadDir.mkdirs()) {
                logger.info("Image directory has been created");
            } else {
                logger.error("Image directory could not be created");
            }
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IOException("Invalid file name");
        }
        File destinationFile = new File(uploadDir, originalFilename);

        // Copy the file to the destination directory
        file.transferTo(destinationFile);

        return destinationFile.getAbsolutePath();
    }

    /**
     * Delete existing profile pic off of filesystem
     *
     * @param filePath of file to delete
     */
    public void deleteExistingProfilePic(String filePath) {
        File existingProfilePic = new File(filePath);
        if (existingProfilePic.exists()) {
            existingProfilePic.delete();
        }
    }
}
