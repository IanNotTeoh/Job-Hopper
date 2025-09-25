package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.configuration.DailyTicketOnLoginSuccessHandler;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.ThemeRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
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
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PointsShopControllerIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private UserProfile currentUserProfile;
    @MockBean
    private AuthenticationManager authenticationManager;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @MockBean
    private SessionValidator sessionValidator;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private DailyTicketOnLoginSuccessHandler dailyTicketOnLoginSuccessHandler;
    @Autowired
    private ThemeRepository themeRepository;
    @Autowired
    private ThemeService themeService;

    void initialiseThemes() {
        List<Theme> themesToAdd = new ArrayList<>();
        themesToAdd.add(new Theme("Carrot", 100, "/images/Carrot.png", CARROT_THEME_FILE));
        themesToAdd.add(new Theme("Deep Ocean", 50, "/images/Deep Ocean.png", DEEP_OCEAN_THEME_FILE));
        themesToAdd.add(new Theme("Strawberry", 50, "/images/Strawberry.png", STRAWBERRY_THEME_FILE));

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
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }
        String uniqueEmail = "poishoconinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(100)));
        initialiseThemes();
    }

    @Test
    void GetPointsShopPage_ValidUser_PointsShopPageShown() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);

        mockMvc.perform(get("/shop/{uid}", currentUserProfile.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name("shop"))
                .andExpect(model().attributeExists("themes"))
                .andExpect(model().attributeExists("ownedThemes"))
                .andExpect(model().attributeExists("tickets"))
                .andExpect(model().attributeExists("points"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Carrot")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Deep Ocean")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Strawberry")));

    }

    @Test
    @Transactional
    void PostBuyTheme_ValidInputs_ReturnPointsShopPageWithOwnedTheme() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        int initialSize = currentUserProfile.getThemes().size();
        currentUserProfile.setPoints(BigDecimal.valueOf(100));
        userRepository.save(currentUserProfile);
        Long themeId = themeService.getAllThemes().get(1).getId();

        mockMvc.perform(post("/buy/theme/" + themeId + "/" + currentUserProfile.getUid())
                        .with(csrf()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/shop/" + currentUserProfile.getUid()));
        currentUserProfile = userRepository.findByEmail(currentUserProfile.getEmail()).orElse(null);
        Assertions.assertNotNull(currentUserProfile);
        Assertions.assertEquals(initialSize + 1, currentUserProfile.getThemes().size());
    }

    @Test
    @Transactional
    void PostBuyTheme_InvalidInputs_ReturnPointsShopPageWithError() throws Exception {
        currentUserProfile.setPoints(BigDecimal.ZERO);
        userRepository.save(currentUserProfile);

        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);

        int initialSize = currentUserProfile.getThemes().size();
        Long themeId = themeService.getAllThemes().getFirst().getId();

        mockMvc.perform(post("/buy/theme/" + themeId + "/" + currentUserProfile.getUid())
                        .with(csrf()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/shop/" + currentUserProfile.getUid()))
                .andExpect(flash().attributeExists("failedThemeId"))
                .andExpect(flash().attribute("failedThemeId", themeId));

        currentUserProfile = userRepository.findByEmail(currentUserProfile.getEmail()).orElse(null);
        Assertions.assertNotNull(currentUserProfile);
        Assertions.assertEquals(initialSize, currentUserProfile.getThemes().size());
    }

    @Test
    @Transactional
    void PostBuyTicket_ValidInputs_ReturnPointsShopPageWithExtraTicket() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        Long userTicketAmount = currentUserProfile.getTicketBalance();
        currentUserProfile.setPoints(BigDecimal.valueOf(1000));
        userRepository.save(currentUserProfile);

        mockMvc.perform(post("/buy/ticket/" + currentUserProfile.getUid())
                        .with(csrf()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/shop/" + currentUserProfile.getUid()))
                .andExpect(flash().attributeExists("openTicketTab"))
                .andExpect(flash().attribute("openTicketTab", true));
        currentUserProfile = userRepository.findByEmail(currentUserProfile.getEmail()).orElse(null);
        Assertions.assertNotNull(currentUserProfile);
        Assertions.assertEquals(userTicketAmount + 1L, currentUserProfile.getTicketBalance());
    }

    @Test
    @Transactional
    void PostBuyTicket_InvalidInputs_ReturnPointsShopPageWithExtraTicket() throws Exception {
        currentUserProfile.setPoints(BigDecimal.ZERO);
        userRepository.save(currentUserProfile);

        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);

        Long userTicketAmount = currentUserProfile.getTicketBalance();

        mockMvc.perform(post("/buy/ticket/" + currentUserProfile.getUid())
                        .with(csrf()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/shop/" + currentUserProfile.getUid()))
                .andExpect(flash().attributeExists("openTicketTab"))
                .andExpect(flash().attribute("openTicketTab", true))
                .andExpect(flash().attributeExists("purchaseErrorMessage"))
                .andExpect(flash().attributeExists("failedTicket"));

        currentUserProfile = userRepository.findByEmail(currentUserProfile.getEmail()).orElse(null);
        Assertions.assertNotNull(currentUserProfile);
        Assertions.assertEquals(userTicketAmount, currentUserProfile.getTicketBalance());
    }
}
