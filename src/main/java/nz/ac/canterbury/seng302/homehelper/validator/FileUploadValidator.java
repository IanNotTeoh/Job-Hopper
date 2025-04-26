package nz.ac.canterbury.seng302.homehelper.validator;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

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
     * @return HashMap<String, String> of errors
     */
    public HashMap<String, String> validateFile(MultipartFile file) {
        HashMap<String, String> errors = new HashMap<>();

        if (file.isEmpty()) {
            addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, EMPTY_FILE);
        }

        if (file.getSize() > MAX_FILE_BYTES) {
            addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, INVALID_IMAGE_SIZE);
        }

        String contentType = file.getContentType();
        String fileExtension = getFileExtension(file.getName());
        String[] validContentTypes = {"image/png", "image/jpeg", "image/svg+xml"};
        if (fileExtension == null && !Arrays.asList(validContentTypes).contains(contentType)) {
            addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, INVALID_IMAGE_TYPE);
        }

        return errors;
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

    /**
     * adds errorAttribute: errorMessage entries to the hashmap of errors
     * if an entry for an errorAttribute already exist, add the new error message as a newline
     * to the entry
     *
     * @param errors         Hashmap of errors
     * @param errorAttribute the errorAttribute
     * @param errorMessage   the errorMessage to be added
     */

    private static void addErrorsToHashMap(HashMap<String, String> errors, String errorAttribute, String errorMessage) {
        if (errors.containsKey(errorAttribute)) {
            errors.put(errorAttribute, errors.get(errorAttribute) + "<br>" + errorMessage);
        } else {
            errors.put(errorAttribute, errorMessage);
        }
    }
}
