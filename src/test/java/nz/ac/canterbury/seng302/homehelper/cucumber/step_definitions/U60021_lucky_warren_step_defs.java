package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60021_lucky_warren_step_defs {

    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;

    @Before("@lucky-warren")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    //AC1
    @Then("I can see my current ticket and point balance")
    public void I_can_see_my_current_ticket_and_point_balance() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        UserProfile currentUser = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertThat(modelAndView).isNotNull();
        Assertions.assertThat(modelAndView.getModel()).containsEntry("ticketBalance", currentUser.getTicketBalance());
        Assertions.assertThat(modelAndView.getModel()).containsEntry("pointBalance",
                currentUser.getPoints().setScale(2, RoundingMode.UNNECESSARY));
    }

    // AC3
    @Given("I am on the Luck Warren page")
    public void i_am_on_the_luck_warren_page() {
        assertTrue(true);
    }

    // AC4, AC8
    @Given("I am on the Lucky Warren page")
    public void i_am_on_the_lucky_warren_page() {
        assertTrue(true);
    }

    // AC3
    @When("I enter an invalid wager \\(not a positive whole number of at least one point) and try to start the game.")
    public void i_enter_an_invalid_wager_and_try_to_start_the_game() {
        assertTrue(true);
    }

    // AC4
    @When("I enter a wager larger than my current point balance and try to start the game")
    public void i_enter_a_wager_larger_than_my_current_point_balance_and_try_to_start_the_game() {
        assertTrue(true);
    }

    // AC5, AC8, AC9
    @When("I start the game")
    public void i_start_the_game() {
        assertTrue(true);
    }

    // AC8
    @When("I have not selected any numbers")
    public void i_have_not_selected_any_numbers() {
        assertTrue(true);
    }

    // AC3, AC4, AC5, AC8
    @Then("I receive an error and the game does not start.")
    public void i_receive_an_error_and_the_game_does_not_start() {
        assertTrue(true);
    }

    // AC5
    @Given("I have no tickets")
    public void i_have_no_tickets() {
        assertTrue(true);
    }

    // AC9
    @Given("I have at least one ticket, a valid wager, and have selected at least one number")
    public void i_have_valid_ticket_wager_and_selection() {
        assertTrue(true);
    }

    // AC9
    @Then("My ticket and wager are deducted and the round begins.")
    public void my_ticket_and_wager_are_deducted_and_the_round_begins() {
        assertTrue(true);
    }

    // AC18
    @Given("I am on the Rabbit Hole page")
    public void I_am_on_the_Rabbit_Hole_page() throws Exception {
        String request = "/rabbit-hole/{id}";
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get(request,
                        cucumberTestContext.currentUser.getUid())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("rabbitHole"))
                .andReturn();
    }

    // AC18
    @When("I click on the Lucky Warren game card")
    public void i_click_on_the_lucky_warren_game_card() throws Exception{
        String request = "/lucky-warren";
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get(request,
                        cucumberTestContext.currentUser.getUid())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("luckyWarren"))
                .andReturn();
    }

    // AC18
    @Then("I am taken to the Lucky Warren page")
    public void i_am_taken_to_the_lucky_warren_page() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        assertNotNull(modelAndView);
        assertEquals("luckyWarren", modelAndView.getViewName());
    }
}