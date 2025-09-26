package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.dto.UserThemeDTO;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ThemeServiceIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    // its 2L since addUser by default creates the DEFAULT THEME IF NOT PRESENT (only a case in tests due to lack of
    // test data loader)
    private final Long carrotThemeId = 2L;
    private UserProfile currentUserProfile;
    @Autowired
    private UserService userService;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private ThemeService themeService;

    void initialiseThemes() {
        List<Theme> themesToAdd = new ArrayList<>();
        themesToAdd.add(new Theme("Carrot", 100, "/images/Carrot.png", CARROT_THEME_FILE,null));
        themesToAdd.add(new Theme("Deep Ocean", 50, "/images/Deep Ocean.png", DEEP_OCEAN_THEME_FILE,null));
        themesToAdd.add(new Theme("Strawberry", 50, "/images/Strawberry.png", STRAWBERRY_THEME_FILE,null));

        for (Theme theme : themesToAdd) {
            if (themeService.getThemeByName(theme.getName()).isEmpty()) {
                themeService.saveTheme(theme);
            }
        }
    }

    @BeforeEach
    void setup() {
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userService.getUserByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }
        String uniqueEmail = "equipThemes+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(100)));
        initialiseThemes();
    }

    private UserProfile buyTheme(Theme theme, UserProfile userProfile) {
        userProfile.getThemes().add(theme);
        return userService.updateUser(userProfile);
    }

    @Test
    void TestDoesUserOwnTheme_UserIsNull_FalseReturned() {
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        Assertions.assertFalse(themeService.doesUserOwnTheme(null, firstTheme));
    }

    @Test
    void TestDoesUserOwnTheme_ThemeIsNull_FalseReturned() {
        Assertions.assertFalse(themeService.doesUserOwnTheme(currentUserProfile, null));
    }

    @Test
    void TestDoesUserOwnTheme_UserDoesNot_FalseReturned() {
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        Assertions.assertFalse(themeService.doesUserOwnTheme(currentUserProfile, firstTheme));
    }

    @Test
    void TestDoesUserOwnTheme_UserDoes_TrueReturned() {
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        UserProfile userProfile = buyTheme(firstTheme, currentUserProfile);
        Assertions.assertTrue(themeService.doesUserOwnTheme(userProfile, firstTheme));
    }

    @Test
    void TestUserThemeDTO_UserIsNull_NullReturned() {
        Assertions.assertNull(themeService.getUserThemeDTOs(null));
    }

    @Test
    void TestUserThemeDTO_UserNotNull_UserThemesReturnedAsDTO() {
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        UserProfile userProfile = buyTheme(firstTheme, currentUserProfile);
        List<UserThemeDTO> userThemeDTOS = themeService.getUserThemeDTOs(userProfile);
        Assertions.assertNotNull(userThemeDTOS);
        UserThemeDTO addedTheme = userThemeDTOS.getLast();
        Assertions.assertNotNull(addedTheme);
        Assertions.assertEquals(firstTheme.getId(), addedTheme.getThemeId());

        Assertions.assertEquals(firstTheme.getImagePath(), addedTheme.getThemeImagePath());
    }
}
