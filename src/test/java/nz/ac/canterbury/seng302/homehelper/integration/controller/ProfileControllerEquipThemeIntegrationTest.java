package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.UserThemeRequest;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class ProfileControllerEquipThemeIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    // its 2L since addUser by default creates the DEFAULT THEME IF NOT PRESENT (only a case in tests due to lack of
    // test data loader)
    private final Long carrotThemeId = 2L;
    private UserProfile currentUserProfile;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @MockBean
    private SessionValidator sessionValidator;
    @Autowired
    private ThemeService themeService;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private JavaMailSender javaMailSender;

    void initialiseThemes() {
        List<Theme> themesToAdd = new ArrayList<>();
        themesToAdd.add(new Theme("Carrot", 100, "/images/Carrot.png", CARROT_THEME_FILE, null));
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
        System.out.println("Adding theme " + theme);
        userProfile.getThemes().add(theme);
        return userService.updateUser(userProfile);
    }

    private MvcResult equipTheme(Theme theme, UserProfile userProfile) throws Exception {
        UserThemeRequest userThemeRequest = new UserThemeRequest(userProfile.getUid(), theme.getId());
        return mockMvc.perform(post("/theme").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userThemeRequest))
                        .with(csrf()))
                .andReturn();
    }

    @Test
    void TestEquipTheme_UserNotLoggedIn_ErrorReturned() throws Exception {
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        UserProfile userProfile = buyTheme(firstTheme, currentUserProfile);
        MvcResult equipThemeResponse = equipTheme(firstTheme, userProfile);

        Assertions.assertNotNull(equipThemeResponse);
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED.value(), equipThemeResponse.getResponse().getStatus());
    }

    @Test
    void TestEquipTheme_UserDoesNotOwnTheme_ErrorReturned() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        MvcResult equipThemeResponse = equipTheme(firstTheme, currentUserProfile);

        Assertions.assertNotNull(equipThemeResponse);
        Assertions.assertEquals(HttpStatus.BAD_REQUEST.value(), equipThemeResponse.getResponse().getStatus());
        Assertions.assertEquals("invalid theme", equipThemeResponse.getResponse().getContentAsString());
    }

    @Test
    void TestEquipTheme_UserDoesOwnTheme_ConfirmationReturned() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        Theme firstTheme = themeService.getThemeById(carrotThemeId).orElseThrow();
        UserProfile userProfile = buyTheme(firstTheme, currentUserProfile);
        MvcResult equipThemeResponse = equipTheme(firstTheme, userProfile);

        Assertions.assertNotNull(equipThemeResponse);
        Assertions.assertEquals(HttpStatus.OK.value(), equipThemeResponse.getResponse().getStatus());
        Assertions.assertEquals(firstTheme.getName() + " equipped", equipThemeResponse.getResponse().getContentAsString());
    }
}
