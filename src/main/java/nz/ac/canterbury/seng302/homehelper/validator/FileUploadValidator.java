package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.controller.UserProfileController;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Validation class for upload of images
 */
@Service
public class FileUploadValidator {
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);
    private final long MAX_FILE_BYTES= 10 * 1024 * 1024;

    /**
     * File uploaded to validate for byte size, emptiness and valid content type
     * @param file to validate
     */
    public void validateFile(MultipartFile file) throws FileUploadException {
        ArrayList<String> errors = new ArrayList<String>();

        if(file.isEmpty()) {
            errors.add("File is empty");
        }

        if(file.getSize() > MAX_FILE_BYTES) {
            errors.add("Image must be less than 10MB");
        }

        String contentType = file.getContentType();
        String fileExtension = getFileExtension(file.getName());
        String[] validContentTypes = {"image/png", "image/jpg", "image/jpeg", "image/svg", "image/svg+xml"};
        if (fileExtension== null && !Arrays.asList(validContentTypes).contains(contentType)){
            errors.add("Image must be of type png, jpg or svg");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("<br>", errors));
        }
    }

    /**
     * Retrieves the filename extension
     * @param fileName of the file user wants to upload
     * @return the extension name or null
     */
    private String getFileExtension(String fileName ){
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf(".") + 1);
        }
        return null;
    }
}
