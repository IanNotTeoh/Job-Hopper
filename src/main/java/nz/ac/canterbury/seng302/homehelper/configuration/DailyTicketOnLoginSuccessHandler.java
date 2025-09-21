package nz.ac.canterbury.seng302.homehelper.configuration;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;


/**
 * Spring Security authentication success handler that gives users their daily tickets upon
 * successful login, after determining if they have not already claimed them for the current day.
 *
 * After processing the ticket awarding, it delegates to the default
 * Success Handler behavior for redirecting the user - to the main page.
 */
@Component
public class DailyTicketOnLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final DailyTicketService dailyTicketService;
    private final SessionValidator sessionValidator;
    private final UserService userService;

    public DailyTicketOnLoginSuccessHandler(DailyTicketService dailyTicketService, SessionValidator sessionValidator, UserService userService) {
        this.dailyTicketService = dailyTicketService;
        setDefaultTargetUrl("/main");
        setAlwaysUseDefaultTargetUrl(false);
        this.sessionValidator = sessionValidator;
        this.userService = userService;
    }

    /**
     * Called by spring security when a user has been successfully authenticated,
     * gives daily tickets to the authenticated user if not already claimed, adds justAwarded param to url
     * to indicate that daily tickets were claimed during this login, redirects and exits.
     * Calls super to return to original success handler from spring security if tickets are not awarded.
     *
     * @param request         the httpServletRequest during authentication
     * @param response        the httpServletResponse after authentication
     * @param authentication  the authentication object representing the current user
     * @throws IOException      if an input or output exception occurs
     * @throws ServletException if a servlet exception occurs
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {
        String userEmail = sessionValidator.getLoggedInUserEmail();
        UserProfile user = userService.getUserByEmail(userEmail).get();
        boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(user);

        if (awarded) {
            clearAuthenticationAttributes(request); // clear leftover auth attributes, redirect once, exit
            String url = "/main?justAwarded=1";
            if (!response.isCommitted()) {
                getRedirectStrategy().sendRedirect(request, response, url);
            }
            return; // return before super redirect to prevent duplicate redirects
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
