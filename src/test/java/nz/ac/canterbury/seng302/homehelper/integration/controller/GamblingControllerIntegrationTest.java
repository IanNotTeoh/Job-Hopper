package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.GamblingController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GamblingControllerIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal USER_POINTS = BigDecimal.valueOf(50L);
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private GamblingController gamblingController;
    @MockBean
    private JavaMailSender mailSender;
    @Autowired
    private MockMvc mockMvc;

    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    @Test
    void TestRedirection_UserIsNotLoggedIn_RedirectedToLogin() throws Exception {
        UserProfile user = createUserProfile();
        userRepository.save(user);
        mockMvc.perform(get("/rabbit-hole/rabbit-roulette"))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void TestDataPrepopulation_UserHas2Tickets_TicketCountIs2() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(2L);
        saveUser(user);
        mockMvc.perform(get("/rabbit-hole/rabbit-roulette"))
                .andExpect(status().isOk())
                .andExpect(view().name("rabbitRoulette"))
                .andExpect(model().attribute("ticketBalance", user.getTicketBalance()));
    }

    @Test
    void TestDataPrepopulation_UserHas50Points_PointCountIs50() throws Exception {
        UserProfile user = createUserProfile();
        saveUser(user);
        mockMvc.perform(get("/rabbit-hole/rabbit-roulette"))
                .andExpect(status().isOk())
                .andExpect(view().name("rabbitRoulette"))
                .andExpect(model().attribute("pointBalance", user.getPoints().setScale(2, RoundingMode.UNNECESSARY)));
    }

    @Test
    void TestLuckyWarrenRedirection_UserIsNotLoggedIn_RedirectedToLogin() throws Exception {
        UserProfile user = createUserProfile();
        userRepository.save(user);
        mockMvc.perform(get("/rabbit-hole/lucky-warren"))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void TestRabbitHoleRedirection_UserIsNotLoggedIn_RedirectedToLogin() throws Exception {
        UserProfile user = createUserProfile();
        userRepository.save(user);
        mockMvc.perform(get("/rabbit-hole/{id}", user.getUid()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void TestLuckyWarren_ValidUser_UserPointTicketBalanceDisplayed() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(2L);
        saveUser(user);
        mockMvc.perform(get("/rabbit-hole/lucky-warren"))
                .andExpect(status().isOk())
                .andExpect(view().name("luckyWarren"))
                .andExpect(model().attribute("ticketBalance", user.getTicketBalance()))
                .andExpect(model().attribute("pointBalance", user.getPoints().setScale(2, RoundingMode.UNNECESSARY)));
    }

    @Test
    void TestCarrotCacheRedirection_UserIsNotLoggedIn_RedirectedToLogin() throws Exception {
        UserProfile user = createUserProfile();
        userRepository.save(user);
        mockMvc.perform(get("/carrot-cache"))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/login"));
    }

    @WithMockUser(username = "fakeEmail@gmail.com", roles = "USER")
    @Test
    void TestCarrotCacheRedirection_UserDoesNotExist_RedirectedToLogin() throws Exception {
        mockMvc.perform(get("/carrot-cache"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void TestCarrotCacheDataPopulation_UserHas2Tickets_TicketCountIs2() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(2L);
        saveUser(user);
        mockMvc.perform(get("/carrot-cache"))
                .andExpect(status().isOk())
                .andExpect(view().name("carrotCache"))
                .andExpect(model().attribute("ticketBalance", user.getTicketBalance()));
    }

    @Test
    void TestCarrotCacheDataPopulation_UserHas50Points_PointCountIs50() throws Exception {
        UserProfile user = createUserProfile();
        saveUser(user);
        mockMvc.perform(get("/carrot-cache"))
                .andExpect(status().isOk())
                .andExpect(view().name("carrotCache"))
                .andExpect(model().attribute("pointBalance", user.getPoints().setScale(2, RoundingMode.UNNECESSARY)));
    }
}
