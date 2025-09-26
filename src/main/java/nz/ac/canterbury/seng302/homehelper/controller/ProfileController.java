package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.UserThemeRequest;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

/**
 * This is the controller class for the user profile.
 * Handles the editing of user information and viewing the user profile.
 */
@Controller
public class ProfileController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String ERROR_ATTRIBUTE = "error";
    public static final String UNABLE_TO_OBTAIN_USER_EMAIL = "Unable to obtain user email";
    public static final String ANONYMOUS_USER = "anonymousUser";
    private final FileUploadService fileUploadService;
    private final UserService userService;
    private final FileUploadValidator fileUploadValidation;
    private final SessionValidator sessionValidator;
    private final UserValidator userValidator;
    private final LocationService locationService;
    private final LocationValidator locationValidator;
    private final JobService jobService;
    private final JobPostingService jobPostingService;
    private final ThemeService themeService;
    Logger logger = LoggerFactory.getLogger(ProfileController.class);

    @Autowired
    public ProfileController(UserService userService, FileUploadService fileUploadService, SessionValidator sessionValidator, UserValidator userValidator, FileUploadValidator fileUploadValidation, LocationService locationService, LocationValidator locationValidator, JobService jobService, JobPostingService jobPostingService, ThemeService themeService) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.userValidator = userValidator;
        this.fileUploadService = fileUploadService;
        this.fileUploadValidation = fileUploadValidation;
        this.locationService = locationService;
        this.locationValidator = locationValidator;
        this.jobService = jobService;
        this.jobPostingService = jobPostingService;
        this.themeService = themeService;
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the profile page of that obtained uid.
     * <br><br>
     * If any errors occur, the user is redirected back to the login page instead
     *
     * @return redirect to login on error, else redirect to profile
     */
    @GetMapping("/redirect-user-profile")
    public String redirectToUserProfile() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }
        if (userEmail.equals(ANONYMOUS_USER) || userEmail.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        return "redirect:profile/" + id;
    }

    /**
     * Displays the profile page for the specified user.
     * <p>
     * If the user is not logged in, they are redirected to the login page.
     * If the requested user does not exist, the "notFound.html" page is returned.
     * </p>
     *
     * <p>
     * Additionally:
     * <ul>
     *     <li>Sets the {@code myProfile} attribute to true if the logged-in user
     *         is viewing their own profile, otherwise false.</li>
     *     <li>Determines if the request originated from a job posting page (via the Referer header)
     *         to enable the "Back to Job" button with the Applicants tab
     *         open.If user is owner of profile back to job will never show</li>
     * </ul>
     * </p>
     *
     * @param userId  the ID of the user whose profile is being viewed
     * @param model   the model used to pass profile attributes to the view
     * @param request the HTTP request, used to retrieve the Referer and URI
     * @return the "userProfile" view on success,
     * "notFound.html" if the user does not exist,
     * or a redirect to the login page if the user is not authenticated
     */
    @GetMapping("/profile/{id}")
    public String displayProfile(@PathVariable("id") Long userId, Model model, HttpServletRequest request) {
        if (!sessionValidator.isUserAuthenticated()) {
            return REDIRECT_LOGIN;
        }
        Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);
        if (userToDisplay.isEmpty()) {
            return "notFound.html";
        }
        boolean myProfile = sessionValidator.isUserLoggedIn(userId);

        UserProfile user = userToDisplay.get();

        String backLink = getValidatedJobBackLink(request, myProfile);
        boolean fromJobDetail = (backLink != null);

        addProfileFields(model, user, request, myProfile, backLink, fromJobDetail);
        return "userProfile";
    }


    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the edit profile page of that obtained uid.
     * <br><br>
     * If any errors occur, the user is redirected back to the login page instead
     *
     * @return redirect to log in on error, else redirect to edit profile page
     */
    @GetMapping("/profile/redirect-edit-profile")
    public String redirectEditProfile() {
        String userEmail;

        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }

        if (userEmail.equals(ANONYMOUS_USER)) {
            return REDIRECT_LOGIN;
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);

        if (user.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        return "redirect:/profile/" + id + "/edit-profile";
    }

    /**
     * Displays the edit profile page for the specified user ID.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the login page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name,
     * and email so that the form is pre-filled.
     *
     * @param userId The ID of the user whose profile is to be displayed.
     * @param model  The model containing user details for form pre-filling.
     * @return "editProfile.html" if successful; otherwise, forwards to "/login".
     */
    @GetMapping("/profile/{id}/edit-profile")
    public String displayEditProfile(@PathVariable("id") Long userId, Model model) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName().equals(ANONYMOUS_USER)) {
            model.addAttribute(ERROR_ATTRIBUTE, NOT_LOGGED_IN);
            return REDIRECT_LOGIN;
        }

        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(authentication.getName());

        if (loggedInUser.isEmpty() || !Objects.equals(userId, loggedInUser.get().getUid())) {
            model.addAttribute(ERROR_ATTRIBUTE, INVALID_ACCESS);
            return REDIRECT_LOGIN;
        }

        Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);

        if (userToDisplay.isPresent()) {
            UserProfile user = userToDisplay.get();
            addUserFields(model, user.getFirstName(), user.getLastName(), user.getEmail());
            if (user.getLocation() != null) {
                Location location = user.getLocation();
                addLocationAttributes(location.getStreetAddress(), location.getSuburb(), location.getCity(), location.getPostcode(), location.getCountry(), model);
            }
            return "editProfile.html";
        }

        model.addAttribute(ERROR_ATTRIBUTE, USER_NOT_FOUND);
        return REDIRECT_LOGIN;
    }

    /**
     * Makes changes in the profile fields update the user repo.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the login page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name, location,
     * and email. Any altered values are updated in the user repo/ location repo.
     *
     * @param file          profile pic user wants to change to
     * @param firstName     first name of user
     * @param lastName      last name of user
     * @param email         email of user
     * @param model         The model containing user details for record updating.
     * @param city          users updated city
     * @param country       users updated country
     * @param postcode      users updated postcode
     * @param suburb        users updated suburb
     * @param streetAddress users updated street address
     * @param userId        users ID
     * @return "userProfile.html" if successful; otherwise, forwards to "/login".
     */
    @PostMapping("/profile/{id}/edit-profile")
    public String submitForm(@PathVariable("id") Long userId,
                             @RequestParam(value = "image", required = false) MultipartFile file,
                             @RequestParam(name = "firstName", required = false) String firstName,
                             @RequestParam(name = "lastName", required = false, defaultValue = "") String lastName,
                             @RequestParam(name = "email", required = false) String email,
                             @RequestParam(name = "streetAddress", required = false) String streetAddress,
                             @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                             @RequestParam(name = "city", required = false) String city,
                             @RequestParam(name = "postcode", required = false) String postcode,
                             @RequestParam(name = "country", required = false) String country,
                             Model model, HttpServletRequest request) {
        logger.info("POST /edit-profile");
        try {
            if (!this.sessionValidator.isUserLoggedIn(userId)) {
                model.addAttribute(ERROR_ATTRIBUTE, INVALID_ACCESS);
                return REDIRECT_LOGIN;
            }
            HashMap<String, String> errors = new HashMap<>();
            validateUserFields(firstName, lastName, email, errors);
            boolean shouldCheckLocation = locationValidator.shouldCheckLocation(streetAddress, suburb, city, postcode, country);
            if (shouldCheckLocation) {
                locationValidator.validFormatLocation(streetAddress, suburb, city, postcode, country, errors);
            }
            validateFileInput(userId, file, errors);
            if (errors.isEmpty()) {
                this.userService.updateUserById(firstName, lastName, email, userId);
                UserProfile user = userService.getUserById(userId).get();
                if (shouldCheckLocation) {
                    Location location = locationService.updateOrAddUserLocationById(streetAddress, suburb, city, postcode, country, user.getUid());
                    user.setLocation(location);
                } else if (user.getLocation() != null) {
                    locationService.deleteLocationByLocationId(user.getLocation().getId());
                    user.setLocation(null);
                }
                this.userService.updateUser(user);
                updateHttpSecurityContext(email, request);
                return "redirect:/redirect-user-profile";
            } else {
                if (locationValidator.hasLocationErrors(errors.keySet())) {
                    model.addAttribute("hasLocationError", true);
                }
                addUserFields(model, firstName, lastName, email);
                addLocationAttributes(streetAddress, suburb, city, postcode, country, model);
                addErrorFields(model, errors);
            }
        } catch (MaxUploadSizeExceededException e) {
            model.addAttribute(FILE_ERROR_ATTRIBUTE, "Max upload size exceeded: " + e.getMessage());
        }
        return "editProfile.html";
    }

    /**
     * Helper method extracted to call the validation methods for email, first and last names
     *
     * @param firstName string first name
     * @param lastName  string last name
     * @param email     string email
     * @param errors    error messages Map
     */
    private void validateUserFields(String firstName, String lastName, String email, HashMap<String, String> errors) {
        userValidator.validateEmail(email, errors, SecurityContextHolder.getContext().getAuthentication().getName());
        userValidator.validateFirstName(firstName, errors);
        userValidator.validateLastName(lastName, errors);
    }

    /**
     * Helper method extracted to validate files and uploading files
     *
     * @param userId user id to upload the profile picture for
     * @param file   profile picture
     * @param errors error message Map
     */
    private void validateFileInput(Long userId, MultipartFile file, HashMap<String, String> errors) {
        if (file != null && !file.isEmpty()) {
            try {
                errors.putAll(fileUploadValidation.validateProfileImageFile(file));
                if (errors.isEmpty()) {
                    handleFileUpload(userId, file);
                }
            } catch (FileUploadException e) {
                errors.put(FILE_ERROR_ATTRIBUTE, e.getMessage());
            }
        }
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the edit profile page of that obtained uid.
     * br><br>
     * If any errors occur, the user is redirected back to the login page instead
     *
     * @return redirect to log in on error, else redirect to change password page
     */
    @GetMapping("/redirect-update-password")
    public String redirectUpdatePassword() {
        String userEmail;

        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }

        if (userEmail.equals(ANONYMOUS_USER)) {
            return REDIRECT_LOGIN;
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);

        if (user.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        return "redirect:/profile/edit-profile/update-password/" + id;
    }

    /**
     * Displays the update password page for the specified user ID.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     *
     * @param userId The ID of the user whose password is being changed
     * @param model  The model containing user details for form pre-filling.
     * @return "updatePassword.html" if successful; otherwise, forwards to "/error".
     */
    @GetMapping("/profile/edit-profile/update-password/{id}")
    public String displayUpdatePassword(@PathVariable("id") Long userId, Model model) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName().equals(ANONYMOUS_USER)) {
            model.addAttribute(ERROR_ATTRIBUTE, NOT_LOGGED_IN);
            return "redirect:";
        }

        if (!sessionValidator.isUserLoggedIn(userId)) {
            model.addAttribute(ERROR_ATTRIBUTE, INVALID_ACCESS);
            return REDIRECT_LOGIN;
        }
        return "updatePassword.html";
    }

    /**
     * Makes changes in the profile fields update the user repo.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     * On success, the new password is passed to the userService for it to be updated in the user repo
     *
     * @param userId      The ID of the user whose password is being changed
     * @param newPassword new password
     * @param model       The model containing user details for record updating.
     * @return "userProfile.html" if successful; otherwise, forwards to "/error".
     */
    @PostMapping("/profile/edit-profile/update-password/{id}")
    public String submitPasswordForm(@RequestParam String newPassword,
                                     @RequestParam String retypeNewPassword,
                                     @RequestParam String oldPassword,
                                     @PathVariable("id") Long userId,
                                     Model model) {
        logger.info("POST /profile/edit-profile/update-password/{id}");

        UserProfile user = userService.getUserById(userId).orElse(null);
        if (user != null) {
            HashMap<String, String> errors = this.userValidator.validateNewPassword(user, newPassword, retypeNewPassword, oldPassword);
            if (errors.isEmpty()) {
                this.userService.updateUserPasswordAndSendEmail(newPassword, userId);
                return "redirect:/profile/redirect-edit-profile";
            } else {
                addErrorFields(model, errors);
                if (errors.containsValue(OLD_PASSWORD_INCORRECT)) {
                    oldPassword = "";
                }
                if (errors.containsValue(INVALID_PASSWORD_FORMAT)) {
                    newPassword = "";
                    retypeNewPassword = "";
                }
                if (errors.containsValue(NEW_PASSWORD_MISMATCH)) {
                    retypeNewPassword = "";
                }
            }
        }
        model.addAttribute("oldPassword", oldPassword);
        model.addAttribute("newPassword", newPassword);
        model.addAttribute("retypeNewPassword", retypeNewPassword);
        return "updatePassword.html";
    }

    /**
     * The post request endpoint for front end to call to set the user's active theme to another theme
     *
     * @param userThemeRequest {@link UserThemeRequest} which contains the uid and theme id
     * @return an OK response with the new theme name as content
     */
    @PostMapping("/theme")
    public ResponseEntity<String> setUserTheme(@RequestBody UserThemeRequest userThemeRequest) {
        logger.info("POST /theme");
        if (!sessionValidator.isUserLoggedIn(userThemeRequest.userId())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserProfile user = userService.getUserById(userThemeRequest.userId()).orElse(null);
        Theme newActiveTheme = themeService.getThemeById(userThemeRequest.themeId()).orElse(null);

        if (user != null && newActiveTheme != null && themeService.doesUserOwnTheme(user, newActiveTheme)) {
            user.setActiveTheme(newActiveTheme);
            userService.updateUser(user);
            return ResponseEntity.ok(newActiveTheme.getName() + " equipped");
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("invalid theme");
    }

    /**
     * Updates the security context holder to hold the new user's email
     *
     * @param email   the newly updated user email
     * @param request the current {@link HttpServletRequest}
     */
    private void updateHttpSecurityContext(String email, HttpServletRequest request) {
        Optional<UserProfile> user = this.userService.getUserByEmail(email);
        if (user.isPresent()) {
            Authentication key = new UsernamePasswordAuthenticationToken(email, null, user.get().getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(key);

            HttpSession session = request.getSession();
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());
        }
    }

    /**
     * Handles upload of profile pic to file system
     * Triggered when user uploads profile pic from user profile. Retrieves logged in user
     * Then attempts to upload to file system via fileUploadService and save the filepath
     * to the logged in user attribute profilePicPath
     *
     * @param userId id of user to upload profile pic to
     * @param file   of image to be uploaded
     */
    private void handleFileUpload(Long userId, MultipartFile file) throws FileUploadException {
        try {
            UserProfile currentUser = userService.getUserById(userId).get();
            String currentFilePath = currentUser.getProfilePicFilePath();

            if (currentFilePath != null) {
                Files.deleteIfExists(Paths.get(currentFilePath));
            }

            String newFilePath = fileUploadService.uploadProfileImage(file, userId);
            userService.uploadProfilePicToFileSystem(currentUser, newFilePath);
        } catch (IOException e) {
            throw new FileUploadException("Image Upload Failed");
        }
    }

    /**
     * Adds user profile attributes
     *
     * @param model        the model of the page
     * @param loggedInUser the logged-in UserProfile
     */
    private void addProfileFields(Model model, UserProfile loggedInUser,
                                  HttpServletRequest request,
                                  boolean myProfile, String referer, boolean fromJobDetail
    ) {
        model.addAttribute("currentUri", request.getRequestURI());
        model.addAttribute("firstName", loggedInUser.getFirstName());
        model.addAttribute("lastName", loggedInUser.getLastName());
        model.addAttribute("email", loggedInUser.getEmail());
        model.addAttribute("timeStamp", loggedInUser.getCreatedTimestamp());
        model.addAttribute("profileImage", userService.getUserProfilePicPath(loggedInUser));
        model.addAttribute("myProfile", myProfile);
        model.addAttribute("fromJobDetail", fromJobDetail);
        model.addAttribute("backLink", referer);
        model.addAttribute("level", loggedInUser.getLevel());
        model.addAttribute("pointsToNextLevel", userService.getPointsToNextLevel(loggedInUser, 100));
        model.addAttribute("ownedThemes", themeService.getUserThemeDTOs(loggedInUser));
        model.addAttribute("showThemesTab", loggedInUser.getThemes().size() > 1);
        model.addAttribute("userId", loggedInUser.getUid());
    }

    /**
     * Validates the referer header to determine if user navigated from a job details page they are permitted to view
     * If all checks pass constructs link back to the job details page
     *
     * @param request     HttpServetRequest used to access the referer header and context path
     * @param isMyProfile checks if the user is viewing their own profile
     * @return URL string to take user back to correct job details page on success otherwise null
     */
    private String getValidatedJobBackLink(HttpServletRequest request, boolean isMyProfile) {
        String referer = request.getHeader("Referer");
        if (referer == null || isMyProfile || !sessionValidator.isUserAuthenticated()) {
            return null;
        }
        try {
            String refererPath;
            if (referer.startsWith("http://") || referer.startsWith("https://")) {
                URL refererUrl = new URL(referer);
                refererPath = refererUrl.getPath();
            } else {
                refererPath = referer;
                int queryIdx = refererPath.indexOf('?');
                if (queryIdx >= 0) {
                    refererPath = refererPath.substring(0, queryIdx);
                }
            }
            String expectedPrefix = "/local/renovation/";
            if (refererPath.startsWith(expectedPrefix) && refererPath.contains("/job/")) {
                String[] pathParts = refererPath.split("/");
                Long jobId = null;
                for (int i = 0; i < pathParts.length - 1; i++) {
                    if ("job".equals(pathParts[i])) {
                        String idPart = pathParts[i + 1];
                        int hashIdx = idPart.indexOf('#');
                        if (hashIdx >= 0) {
                            idPart = idPart.substring(0, hashIdx);
                        }
                        jobId = Long.parseLong(idPart);
                        break;
                    }
                }
                if (jobId != null) {
                    boolean canViewJob = jobService.getOneJob(jobId).isPresent() &&
                            jobPostingService.isJobPosted(jobId);

                    if (canViewJob) {
                        return referer.contains("#viewApplicants") ? referer : referer + "#viewApplicants";
                    }
                }
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }
}