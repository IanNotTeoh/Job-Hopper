package nz.ac.canterbury.seng302.homehelper.utility;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Special exception Handler for when user tries to upload image that exceeds 10MB
 * as specified in application properties.
 */
@ControllerAdvice
public class FileUploadExceptionHandler {
    /**
     * Handles MaxUploadSizeExceededException as specified in application.properties
     * Catches exception before image is dealt with at all
     * @param exception for when upload file too large
     * @param model represents view for  error messages
     * @return string for url redirection
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exception, Model model) {
        model.addAttribute("errorMessage", "Image must be less than 10MB");
        return "editProfile.html";
    }
}
