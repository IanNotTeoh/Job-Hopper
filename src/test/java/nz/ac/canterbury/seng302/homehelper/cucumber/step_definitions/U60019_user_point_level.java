package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.PointsService;
import nz.ac.canterbury.seng302.homehelper.service.PointsTransactionService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60019_user_point_level {

    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private SessionValidator sessionValidator;

    @Autowired
    private PointsTransactionService pointsTransactionService;

    @Autowired
    private DailyTicketService dailyTicketService;

    private int prevLevel;
    private long prevNumDailyTickets;
    private long priorTicketBalance;

    @Before("@User-Point-Level")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    @When("I go to my profile page,")
    public void i_go_to_my_profile_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        MockMvcRequestBuilders.get("/profile/{id}", cucumberTestContext.currentUser.getUid())
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I can see my current level")
    public void i_can_see_my_current_level() {
        pointsTransactionService.updateUserLevel(cucumberTestContext.currentUser, cucumberTestContext.currentUser.getPoints());
        Assertions.assertEquals(1, cucumberTestContext.currentUser.getLevel());
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        Long userId = cucumberTestContext.currentUser.getUid();
        UserProfile dbUser = userRepository.findById(userId).orElseThrow();
        pointsTransactionService.updateUserLevel(dbUser, dbUser.getPoints());
        int levelFromPage = (int) modelAndView.getModel().get("level");
        Assertions.assertEquals(dbUser.getLevel(), levelFromPage);
    }

    @When("My points increase")
    public void my_points_increase() {
        pointsService.changeUserPoints(cucumberTestContext.currentUser.getUid(), BigDecimal.valueOf(2000));
    }

    @Then("my level increases")
    public void my_level_increases() {
        UserProfile updatedUser = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertEquals(2, updatedUser.getLevel());
    }

    @Given("I am level {int}")
    public void i_am_level(int level) {
        UserProfile user = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);

        prevLevel = level;
        prevNumDailyTickets = level + 1;
        priorTicketBalance = cucumberTestContext.currentUser.getTicketBalance();

        user.setLevel(level);
        user.setTicketBalance(0L);
        user.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userRepository.save(user);
    }

    @When("I level up by one")
    public void i_level_up_by_one() {
        UserProfile user = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        user.setLevel(prevLevel + 1);
        userRepository.save(user);
    }

    @Then("I receive one additional daily ticket")
    public void i_receive_one_additional_daily_ticket() {
        UserProfile userBefore = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);

        boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(userBefore);
        Assertions.assertTrue(awarded);

        UserProfile after = userRepository.findById(userBefore.getUid()).orElseThrow();
        long newNumDailyTickets = after.getTicketBalance() - priorTicketBalance;
        Assertions.assertEquals(prevNumDailyTickets + 1, newNumDailyTickets);
        Assertions.assertEquals(LocalDate.now(), after.getLastDailyTicketDate());
    }

    @Then("I can see my level {int} with a tooltip next to it explaining how it works")
    public void i_can_see_my_current_level_with_a_tooltip_next_to_it_explaining_how_it_works(int level) throws Exception {
        String html = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();

        Assertions.assertTrue(html.contains(String.valueOf(level)));
        Assertions.assertTrue(html.contains("data-bs-toggle=\"tooltip\""));
    }

}
