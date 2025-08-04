package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Optional;
import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addBrowseJobsAttributes;

/**
 * Controller for the main page of the application - currently underdeveloped, but this will change in time.
 * For the moment, this page has been extended in a similar fashion to other, more complex, controllers
 * for the sake of making it able to pass model attributes to the navigation bar.
 * This behaviour may be altered in time.
 * Original controller by Caitlin Tam, extended by Dylan Spackman.
 */
@Controller
public class MainController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String UNABLE_TO_OBTAIN_USER_EMAIL = "Unable to obtain user email";
    public static final String ANONYMOUS_USER = "anonymousUser";
    private final JobService jobService;
    private final UserService userService;
    private final JobPostingService jobPostingService;
    Logger logger = LoggerFactory.getLogger(MainController.class);

    @Autowired
    public MainController(JobService jobService, UserService userService, JobPostingService jobPostingService) {
        this.userService = userService;
        this.jobService = jobService;
        this.jobPostingService = jobPostingService;
    }

    /**
     * Checks the current user using the {@link SecurityContextHolder} to see if they exist, and if so,
     * retrieves their name and id with which to populate the navbar. Then, redirects back to the app's main page.
     * <br><br>
     * If any errors occur, no attributes are passed, and the page is routed to accordingly.
     *
     * @return Pathing back to fragment occurrence
     */
    @GetMapping("/main")
    public String getMainPage(Model model,
                              @RequestParam(defaultValue = "0") int pageNo,
                              @RequestParam(defaultValue = "6") int pageSize,
                              @RequestParam(defaultValue = "") String searchString) {
        logger.info("GET /main");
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
        Optional<UserProfile> userProfileOptional = userService.getUserByEmail(userEmail);
        if (userProfileOptional.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(pageNo, pageSize,searchString);
        Page<Job> allJobs = jobPostingService.getAllPostedJobs(jobPostings);
        addBrowseJobsAttributes(model, jobPostings, jobService.getAllJobPicPaths(allJobs));

        return "main.html";
    }
//
//    @GetMapping("/renovation/search/{id}")
//    public String displayRenovationSearch(@PathVariable("id") int userId,
//                                          Model model,
//                                          @RequestParam(defaultValue = "0") int pageNo,
//                                          @RequestParam(defaultValue = "6") int pageSize,
//                                          @RequestParam(defaultValue = "") String searchString) {
//        if (!sessionValidator.isUserLoggedIn((long) userId)) {
//            logger.info("GET /login");
//            return "redirect:/login";
//        }
//        try {
//            Page<RenovationRecord> renovations = renovationService.getSimilarRecordNames(searchString, pageNo, pageSize, userId);
//            if (pageNo > renovations.getTotalPages()) {
//                return NOT_FOUND;
//            }
//            model.addAttribute("renovationRecords", renovations);
//            model.addAttribute("userId", userId);
//            model.addAttribute("hasRenovations", !renovations.isEmpty());
//            model.addAttribute("pageNo", renovations.getNumber());
//            model.addAttribute("pageSize", renovations.getSize());
//            model.addAttribute("totalNumPages", renovations.getTotalPages());
//            model.addAttribute("maxPage", renovations.getTotalPages() - 1);
//            model.addAttribute("searchString", searchString);
//            return "searchResults";
//        } catch (Exception e) {
//            logger.error(e.getMessage());
//            return NOT_FOUND;
//        }
//    }
}