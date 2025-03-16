package nz.ac.canterbury.seng302.homehelper.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Service class for business logic of uploading files
 */
@Service
public class FileUploadService {
    // Filepath for upload of profile pic storage on external directory default value /tmp/uploads
    @Value("${upload.path}")
    protected String uploadPath;

    /**
     * Set the specific upload path to upload file to
     * @param uploadPath directory for desired file upload
     */
    public void setUploadPath(String uploadPath) {
        this.uploadPath = uploadPath;
    }
    /**
     * Uploads files into external directory /tmp/uploads
     * Filepath is saved in local storage. If directory doesn't exist, its created
     *
     * @param file uploaded file
     * @return filepath of where file is saved to
     * @throws IOException if file upload fails
     */
    public String uploadFile(MultipartFile file) throws IOException {
        if(uploadPath == null || uploadPath.isEmpty()) {
            throw new IllegalArgumentException("Upload path is empty");
        }
        // Check directory exists, otherwise make one
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        // Get filepath name, and save this to user entity
        String filePath = this.uploadPath + file.getOriginalFilename();
        //copy file to filesystem
        file.transferTo(new File(filePath));
        return filePath;
    }
}
