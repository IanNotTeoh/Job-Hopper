package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController.REDIRECT_LOGIN;
import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.ERROR_DIRECTION_MESSAGE;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.RECORD_NOT_FOUND;

@Controller
public class RenovationRecordController {
    public static final String ERROR_PAGE_ERROR_MESSAGE = "errorMessage";
    public static final String NOT_FOUND = "notFound";
    public static final String ERROR_TITLE = "errorTitle";
    public static final String NOT_FOUND_404 = "Not Found 404";
    public static final String LOGGED_IN_ERROR = "loggedInError";
    private static final String REDIRECT_REDIRECT_ALL_RENOVATIONS = "redirect:/redirect-all-renovations";
    private static final String VIEW_RENOVATION = "viewRenovation";
    private final RenovationService renovationService;
    private final RenovationValidator renovationValidator;
    private final SessionValidator sessionValidator;
    private final UserService userService;
    private final TaskService taskService;
    private final LocationValidator locationValidator;
    private final LocationService locationService;
    Logger logger = LoggerFactory.getLogger(RenovationRecordController.class);

    @Autowired
    public RenovationRecordController(RenovationService renovationService,
                                      RenovationValidator renovationValidator,
                                      SessionValidator sessionValidator,
                                      UserService userService, TaskService taskService, LocationValidator locationValidator, LocationService locationService) {
        this.renovationService = renovationService;
        this.renovationValidator = renovationValidator;
        this.sessionValidator = sessionValidator;
        this.userService = userService;
        this.taskService = taskService;
        this.locationValidator = locationValidator;
        this.locationService = locationService;
    }

    /**
     * Adds the model attributes needed for task pagination
     *
     * @param model    the model of the page
     * @param allTasks Page of tasks to display
     */
    private static void addRenovationTaskAttributes(Model model, Page<Task> allTasks) {
        model.addAttribute("renovationTasks", allTasks);
        model.addAttribute("pageNo", allTasks.getNumber());
        model.addAttribute("pageSize", allTasks.getSize());
        model.addAttribute("totalNumPages", allTasks.getTotalPages());
        model.addAttribute("maxPage", allTasks.getTotalPages() - 1);
    }

    /**
     * Adds the model attributes needed for "back to search result" logic
     *
     * @param browsePageNo   page number of the search result to return to
     * @param browsePageSize page size of the search result size
     * @param model          model
     * @param fromSearchPage boolean to determine if the record is from the search result page
     * @param searchString   the search string to re-enter to the search result page
     */
    private static void addFromSearchPageAttributes(Integer browsePageNo, Integer browsePageSize, Model model, boolean fromSearchPage, String searchString) {
        model.addAttribute("fromSearch", fromSearchPage);
        model.addAttribute("browsePageNo", browsePageNo);
        model.addAttribute("browsePageSize", browsePageSize);
        model.addAttribute("searchString", searchString);
    }

