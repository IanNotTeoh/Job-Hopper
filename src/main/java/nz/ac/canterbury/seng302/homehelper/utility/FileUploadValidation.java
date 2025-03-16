package nz.ac.canterbury.seng302.homehelper.utility;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Validation class for upload of images
 */
@Service
public class FileUploadValidation {

    private final long MAX_FILE_BYTES= 10 * 1024 * 1024;

    /**
     * File uploaded to validate for byte size, emptiness and valid content type
     * @param file to validate
     */
    public void validateFile(MultipartFile file) {
        ArrayList<String> errors = new ArrayList<>();

        if(file.isEmpty()) {
            errors.add("Error: File is empty");
        }
        // double check despite checking with application.properties
        if(file.getSize() > MAX_FILE_BYTES) {
            errors.add("Error: Image must be less than 10MB");
        }

        String contentType = file.getContentType();
        String[] validContentTypes = {"image/png", "image/jpg", "image/jpeg", "image/svg"};
        if (!Arrays.asList(validContentTypes).contains(contentType)){
            errors.add("Error: Image must be of type png, jpg or svg");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("<br>", errors));
        }
    }
}
