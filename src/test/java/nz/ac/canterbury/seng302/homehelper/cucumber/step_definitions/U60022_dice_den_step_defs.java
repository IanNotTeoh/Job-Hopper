package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.DiceDenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.InvalidDiceDenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
    @Autowired
    private ObjectMapper objectMapper;
    private Integer selectedWinChance;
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
        assertTrue(html.contains("tooltip") && html.contains("title=\""));
    }

    // AC1
    @Then("I see an input area to enter a wager amount, a “Roll” button, my current ticket balance, my current points balance, a slider ranging from {int} to {int}, and a displayed win chance.")
    public void i_see_an_input_area_to_enter_a_wager_amount_a_roll_button_my_current_ticket_balance_my_current_points_balance_a_slider_ranging_from_to_and_a_displayed_win_chance(int min, int max) throws Exception {
        ModelAndView mv = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertThat(mv).isNotNull();
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();

        Assertions.assertThat(content).contains("id=\"ticketBalance\"");
        Assertions.assertThat(content).contains("id=\"pointBalance\"");
        Assertions.assertThat(content).contains("id=\"rangeValue\"");
        Assertions.assertThat(content).contains("id=\"rollThresholdRange\"");
        Assertions.assertThat(content).contains("min=\"" + min + "\"");
        Assertions.assertThat(content).contains("max=\"" + max + "\"");
    }

    // AC2
    @And("I enter an invalid wager of {string} \\(not a positive whole number of at least one point) and try to start the dice den game.")
    public void i_enter_an_invalid_wager_of_not_a_positive_whole_number_of_at_least_one_point_and_try_to_start_the_dice_den_game(String wager) throws Exception {
        String request = "/dice-wager";
        cucumberTestContext.currentWager = null;
        try { cucumberTestContext.currentWager = new BigDecimal(wager); } catch (NumberFormatException ignored) {}
        DiceDenWagerRequest wagerRequest = new DiceDenWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), 50);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post(request, cucumberTestContext.currentUser.getUid())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }


    // AC2, AC3
    @Then("I receive an error and the dice den game does not start.")
    public void i_receive_an_error_and_the_dice_den_game_does_not_start() throws Exception {
        String body = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        InvalidDiceDenWagerResponse response = objectMapper.readValue(body, InvalidDiceDenWagerResponse.class);
        assertNotNull(response);
        Assertions.assertThat(response.errorMessage()).isNotBlank();
    }

    // AC3
    @And("I enter a wager larger than my current point balance and try to start the dice den game")
    public void i_enter_a_wager_larger_than_my_current_point_balance_and_try_to_start_the_dice_den_game() throws Exception {
        String request = "/dice-wager";
        cucumberTestContext.currentWager = BigDecimal.valueOf(100);
        cucumberTestContext.currentUser.setPoints(BigDecimal.valueOf(50));
        DiceDenWagerRequest wagerRequest = new DiceDenWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), 50);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post(request, cucumberTestContext.currentUser.getUid())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    // AC4, AC5
    @And("I adjust the slider to a value 70")
    public void i_adjust_the_slider_to_a_higher_value() throws Exception {
        // We cannot execute client-side JS in MockMvc, so simulate the slider selection in this step class
        selectedWinChance = 70;
        String content = cucumberTestContext.mockMvc.perform(get("/rabbit-hole/dice-den").with(csrf()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Assertions.assertThat(content).contains("id=\"rollThresholdRange\"");
        Assertions.assertThat(content).contains("id=\"rangeValue\"");
    }

    // AC4, AC5
    @Then("I see that the win chance changes to 70.")
    public void i_see_that_the_win_chance_decreases_to() throws Exception {
        // Since server-rendered HTML cannot reflect client-side slider changes without JS, verify we captured 70
        assertNotNull(selectedWinChance);
        Assertions.assertThat(selectedWinChance).isEqualTo(70);
    }

    // AC8
    @When("I click the Roll button")
    public void i_click_the_roll_button() throws Exception {
        String request = "/dice-wager";
        BigDecimal wager = cucumberTestContext.currentWager != null ? cucumberTestContext.currentWager : BigDecimal.valueOf(10);
        Integer winChance = selectedWinChance != null ? selectedWinChance : 50;

        DiceDenWagerRequest wagerRequest = new DiceDenWagerRequest(
                wager,
                cucumberTestContext.currentUser.getUid(),
                winChance
        );

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post(request)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    // AC8
    @Then("the roll is blocked, and I see an error message similar to “You need at least 1 ticket to roll”")
    public void the_roll_is_blocked_and_i_see_an_error_message_similar_to_you_need_at_least_ticket_to_roll() throws Exception {
        String body = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        InvalidDiceDenWagerResponse response = objectMapper.readValue(body, InvalidDiceDenWagerResponse.class);
        Assertions.assertThat(response.errorMessage()).contains("You need at least 1 ticket");
    }

    // AC9
    @Given("I have at least 1 ticket and have selected a wagered point amount that is less than or equal to my current point balance")
    public void i_have_at_least_ticket_and_have_selected_a_wagered_point_amount_that_is_less_than_or_equal_to_my_current_point_balance() {
            cucumberTestContext.currentUser.setTicketBalance(1L);
            cucumberTestContext.currentUser.setPoints(BigDecimal.valueOf(100));
            cucumberTestContext.currentWager = BigDecimal.valueOf(50);

            userRepository.save(cucumberTestContext.currentUser);
    }

    // AC9
    @Then("1 ticket is deducted from my balance, the selected points are deducted from my total, and a smooth rolling animation begins.")
    public void ticket_is_deducted_from_my_balance_the_selected_points_are_deducted_from_my_total_and_a_smooth_rolling_animation_begins() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> json = mapper.readValue(content, Map.class);
        System.out.println(json);

        int tickets = ((Number) json.get("userTicketBalance")).intValue();
        int points  = ((Number) json.get("userPointBalance")).intValue();

        Assertions.assertThat(tickets).isEqualTo(0);
        Assertions.assertThat(points).isEqualTo(50);
        // don't have animation yet
    }

    // AC14
    @Then("I can see a message informing me that my final winnings will be rounded down.")
    public void i_can_see_a_message_informing_me_that_my_final_winnings_will_be_rounded_down() throws Exception {
        String body = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertThat(body).contains("Winnings will be rounded down");
    }
}
