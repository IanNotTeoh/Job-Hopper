package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.InvalidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.ValidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.LuckyWarrenService;
import nz.ac.canterbury.seng302.homehelper.service.PointsService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.WagerValidator;
import org.assertj.core.api.Assertions;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60021_lucky_warren_step_defs {

    @Mock
    PointsService pointsService;
    @Mock
    DailyTicketService dailyTicketService;
    @Mock
    UserService userService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private WagerValidator wagerValidator;
    @Autowired
    private LuckyWarrenService luckyWarrenService;
    private List<Integer> selectedNumbers;
    private List<Integer> drawnNumbers;
    private ValidLuckyWarrenWagerResponse validWagerResponse;
    private BigDecimal userPointsBefore;

    @Before("@lucky-warren")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = mockMvc;
        selectedNumbers = List.of(1, 2, 3);
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    //AC1
    @Then("I can see my current ticket and point balance")
    public void I_can_see_my_current_ticket_and_point_balance() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        UserProfile currentUser = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertThat(modelAndView).isNotNull();
        Assertions.assertThat(modelAndView.getModel()).containsEntry("ticketBalance", currentUser.getTicketBalance());
        Assertions.assertThat(modelAndView.getModel()).containsEntry("pointBalance", currentUser.getPoints());
    }

    // AC3 AC4, AC8
    @Given("I am on the Lucky Warren page")
    public void i_am_on_the_lucky_warren_page() throws Exception {
        String request = "/lucky-warren";
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get(request,
                        cucumberTestContext.currentUser.getUid())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("luckyWarren"))
                .andReturn();
    }

    // AC3
    @When("I enter an invalid wager of {string} \\(not a positive whole number of at least one point) and try to start the game.")
    public void i_enter_an_invalid_wager_and_try_to_start_the_game(String wager) throws Exception {
        String request = "/warren-wager";
        cucumberTestContext.currentWager = null;
        try {
            cucumberTestContext.currentWager = new BigDecimal(wager);
        } catch (NumberFormatException ignored) {
        }
        LuckyWarrenWagerRequest wagerRequest = new LuckyWarrenWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), selectedNumbers);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post(request, cucumberTestContext.currentUser.getUid())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    // AC4
    @When("I enter a wager larger than my current point balance and try to start the game")
    public void i_enter_a_wager_larger_than_my_current_point_balance_and_try_to_start_the_game() throws Exception {
        String request = "/warren-wager";
        cucumberTestContext.currentWager = BigDecimal.valueOf(100);
        cucumberTestContext.currentUser.setPoints(BigDecimal.valueOf(50));
        LuckyWarrenWagerRequest wagerRequest = new LuckyWarrenWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), selectedNumbers);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post(request, cucumberTestContext.currentUser.getUid())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    // AC5, AC8, AC9
    @When("I start the game")
    public void i_start_the_game() throws Exception {
        String request = "/warren-wager";
        LuckyWarrenWagerRequest wagerRequest = new LuckyWarrenWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), selectedNumbers);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post(request, cucumberTestContext.currentUser.getUid())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    // AC8
    @When("I have not selected any numbers")
    public void i_have_not_selected_any_numbers() {
        selectedNumbers = List.of();
    }

    // AC3, AC4, AC5, AC8
    @Then("I receive an error and the game does not start.")
    public void i_receive_an_error_and_the_game_does_not_start() throws Exception {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        InvalidLuckyWarrenWagerResponse wagerErrorResponse = objectMapper.readValue(responseJson, InvalidLuckyWarrenWagerResponse.class);

        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse).isInstanceOf(InvalidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isNotBlank();
    }

    // AC5
    @Given("I have no tickets")
    public void i_have_no_tickets() {
        cucumberTestContext.currentUser.setTicketBalance(0L);
    }

    // AC9
    @Given("I have at least one ticket, a valid wager, and have selected at least one number")
    public void i_have_valid_ticket_wager_and_selection() {
        cucumberTestContext.currentUser.setTicketBalance(1L);
        cucumberTestContext.currentWager = BigDecimal.valueOf(50);
        cucumberTestContext.currentUser.setPoints(BigDecimal.valueOf(100));
        selectedNumbers = List.of(1);
    }

    // AC9
    @Then("My ticket and wager are deducted and the round begins.")
    public void my_ticket_and_wager_are_deducted_and_the_round_begins() {
        Long uid = cucumberTestContext.currentUser.getUid();
        UserProfile reloaded = userRepository.findById(uid).orElseThrow();
        assertEquals(0L, reloaded.getTicketBalance().longValue());
        assertEquals(BigDecimal.valueOf(50), reloaded.getPoints().setScale(0, RoundingMode.UNNECESSARY));
    }

    //AC11 and AC17
    @Given("the system will draw {string}")
    public void theSystemWillDraw(String expectedDrawnNumbers) {
        this.drawnNumbers = parseList(expectedDrawnNumbers);
        Mockito.doReturn(drawnNumbers).when(luckyWarrenService).drawSystemNumbers();
    }

    //AC11 and AC17
    @When("I select numbers {string}")
    public void i_play_a_round_with_selections(String userSelections) {
        cucumberTestContext.currentUser.setTicketBalance(1L);
        cucumberTestContext.currentUser.setPoints(new BigDecimal("500"));
        cucumberTestContext.currentWager = new BigDecimal("50");
        userRepository.save(cucumberTestContext.currentUser);
        userPointsBefore = cucumberTestContext.currentUser.getPoints();
        this.selectedNumbers = parseList(userSelections);
    }

    //AC11
    @Then("I see {int} matches")
    public void i_see_matches(Integer numMatches) throws UnsupportedEncodingException, JsonProcessingException {
        setValidWagerResponseAndSetDrawnNumbers();

    }

    //AC11 and AC17
    @Then("my calculated winnings are {int}")
    public void my_calculated_winnings_are(Integer appliedWinnings)
            throws UnsupportedEncodingException, JsonProcessingException {
        setValidWagerResponseAndSetDrawnNumbers();
        UserProfile userAfter = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElseThrow();
        BigDecimal pointsAfter = userAfter.getPoints();
        BigDecimal pointsDifference = pointsAfter.subtract(userPointsBefore);
        assertEquals(0, pointsDifference.setScale(0, RoundingMode.FLOOR)
                .compareTo(new BigDecimal(appliedWinnings).setScale(0, RoundingMode.FLOOR)));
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
    public void i_click_on_the_lucky_warren_game_card() throws Exception {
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

    /**
     * Helper function to parse a string-ified list of integers from the feature file to a list of integers
     * Since cucumbers does not allow integer lists as example parameters
     */
    private List<Integer> parseList(String input) {
        return Arrays.stream(input.replaceAll("[\\[\\] ]", "").split(","))
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    /**
     * Helper function to keep the valid wager response and the drawn numbers to later assert that the expected
     * results were returned from response after playing the lucky warren game
     */
    private void setValidWagerResponseAndSetDrawnNumbers() throws JsonProcessingException, UnsupportedEncodingException {
        MockHttpServletResponse response = cucumberTestContext.currentMvcResult.getResponse();
        String responseJson = response.getContentAsString();
        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatus());
        validWagerResponse = objectMapper.readValue(responseJson, ValidLuckyWarrenWagerResponse.class);
        this.drawnNumbers = validWagerResponse.drawnSystemNumbers();
    }

    @And("I can see my points updated by {int} and a success message is shown")
    public void i_can_see_my_points_updated_by_and_a_success_message_is_shown(Integer appliedWinnings) throws UnsupportedEncodingException, JsonProcessingException {
        MockHttpServletResponse response = cucumberTestContext.currentMvcResult.getResponse();
        String responseJson = response.getContentAsString();
        ValidLuckyWarrenWagerResponse responseObj =
                objectMapper.readValue(responseJson, ValidLuckyWarrenWagerResponse.class);

        assertEquals(
                cucumberTestContext.currentUser.getPoints().add(BigDecimal.valueOf(appliedWinnings)).setScale(0),
                responseObj.userPointBalance().setScale(0)
        );

        assertTrue(responseObj.resultMessage().contains("Lucky days!\nYou matched"));
    }


    @And("I can see my points updated by 0 and a loss message is shown")
    public void i_can_see_my_updated_points_and_a_loss_message_is_show() throws UnsupportedEncodingException, JsonProcessingException {
        MockHttpServletResponse response = cucumberTestContext.currentMvcResult.getResponse();
        String responseJson = response.getContentAsString();
        ValidLuckyWarrenWagerResponse responseObj =
                objectMapper.readValue(responseJson, ValidLuckyWarrenWagerResponse.class);

        String expectedBalance = cucumberTestContext.currentUser.getPoints()
                .subtract(cucumberTestContext.currentWager)
                .setScale(0, RoundingMode.UNNECESSARY)
                .toPlainString();

        assertTrue(responseJson.contains(expectedBalance));
        assertTrue(responseObj.resultMessage().contains("No luck this time.\nYou matched"));
    }

    //AC22
    @Then("I can see a message informing me that my {string}")
    public void i_can_see_message_of_floored_winnings(String flooredWinningsMessage) throws UnsupportedEncodingException {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertThat(responseJson.contains(flooredWinningsMessage)).isTrue();
    }
}