package nz.ac.canterbury.seng302.homehelper.configuration;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.PointsTransactionService;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.*;

/**
 * Loads default test data when the application starts.
 * The component is only enabled when the 'load.test.data' property is set to true.
 * Intended for local dev environments
 */
@Component
@ConditionalOnProperty(name = "load.test.data", havingValue = "true", matchIfMissing = false)
public class TestDataLoader {

    private final UserService userService;
    private final ThemeService themeService;
    private final PointsTransactionService pointsTransactionService;
    Logger logger = LoggerFactory.getLogger(TestDataLoader.class);
    /**
     * Flag to determine whether to load test data with default=false
     */
    @Value("${load.test.data:false}")
    private boolean loadTestData;


    public TestDataLoader(UserService userService, ThemeService themeService, PointsTransactionService pointsTransactionService) {
        this.userService = userService;
        this.themeService = themeService;
        this.pointsTransactionService = pointsTransactionService;
    }

    /**
     * Executes test data loading logic after the application context is initialized.
     */
    @PostConstruct
    public void init() {
        if (!loadTestData) {
            return;
        }
        createThemes();
        createTestUsers();
    }

    /**
     * Method registers the following default users, for testing purposes
     */
    private void createTestUsers() {
        List<UserProfile> usersToAdd = new ArrayList<>();
        usersToAdd.add(new UserProfile("Mr Test", "Smith", "testemail@gmail.com", "1234Test!", BigDecimal.valueOf(50L)));
        usersToAdd.add(new UserProfile("HomeHelper", "", "homehelper942@gmail.com", "HomeHelper123!", BigDecimal.valueOf(50L)));
        UserProfile john = new UserProfile("John", "", "john@example.com", "P4$$word", BigDecimal.valueOf(1000000L));
        john.setTicketBalance(1000000L);
        usersToAdd.add(john);
        usersToAdd.add(new UserProfile("Jane", "", "jane@example.com", "P4$$word", BigDecimal.valueOf(50L)));
        usersToAdd.add(new UserProfile("Mr Renovation", "Record", "testrecords@gmail.com", "1234Test!", BigDecimal.valueOf(50L)));
        for (UserProfile user : usersToAdd) {
            user.grantAuthority("ROLE_USER");
            if (userService.getUserByEmail(user.getEmail()).isEmpty()) {
                logger.info("Adding initial user: {}", user.getEmail());
                pointsTransactionService.updateUserLevel(user, user.getPoints());  // this gives the users the correct level per their given points
                userService.addUser(user);
            } else {
                logger.info("Initial user {} already exists", user.getEmail());
            }
        }
    }

    /**
     * Initializes and adds a list of predefined default themes to the system.
     * Each theme is checked for existence in the database. If it does not already exist,
     * it is added and logged. If the theme already exists, a message is logged indicating so.
     */
    private void createThemes() {
        List<Theme> themesToAdd = new ArrayList<>();
        themesToAdd.add(new Theme("Default", 0, "/images/Default.png", DEFAULT_THEME_FILE,null));
        themesToAdd.add(new Theme("Carrot", 100, "/images/Carrot.png", CARROT_THEME_FILE,"/images/carrot_preview.png"));
        themesToAdd.add(new Theme("Deep Ocean", 50, "/images/Deep Ocean.png", DEEP_OCEAN_THEME_FILE,"/images/deep_ocean_preview.png"));
        themesToAdd.add(new Theme("Strawberry", 50, "/images/Strawberry.png", STRAWBERRY_THEME_FILE,"/images/strawberry_preview.png"));
        themesToAdd.add(new Theme("Forest", 100, "/images/Forest.png", FOREST_THEME_FILE,"/images/forest_preview.png"));
        themesToAdd.add(new Theme("Honey", 20, "/images/Honey.png", HONEY_THEME_FILE,"/images/honey_preview.png"));
        themesToAdd.add(new Theme("Ice", 100, "/images/Ice.png", ICE_THEME_FILE,"/images/ice_preview.png"));
        themesToAdd.add(new Theme("Royal", 50, "/images/Royal.png", ROYAL_THEME_FILE,"/images/royal_preview.png"));
        themesToAdd.add(new Theme("Slay", 100, "/images/Slay.png", SLAY_THEME_FILE,"/images/slay_preview.png"));
        themesToAdd.add(new Theme("Snow", 50, "/images/Snow.png", SNOW_THEME_FILE, "/images/snow_preview.png"));

        for (Theme theme : themesToAdd) {
            if (themeService.getThemeByName(theme.getName()).isEmpty()) {
                themeService.saveTheme(theme);
                logger.info("Added default theme: {}", theme.getName());
            } else {
                logger.info("Theme {} already exists", theme.getName());
            }
        }
    }
}

