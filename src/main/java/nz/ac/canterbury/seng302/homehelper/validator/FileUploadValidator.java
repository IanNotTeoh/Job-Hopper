package nz.ac.canterbury.seng302.homehelper.validator;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;

import static nz.ac.canterbury.seng302.homehelper.constants.ValidationMessages.*;

/**
 * Validation class for upload of images
 */
@Service
public class FileUploadValidator {
    private final long MAX_FILE_BYTES = 10 * 1024 * 1024;

    /**
     * File uploaded to validate for byte size, emptiness and valid content type
     *
     * @param file to validate
     */
    public void validateFile(MultipartFile file) {
        ArrayList<String> errors = new ArrayList<String>();

        if (file.isEmpty()) {
            errors.add(EMPTY_FILE);
        }

        if (file.getSize() > MAX_FILE_BYTES) {
            errors.add(INVALID_IMAGE_SIZE);
        }

        String contentType = file.getContentType();
        String fileExtension = getFileExtension(file.getName());
        String[] validContentTypes = {"image/png", "image/jpeg", "image/svg+xml"};
        if (fileExtension == null && !Arrays.asList(validContentTypes).contains(contentType)) {
            errors.add(INVALID_IMAGE_TYPE);
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("<br>", errors));
        }
    }

    /**
     * Retrieves the filename extension
     *
     * @param fileName of the file user wants to upload
     * @return the extension name or null
     */
    private String getFileExtension(String fileName) {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf(".") + 1);
        }
        return null;
    }
}
