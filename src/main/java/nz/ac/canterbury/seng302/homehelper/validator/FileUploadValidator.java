package nz.ac.canterbury.seng302.homehelper.validator;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

/**
 * Validation class for upload of images
 */
@Service
public class FileUploadValidator {

    public static final int TEN_MB_LIMIT = 10 * 1024 * 1024;
    public static final int FIVE_MB_LIMIT = 5 * 1024 * 1024;

    /**
     * adds errorAttribute: errorMessage entries to the hashmap of errors
     * if an entry for an errorAttribute already exist, add the new error message as a newline
     * to the entry
     *
     * @param errors         map of errors
     * @param errorAttribute the errorAttribute
     * @param errorMessage   the errorMessage to be added
     */

    private static void addErrorsToHashMap(Map<String, String> errors, String errorAttribute, String errorMessage) {
        if (errors.containsKey(errorAttribute)) {
            errors.put(errorAttribute, errors.get(errorAttribute) + "<br>" + errorMessage);
        } else {
            errors.put(errorAttribute, errorMessage);
        }
    }

    /**
     * File uploaded to validate for byte size, emptiness and valid content type
     *
     * @param file to validate
     * @return Map<String, String> of errors
     */
    public Map<String, String> validateProfileImageFile(MultipartFile file) {
        HashMap<String, String> errors = new HashMap<>();

        if (file.isEmpty()) {
            addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, EMPTY_FILE);
        }

        if (file.getSize() > TEN_MB_LIMIT) {
            addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, INVALID_PROFILE_IMAGE_SIZE);
        }

        validateImageType(file, errors);

        return errors;
    }

    /**
     * Validator function to validate Job Images for content type, emptiness and if they are less than 5MB
     *
     * @param jobImages List of files to validate
     * @param errors    Map<String, String> of errors
     */
    public void validateJobImage(List<MultipartFile> jobImages, Map<String, String> errors) {
        if (jobImages != null) {
            if (jobImages.size() > 3) {
                addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, JOB_IMAGE_COUNT_LIMIT_EXCEEDED);
            }
            for (MultipartFile image : jobImages) {
                if (image.isEmpty()) {
                    addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, EMPTY_FILE);
                }

                if (image.getSize() >= FIVE_MB_LIMIT) {
                    addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, INVALID_JOB_IMAGE_SIZE);
                }
                validateImageType(image, errors);
            }
        }
    }
    /**
     * Validator function to validate Job Images for content type, emptiness and if they are less than 5MB
     *
     * @param jobImages List of files to validate
     * @param errors    Map<String, String> of errors
     */
    public void validateJobImageEdit(List<MultipartFile> jobImages, Map<String,
            String> errors, int numberOfKeptImages) {
        if (jobImages != null) {
            if (jobImages.size()+numberOfKeptImages > 3) {
                addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, JOB_IMAGE_COUNT_LIMIT_EXCEEDED);
            }
            for (MultipartFile image : jobImages) {
                if (image.isEmpty()) {
                    addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, EMPTY_FILE);
                }

                if (image.getSize() >= FIVE_MB_LIMIT) {
                    addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, INVALID_JOB_IMAGE_SIZE);
                }
                validateImageType(image, errors);
            }
        }
    }

    /**
     * Takes in an image file and checks to see if its either png, jpeg, or svg.
     * <p>
     * If not, it adds an error entry to the errors hashmap
     *
     * @param file   The file to validate
     * @param errors Map<String, String> of errors
     */
    private void validateImageType(MultipartFile file, Map<String, String> errors) {
        String contentType = file.getContentType();
        String fileExtension = getFileExtension(file.getName());
        String[] validContentTypes = {"image/png", "image/jpeg", "image/svg+xml"};
        if (fileExtension == null && !Arrays.asList(validContentTypes).contains(contentType)) {
            addErrorsToHashMap(errors, FILE_ERROR_ATTRIBUTE, INVALID_IMAGE_TYPE);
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