package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60022_dice_den_step_defs {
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

    @Before("@dice-den")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    @When("I navigate to the dice den page")
    public void i_navigate_to_the_dice_den_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/rabbit-hole/dice-den")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("diceDen"))

                .andReturn();
    }

    @Then("I can see an i button that when hovered over has help text explaining how the game works")
    public void i_can_see_an_i_button_that_when_hovered_over_has_help_text_explaining_how_the_game_works() throws Exception {
        String html = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertTrue(html.contains("tooltip") && html.contains("title=\""));
    }

    // AC1
    @Then("I see an input area to enter a wager amount, a “Roll” button, my current ticket balance, my current points balance, a slider ranging from {int} to {int}, and a displayed win chance.")
    public void i_see_an_input_area_to_enter_a_wager_amount_a_roll_button_my_current_ticket_balance_my_current_points_balance_a_slider_ranging_from_to_and_a_displayed_win_chance(int arg0, int arg1) {
    }

    // AC2
    @And("I enter an invalid wager of <wager> \\(not a positive whole number of at least one point) and try to start the dice den game.")
    public void i_enter_an_invalid_wager_of_wager_not_a_positive_whole_number_of_at_least_one_point_and_try_to_start_the_dice_den_game() {
    }

    // AC2, AC3
    @Then("I receive an error and the dice den game does not start.")
    public void i_receive_an_error_and_the_dice_den_game_does_not_start() {
    }

    // AC3
    @And("I enter a wager larger than my current point balance and try to start the dice den game")
    public void i_enter_a_wager_larger_than_my_current_point_balance_and_try_to_start_the_dice_den_game() {
    }

    // AC4
    @And("I adjust the slider to a higher value")
    public void i_adjust_the_slider_to_a_higher_value() {
    }

    // AC4
    @Then("I see that the win chance decreases because rolling a number greater than or equal to a higher threshold on a {int}-sided dice is less likely, and the potential net gain on a win increases to reflect the higher risk.")
    public void i_see_that_the_win_chance_decreases_because_rolling_a_number_greater_than_or_equal_to_a_higher_threshold_on_a_sided_dice_is_less_likely_and_the_potential_net_gain_on_a_win_increases_to_reflect_the_higher_risk(int arg0) {
    }

    // AC5
    @And("I adjust the slider to a lower value")
    public void i_adjust_the_slider_to_a_lower_value() {
    }

    // AC5
    @Then("I see that the win chance increases.")
    public void i_see_that_the_win_chance_increases() {
    }

    // AC8
    @When("I click the Roll button")
    public void i_click_the_roll_button() {
    }

    // AC8
    @Then("the roll is blocked, and I see an error message similar to “You need at least {int} ticket to roll”")
    public void the_roll_is_blocked_and_i_see_an_error_message_similar_to_you_need_at_least_ticket_to_roll(int arg0) {
    }

    // AC9
    @Given("I have at least {int} ticket and have selected a wagered point amount that is less than or equal to my current point balance")
    public void i_have_at_least_ticket_and_have_selected_a_wagered_point_amount_that_is_less_than_or_equal_to_my_current_point_balance(int arg0) {
    }

    // AC9
    @When("I press “Roll”")
    public void i_press_roll() {
    }

    // AC9
    @Then("{int} ticket is deducted from my balance, the selected points are deducted from my total, and a smooth rolling animation begins.")
    public void ticket_is_deducted_from_my_balance_the_selected_points_are_deducted_from_my_total_and_a_smooth_rolling_animation_begins(int arg0) {
    }

    // AC14
    @Then("I can see a message informing me that my final winnings will be floored.")
    public void i_can_see_a_message_informing_me_that_my_final_winnings_will_be_floored() {
    }
}
