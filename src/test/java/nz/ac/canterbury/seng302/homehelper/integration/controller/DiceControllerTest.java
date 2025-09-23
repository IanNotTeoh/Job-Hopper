package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.DiceDenService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.WagerValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import java.math.BigDecimal;
import java.util.Map;
import static org.hamcrest.core.StringContains.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DiceControllerTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal USER_POINTS = BigDecimal.valueOf(50L);
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private JavaMailSender mailSender;
    @Autowired
    SessionValidator sessionValidator;
    @Autowired
    WagerValidator wagerValidator;
    @Autowired
    DailyTicketService dailyTicketService;
    @Autowired
    DiceDenService diceDenService;
    private String body(long userId, int wagerPoints, double winChance) throws Exception {
        var m = Map.of("userID", userId, "wagerPoints", wagerPoints, "winChance", winChance);
        return objectMapper.writeValueAsString(m);
    }

    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    private UserProfile saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
        return user;
    }

    @Test
    void submitDiceDenWager_notLoggedIn_returns401_andSkipsServices() throws Exception {
        mockMvc.perform(post("/dice-wager")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(42L, 100, 0.5))
                        .with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorMessage").value("User not logged in"));
    }

    @Test
    void submitDiceDenWager_validationError_returns400_NoTicket() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(0L);
        user.setPoints(BigDecimal.valueOf(100.000));
        saveUser(user);
        mockMvc.perform(post("/dice-wager")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(user.getUid(), 50, 20))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorMessage").value("You need at least 1 ticket to play"));
    }
    @Test
    void submitDiceDenWager_validationError_returns400_MorePointsThanUserHas() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(3L);
        user.setPoints(BigDecimal.valueOf(100.000));
        saveUser(user);
        mockMvc.perform(post("/dice-wager")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(user.getUid(), 2000000, 20))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorMessage").value("Your wager must not exceed your current balance or exceed the limit of 999,999,999,999,999"));
    }

    @Test
    void submitDiceDenWager_validationError_returns400_probabilitylessThan1() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(3L);
        user.setPoints(BigDecimal.valueOf(100.000));
        saveUser(user);
        mockMvc.perform(post("/dice-wager")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(user.getUid(), 70, 0.1))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorMessage").value("Your slider value must be in the range of 1 and 99 inclusive"));
    }
    @Test
    void submitDiceDenWager_validationError_returns400_probabilityMoreThan1() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(3L);
        user.setPoints(BigDecimal.valueOf(100.000));
        saveUser(user);
        mockMvc.perform(post("/dice-wager")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(user.getUid(), 70, 100))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorMessage").value("Your slider value must be in the range of 1 and 99 inclusive"));
    }
}