    /**
     * redirects user to either login page or all renovations
     *
     * @return the html page to redirect user
     */
    @GetMapping("/redirect-all-renovations")
    public String redirectToAllRenovations() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:renovation/all/" + id;
    }

    /**
     * Populate html all records page with the renovation records in a grid
     *
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/renovation/all/{id}")
    public String viewAllRecords(@PathVariable("id") Long userId,
                                 @RequestParam(defaultValue = "0") int pageNo,
                                 @RequestParam(defaultValue = "6") int pageSize,
                                 Model model) {
        Page<RenovationRecord> renovations = renovationService.getAllRenovationRecordsPaged(userId, pageNo, pageSize);
        List<RenovationRecord> allRenovationRecords = renovationService.getAllRenovationRecords(userId.intValue());
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (sessionValidator.isUserLoggedIn(userId) && user.isPresent()) {
            model.addAttribute("hasRenovations", !allRenovationRecords.isEmpty());
            model.addAttribute("renovationRecords", renovations);
            model.addAttribute("pageNo", renovations.getNumber());
            model.addAttribute("pageSize", renovations.getSize());
            model.addAttribute("totalNumPages", renovations.getTotalPages());
            model.addAttribute("maxPage", renovations.getTotalPages() - 1);
            return "allRenovations";
        }
        return "redirect:/login";
    }

    /**
     * Displays and populates data for the edit renovation page
     *
     * @param recordId the id of the renovation record
     * @param userId   the id of the logged-in user
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/{id}/edit/{recordId}")
    public String displayEditRecord(@PathVariable int recordId,
                                    @PathVariable("id") Long userId,
                                    Model model) {
        String redirect = checkAuthenticatedUser(userId, (long) recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> optionalRecord = renovationService.getOneRenovationRecord(recordId);
        int userIdAsInt = userId.intValue();
        if (optionalRecord.isPresent()) {
            RenovationRecord displayRecord = optionalRecord.get();
            Location recordLocation = displayRecord.getLocation();
            if (recordLocation != null) {
                addLocationAttributes(recordLocation.getStreetAddress(), recordLocation.getSuburb(), recordLocation.getCity(), recordLocation.getPostcode(), recordLocation.getCountry(), model);
            }
            addRecordModelAttributes(model, displayRecord, userIdAsInt);
            return "editRenovation.html";
        }
        model.addAttribute("loggedIn", false);
        return REDIRECT_REDIRECT_ALL_RENOVATIONS;
    }

    /**
     * Gets the renovation details from url parameters, runs validates and updates the record
     *
     * @param name          of renovation record
     * @param description   of renovation record
     * @param userId        of user editing its renovation
     * @param recordId      of record edited
     * @param rooms         list containing rooms and strings, string of new
     *                      room added and room object of  rooms that the
     *                      record had
     * @param streetAddress street address from the location data, may be empty
     * @param suburb        suburb from the location data, may be empty, but as this is optional
     *                      the form can still be valid without it
     * @param city          city from the location data, may be empty
     * @param postcode      postcode from the location data, may be empty
     * @param country       country from the location data, may be empty
     * @param model         (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/renovation/{id}/edit/{recordId}")
    public String updateRecord(@PathVariable("id") Long userId,
                               @PathVariable("recordId") Long recordId,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(name = "rooms",
                                       required = false) List<Object> rooms,
                               @RequestParam(name = "streetAddress", required = false) String streetAddress,
                               @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                               @RequestParam(name = "city", required = false) String city,
                               @RequestParam(name = "postcode", required = false) String postcode,
                               @RequestParam(name = "country", required = false) String country,
                               Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            return REDIRECT_REDIRECT_ALL_RENOVATIONS;
        }
        int userIdAsInt = userId.intValue();
        int recordIdAsInt = recordId.intValue();
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        // Create and save updating renovation record
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordIdAsInt);
        if (recordToUpdate.isPresent()) {
            RenovationRecord displayRecord = recordToUpdate.get();
            Map<String, String> errors = renovationValidator.validateRecord(name, description, userIdAsInt, rooms, !displayRecord.getName().equals(name));

            boolean shouldCheckLocation = locationValidator.shouldCheckLocation(streetAddress, suburb, city, postcode, country);
            if (shouldCheckLocation) {
                locationValidator.validFormatLocation(streetAddress, suburb, city, postcode, country, errors);
            }
            if (errors.isEmpty()) {
                displayRecord.setName(name);
                displayRecord.setDescription(description);
//                List<Room> roomList = renovationService.createRooms(rooms,
//                        displayRecord);
                renovationService.updateRoomsSafely(displayRecord, rooms);
//                displayRecord.setRoomsList(roomList);
                renovationService.updateRenovationRecord(displayRecord);

                addRecordModelAttributes(model, displayRecord, userIdAsInt);
                if (shouldCheckLocation) {
                    Location location = locationService.updateOrAddRecordLocationById(streetAddress, suburb, city, postcode, country, displayRecord.getRenovationId());
                    displayRecord.setLocation(location);
                    renovationService.updateRenovationRecord(displayRecord);
                } else if (displayRecord.getLocation() != null) {
                    locationService.deleteLocationByLocationId(displayRecord.getLocation().getId());
                    displayRecord.setLocation(null);
                    renovationService.updateRenovationRecord(displayRecord);
                }
                return "redirect:/renovation/" + userId + "/view/" + displayRecord.getRenovationId();
            } else {
                if (locationValidator.hasLocationErrors(errors.keySet())) {
                    model.addAttribute("hasLocationError", true);
                }
                addLocationAttributes(streetAddress, suburb, city, postcode, country, model);
                addErrorFields(model, errors);
                rePopulateRenovationFormFields(model, userIdAsInt, name, description, rooms);
            }
        }
        return "editRenovation.html";
    }

    /**
     * Gets the information of the user's record to display
     *
     * @param userId         the user id
     * @param recordId       the record id
     * @param model          (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param browsePageNo   the page number of the search result, only present if the view record is called from the
     *                       search result page. Allows the record to know which page to return to when clicking "back to search results"
     * @param browsePageSize the page size of the search result page
     * @param pageNo         the page number for the task pagination
     * @param pageSize       the page size for the tasks
     * @param searchString   the search string for the search result, same logic as browsePageNo
     * @return the viewRenovation.html page if the owner of the record is currently logged in, otherwise returns a loggedInError
     */
    @GetMapping("/renovation/{id}/view/{recordId}")
    public String viewRecord(@PathVariable("id") int userId,
                             @PathVariable("recordId") int recordId,
                             @RequestParam(defaultValue = "0") int pageNo,
                             @RequestParam(defaultValue = "6") int pageSize,
                             @RequestParam(required = false) Integer browsePageNo,
                             @RequestParam(required = false) Integer browsePageSize,
                             @RequestParam(required = false, defaultValue = "") String searchString,
                             Model model) {
        if (pageNo < 0) {
            return NOT_FOUND;
        }
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            Optional<RenovationRecord> recordToDisplay = this.renovationService.getOneRenovationRecord(recordId);
            RenovationRecord renovationRecord = recordToDisplay.orElse(null);
            if (renovationRecord == null) {
                model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, RECORD_NOT_FOUND);
                model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
                return NOT_FOUND;
            }
            boolean fromSearchPage = browsePageNo != null && browsePageSize != null;
            boolean userOwnsThisRecord = sessionValidator.doesUserOwnThisRecord((long) userId, (long) recordId);
            boolean isPublicRecord = renovationRecord.getPublicity();
            if (!userOwnsThisRecord && !isPublicRecord) {
                model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, RECORD_NOT_FOUND);
                model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
                return LOGGED_IN_ERROR;
            } else if (userOwnsThisRecord) {
                addRecordModelAttributes(model, renovationRecord, userId);
                Page<Task> allTasks = taskService.getAllTasksPaged(renovationRecord.getRenovationId(), pageNo, pageSize);
                if (pageNo > allTasks.getTotalPages()) {
                    return NOT_FOUND;
                }
                model.addAttribute("publicity", renovationRecord.getPublicity());
                logger.info(String.valueOf(isPublicRecord));
                addRenovationTaskAttributes(model, allTasks);
                model.addAttribute("userOwnsRecord", true);
                addFromSearchPageAttributes(browsePageNo, browsePageSize, model, fromSearchPage, searchString);
                return VIEW_RENOVATION;
            }
            // userOwnsThisRecord is always false here, but isPublicRecord is always true
            addRecordModelAttributes(model, renovationRecord, userId);
            Page<Task> allTasks = taskService.getAllTasksPaged(renovationRecord.getRenovationId(), pageNo, pageSize);
            if (pageNo > allTasks.getTotalPages()) {
                return NOT_FOUND;
            }
            model.addAttribute("userOwnsRecord", false);
            addRenovationTaskAttributes(model, allTasks);
            addFromSearchPageAttributes(browsePageNo, browsePageSize, model, fromSearchPage, searchString);
            return VIEW_RENOVATION;

        }
        model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
        model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, ERROR_DIRECTION_MESSAGE);
        return LOGGED_IN_ERROR;
    }

    /**
     * Deletes the specified record from the user's collection.
     * When this deletion is successful, the navbar attributes are filled out AFTER the deletion,
     * so that the model does not display it.
     * This uses a PostMapping instead of a DeleteMapping
     *
     * @param userId   the user id
     * @param recordId the record id
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the allRenovations.html page if the owner of the record is currently logged in, otherwise returns a loggedInError
     */
    @PostMapping("/renovation/{id}/delete/{recordId}")
    public String deleteRecord(@PathVariable("id") int userId,
                               @PathVariable("recordId") int recordId,
                               Model model) {
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            if (!sessionValidator.doesUserOwnThisRecord((long) userId, (long) recordId)) {
                model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, RECORD_NOT_FOUND);
                model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
                return LOGGED_IN_ERROR;
            }
            Optional<RenovationRecord> recordToDelete = this.renovationService.getOneRenovationRecord(recordId);
            if (recordToDelete.isPresent()) {
                this.renovationService.deleteRenovationRecord(recordId);
                return REDIRECT_REDIRECT_ALL_RENOVATIONS;
            }
        }
        model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
        model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, ERROR_DIRECTION_MESSAGE);
        return LOGGED_IN_ERROR;
    }

    /**
     * When user wants to create a new-record
     * If user signed in, method loads the form page
     * If not signed in, method redirects to login page
     *
     * @return Either redirect to home, or return new record page
     */
    @GetMapping("/renovation/new")
    public String newRecord() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:new/" + id;
    }

    /**
     * Displays and populates data for the new renovation page
     *
     * @param userId the id of the logged-in user
     * @param model  (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/new/{id}")
    public String displayNewRecord(@PathVariable("id") Long userId, Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        return "newRenovation.html";
    }

    /**
     * Gets the renovation details from url parameters, runs validates and creates new record
     *
     * @param name        of renovation record
     * @param description of renovation record
     * @param model       (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param rooms       list of object that contain teh room name that
     *                    user want to add to create for the record
     * @return the next html page to load
     */
    @PostMapping("/renovation/new/{id}")
    public String submitRecord(@PathVariable("id") Long userId,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(name = "rooms",
                                       required = false) List<Object> rooms,
                               @RequestParam(name = "streetAddress", required = false) String streetAddress,
                               @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                               @RequestParam(name = "city", required = false) String city,
                               @RequestParam(name = "postcode", required = false) String postcode,
                               @RequestParam(name = "country", required = false) String country,
                               Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        int userIdAsInt = userId.intValue();
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        createTestRenovations(user); // todo:remove this line
        name = name.trim();
        description = description.trim();
        Map<String, String> errors = renovationValidator.validateRecord(name, description, userIdAsInt, rooms, true);

        boolean shouldCheckLocation = locationValidator.shouldCheckLocation(streetAddress, suburb, city, postcode, country);
        if (shouldCheckLocation) {
            locationValidator.validFormatLocation(streetAddress, suburb, city, postcode, country, errors);
        }

        if (errors.isEmpty()) {
            RenovationRecord renovationRecord = new RenovationRecord(name, description, user.get());
            List<Room> roomList = renovationService.createRooms(rooms, renovationRecord);
            renovationRecord.setRoomsList(roomList);
            renovationService.newRenovationRecord(renovationRecord);
            renovationService.newRooms(roomList);
            addRecordModelAttributes(model, renovationRecord, userIdAsInt);
            if (shouldCheckLocation) {
                Location location = locationService.updateOrAddRecordLocationById(streetAddress, suburb, city, postcode, country, renovationRecord.getRenovationId());
                renovationRecord.setLocation(location);
                renovationService.updateRenovationRecord(renovationRecord);
            }
            return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
        } else {
            if (locationValidator.hasLocationErrors(errors.keySet())) {
                model.addAttribute("hasLocationError", true);
            }
            addLocationAttributes(streetAddress, suburb, city, postcode, country, model);
            addErrorFields(model, errors);
            rePopulateRenovationFormFields(model, userIdAsInt, name, description, rooms);
        }
        return "newRenovation";
    }

    /**
     * Adds renovation attributes to the given html model
     *
     * @param model            (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId           the id if the signed-in user
     */
    private void addRecordModelAttributes(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute("rooms", renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
        model.addAttribute("publicity", renovationRecord.getPublicity());
        model.addAttribute("tags", renovationRecord.getTags());
    }

    /**
     * Displays and populates data for the search results page, contains only the user's own records.
     *
     * @param userId       the id if the signed-in user
     * @param model        (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param pageNo       current page in the search page the user is on, default is 0 for indexing purposes.
     *                     Displayed as 1
     * @param pageSize     amount of renovation records to be stored on each page
     * @param searchString the string that the user inputted to reach the search page
     * @return the next html page to load
     */
    @GetMapping("/renovation/search/{id}")
    public String displayRenovationSearch(@PathVariable("id") int userId,
                                          Model model,
                                          @RequestParam(defaultValue = "0") int pageNo,
                                          @RequestParam(defaultValue = "6") int pageSize,
                                          @RequestParam(defaultValue = "") String searchString) {
        if (!sessionValidator.isUserLoggedIn((long) userId)) {
            logger.info("GET /login");
            return "redirect:/login";
        }
        try {
            Page<RenovationRecord> renovations = renovationService.getSimilarRecordNames(searchString, pageNo, pageSize, userId);
            if (pageNo > renovations.getTotalPages()) {
                return NOT_FOUND;
            }
            model.addAttribute("renovationRecords", renovations);
            model.addAttribute("userId", userId);
            model.addAttribute("hasRenovations", !renovations.isEmpty());
            model.addAttribute("pageNo", renovations.getNumber());
            model.addAttribute("pageSize", renovations.getSize());
            model.addAttribute("totalNumPages", renovations.getTotalPages());
            model.addAttribute("maxPage", renovations.getTotalPages() - 1);
            model.addAttribute("searchString", searchString);
            return "searchResults";
        } catch (Exception e) {
            logger.error(e.getMessage());
            return NOT_FOUND;
        }
    }

    /**
     * Toggles the publicity status (public/private) of a renovation record.
     * <p>
     * This endpoint is accessed via an AJAX call and returns a JSON response
     * indicating success or failure. It performs authentication, attempts to update
     * the record in the database, and handles errors appropriately.
     *
     * @param userId   the ID of the currently logged-in user
     * @param recordId the ID of the renovation record to update
     * @param model    the Spring model (unused but required for Thymeleaf compatibility)
     * @return a ResponseEntity containing a success message or error details
     */
    @PostMapping("/renovation/{userId}/view/{recordId}/publicity")
    @ResponseBody
    public ResponseEntity<?> changePublicity(@PathVariable("userId") int userId,
                                             @PathVariable("recordId") int recordId,
                                             Model model) {
        String redirect = checkAuthenticatedUser((long) userId, (long) recordId);
        if (redirect != null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Unauthorized");
        }

        Optional<RenovationRecord> optionalRecord = renovationService.getOneRenovationRecord(recordId);
        if (optionalRecord.isPresent()) {
            RenovationRecord modifiedRecord = optionalRecord.get();
            modifiedRecord.setPublicity(!modifiedRecord.getPublicity());
            try {
                renovationService.updateRenovationRecord(modifiedRecord);
                logger.info("POST /changePublicity");
                return ResponseEntity.ok(Map.of("success", true));
            } catch (Exception e) {
                logger.error(e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to update record");
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Record not found");
    }

    /**
     * Redirect the user if they are not logged in or are not allowed to view this renovation
     *
     * @param userId   user id of the logged-in user
     * @param recordId renovation record id of the renovation in question
     * @return string of the redirect path, null if the user is authenticated
     */
    private String checkAuthenticatedUser(Long userId, Long recordId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            logger.info("GET /login");
            return REDIRECT_LOGIN;
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            logger.info("GET /redirect-all-renovations");
            return REDIRECT_REDIRECT_ALL_RENOVATIONS;
        }
        return null;
    }

    /**
     * Handles AJAX autocomplete requests for tag names associated with a renovation task.
     * This endpoint is triggered via jQuery UI autocomplete and returns a list of tag names
     * that partially match the query string provided by the user.
     *
     * @param userId   the ID of the authenticated user
     * @param recordId the ID of the renovation record being edited
     * @param query    the partial input from the user used to filter tag names
     * @return a list of matching tag names, or an empty list if the user is not authorized
     */
    @GetMapping("/renovation/{id}/task/edit/{recordId}/tags")
    @ResponseBody
    public List<String> getAutocompleteTags(@PathVariable("id") Long userId,
                                            @PathVariable("recordId") Long recordId,
                                            @RequestParam("q") String query) {
        logger.info("GET /renovation/{id}/task/edit/{recordId}/tags");
        String redirect = checkAuthenticatedUser(userId, recordId);
        if (redirect != null) return Collections.emptyList(); // Don't return a String!

        return renovationService.getTagFromQuery(query); // should return List<String>
    }

    /**
     * Adds a tag to a renovation record on add tag button click
     *
     * @param userId   uniquely identifies the user
     * @param recordId uniquely identifies a record
     * @param name     the name of the tag
     * @return a message regarding if the action was completed
     */
    @PostMapping("/renovation/{id}/tag/{recordId}")
    @ResponseBody
    public ResponseEntity<?> addTag(@PathVariable("id") Long userId,
                                    @PathVariable("recordId") Long recordId,
                                    @RequestParam String name,
                                    Model model) {

        String redirect = checkAuthenticatedUser(userId, recordId);
        if (redirect != null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized access."));

        Optional<RenovationRecord> renovationRecordOpt = renovationService.getOneRenovationRecord(Math.toIntExact(recordId));
        if (renovationRecordOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Record not found."));
        }

        RenovationRecord renovationRecord = renovationRecordOpt.get();
        Tag tag = renovationService.getTagByName(name.toLowerCase());

        if (tag != null) {
            if (!tag.isAlreadyAssignedTo(renovationRecord)) {
                Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);

                if (errors.isEmpty()) {
                    tag.addRenovationRecord(renovationRecord);
                    renovationService.saveTag(tag);
                    return ResponseEntity.ok(Map.of(
                            "message", "Tag added successfully.",
                            "tag", Map.of("id", tag.getTagId(), "name", tag.getName())
                    ));
                } else {
                    return ResponseEntity.badRequest().body(errors);
                }
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Tag already assigned to record."));
            }
        } else {
            tag = renovationService.createTag(name);
            Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);

            if (errors.isEmpty()) {
                tag.addRenovationRecord(renovationRecord);
                renovationService.saveTag(tag);
                return ResponseEntity.ok(Map.of(
                        "message", "Tag added successfully.",
                        "tag", Map.of("id", tag.getTagId(), "name", tag.getName())
                ));

            } else {
                return ResponseEntity.badRequest().body(errors);
            }
        }
    }

    /**
     * Handles the deletion of a tag association from a renovation record.
     *
     * @param recordId The ID of the renovation record.
     * @param tagId    The ID of the tag to be disassociated.
     * @param model    Spring's Model object (not used in this method but injected by framework).
     * @return A ResponseEntity containing a success message if the operation was successful,
     * a 404 NOT FOUND if no association was deleted,
     * or a 500 INTERNAL SERVER ERROR for unexpected issues.
     */
    @PostMapping("/renovation/tag/delete/{recordId}")
    @ResponseBody
    public ResponseEntity<?> deleteTagRenovationAssociation(@PathVariable("recordId") Long recordId,
                                                            @RequestParam Long tagId,
                                                            Model model) {
        try {
            renovationService.deleteTagRecordAssociation(recordId, tagId);
            return ResponseEntity.ok(Map.of("message", "Tag association deleted successfully."));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete tag association. Please try again later."));
        }
    }


    // todo: remove this method below
    private void createTestRenovations(Optional<UserProfile> user) {
        for (int i = 1; i <= 35; i++) {
            String name = "Renovation " + i;
            String description = "Auto-generated record for Renovation " + i;
            RenovationRecord renovationRecord = new RenovationRecord(name, description, user.get());
            renovationService.newRenovationRecord(renovationRecord);
        }
    }
}