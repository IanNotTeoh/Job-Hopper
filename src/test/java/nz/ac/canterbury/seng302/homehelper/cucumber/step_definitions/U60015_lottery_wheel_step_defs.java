package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60015_lottery_wheel_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailyTicketService dailyTicketService;

    private UserProfile testUser;
    private boolean awarded;

    @Before("@lottery-wheel")
    public void setupMockMvc() {
        userRepository.deleteAll();
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
    }

    @Given("it is a new calendar day")
    public void it_is_a_new_calendar_day() {
        testUser = userRepository.save(
                new UserProfile("Test", "User", "test@example.com", "Password123!", 0L)
        );
        testUser.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userRepository.save(testUser);
    }

    @When("I log in for the first time that day")
    public void iLogInForTheFirstTimeThatDay() {
        awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(testUser.getUid());
    }

    @Then("I automatically receive {long} free tickets")
    public void i_automatically_receive_free_tickets(Long numTickets) {
        UserProfile updatedUser = userRepository.findById(testUser.getUid()).orElseThrow();
        Assertions.assertThat(awarded).isTrue();
        Assertions.assertThat(updatedUser.getTicketBalance()).isEqualTo(numTickets);
        Assertions.assertThat(updatedUser.getLastDailyTicketDate()).isEqualTo(LocalDate.now());
    }
}
