package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;
import nz.ac.canterbury.seng302.homehelper.record.*;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.CarrotCacheSessionService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Random;

import static nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus.WON;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60020_carrot_cache_step_defs {
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CarrotGameRepository carrotGameRepository;
    @Autowired
    private CarrotCacheSessionService carrotGameService;
    @Autowired
    private CarrotCacheSessionService carrotCacheSessionService;
    private CarrotGame currentGame =null;
    private BigDecimal prevUserPointBalance;
    private static int BOMB_FALSE = 24;
    private static int BOMB_TRUE = 0;

    @Before("@carrot-cache")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
    }

    @After("@carrot-cache")
    public void tearDown() {
        carrotGameRepository.deleteAll();
        userRepository.deleteAll();
    }
    private void setRandomReturning(int bombOnClick) {
        Random mockRandom = Mockito.mock(Random.class);
        when(mockRandom.nextInt()).thenReturn(bombOnClick);
        ReflectionTestUtils.setField(carrotCacheSessionService, "random", mockRandom);
    }

    @When("I navigate to the Carrot Cache page")
    public void i_navigate_to_the_carrot_cache_page() throws Throwable {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        MockMvcRequestBuilders.get("/carrot-cache")
                                .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I press bet on carrot cache")
    public void i_press_bet() throws Exception {
        CarrotCacheWagerRequest wagerRequest = new CarrotCacheWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), 3);
        cucumberTestContext.currentMvcResult =
                cucumberTestContext.mockMvc.perform(post("/carrot-wager")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(wagerRequest)))
                        .andReturn();
    }

    @Then("I see a carrot wager error message in Json {string}")
    public void i_see_a_spin_error_message_in_json(String expectedMessage) throws UnsupportedEncodingException, JsonProcessingException {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        InvalidCarrotWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidCarrotWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(expectedMessage);
    }

    @Then("my point balance is updated to {double} after submitting the carrot cache wager")
    public void my_point_balance_is_updated_to(Double updatedPoints) {
        UserProfile user = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertThat(user).isNotNull();
        Assertions.assertThat(user.getPoints()).isEqualTo(BigDecimal.valueOf(updatedPoints).setScale(0, RoundingMode.UNNECESSARY));
    }


    @Given("I bet {bigdecimal} points and the Carrot Cache game has started")
    public void i_bet_points_and_the_carrot_cache_game_has_started(BigDecimal points) {
        currentGame = carrotGameService.createCarrotCacheSession(points,cucumberTestContext.currentUser.getUid(), 3);
    }

    @When("I click a tile that contains a {string}")
    public void i_click_a_tile_that_contains_a_X(String element)throws Exception{
            if (Objects.equals(element, "carrot")){
                setRandomReturning(BOMB_FALSE);}
            else{
                setRandomReturning(BOMB_TRUE);
            }
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        post("/carrot-wager/{gameId}/click",currentGame.getId())
                                .with(csrf())
                                .with(user(cucumberTestContext.currentUser.getEmail()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new ClickTileRequest(1))))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("that tile is revealed as a {string}")
    public void that_tile_is_revealed_as_a_carrot(String element) throws UnsupportedEncodingException, JsonProcessingException {
        String json = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();


        if (Objects.equals(element, "carrot")){
            ActiveClickResponse res = objectMapper.readValue(json, ActiveClickResponse.class);
            assertThat(res).isNotNull();
            assertThat(res.tileIndexClicked()).isEqualTo(1);
            assertThat(res.isBomb()).isFalse();
        }  else{
            TerminalClickResponse res = objectMapper.readValue(json, TerminalClickResponse.class);
            assertThat(res.revealedTiles().get(0)).isEqualTo(1);
        }

    }

    @Then("all tiles are revealed")
    public void all_tiles_are_revealed() throws UnsupportedEncodingException,
            JsonProcessingException {
        String json = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        int numberOfRemainingCarrots =
                currentGame.getNumberOfCarrotsRemaining();
        int numberOfRemainingBombs =
                currentGame.getNumberOfBombsRemaining();
        TerminalClickResponse res = objectMapper.readValue(json, TerminalClickResponse.class);
        assertThat(res).isNotNull();
        assertThat(res.revealedTiles().size()).isEqualTo(25);
        long zeros = res.revealedTiles().stream().filter(v -> v == 0).count();
        long ones  = res.revealedTiles().stream().filter(v -> v == 1).count();
        assertThat(zeros).isEqualTo(numberOfRemainingCarrots);
        assertThat(ones).isEqualTo(numberOfRemainingBombs);

    }

    @And("the game is finished")
    public void theGameIsFinished() throws UnsupportedEncodingException, JsonProcessingException {
        String json = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        TerminalClickResponse res = objectMapper.readValue(json, TerminalClickResponse.class);
        assertThat(res.status()).isIn(WON, CarrotGameStatus.LOST);
        java.util.UUID id = currentGame.getId();
        assertThatThrownBy(() -> carrotGameService.getCarrotCacheSession(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game session not found");
        assertThat(carrotGameRepository.findCarrotGameByUUID(id)).isEmpty();
    }

    @And("my current winnings are {bigdecimal}")
    public void my_current_winnings_are(BigDecimal winnings) {
        CarrotGame game=
                carrotGameService.getCarrotCacheSession(currentGame.getId());
        game.setWinnings(winnings);
        carrotGameRepository.save(game);
    }

    @Then("my displayed winnings equal {bigdecimal} + {bigdecimal}")
    public void myDisplayedWinningsEqual(BigDecimal base ,
                                         BigDecimal increment) throws UnsupportedEncodingException, JsonProcessingException {
        String json = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        ActiveClickResponse res = objectMapper.readValue(json, ActiveClickResponse.class);
        assertThat(res.status()).isEqualTo(CarrotGameStatus.ACTIVE);
        assertThat(res.isBomb()).isFalse();
        BigDecimal expected = base.add(increment);
        assertThat(res.currentWinnings()).isEqualByComparingTo(expected);
        CarrotGame game = carrotGameService.getCarrotCacheSession(currentGame.getId());
        assertThat(game.getWinnings()).isEqualByComparingTo(expected);
    }

    @And("the game remains in progress")
    public void theGameRemainsInProgress() throws Exception {
        String json = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        ActiveClickResponse res = objectMapper.readValue(json, ActiveClickResponse.class);
        assertThat(res.status()).isEqualTo(CarrotGameStatus.ACTIVE);
        CarrotGame game = carrotGameService.getCarrotCacheSession(currentGame.getId());
        assertThat(game.getStatus()).isEqualTo(CarrotGameStatus.ACTIVE);
    }

    // AC10
    @Given("the game has started")
    public void the_game_has_started() throws Exception {
        CarrotCacheWagerRequest wagerRequest = new CarrotCacheWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), 3);
        cucumberTestContext.currentMvcResult =
                cucumberTestContext.mockMvc.perform(post("/carrot-wager")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    // AC10
    @When("I click the cashout button")
    public void i_click_the_cashout_button() throws Exception {
        prevUserPointBalance = cucumberTestContext.currentUser.getPoints();
        currentGame = carrotGameService.createCarrotCacheSession(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), 3);
        CarrotCacheWagerRequest wagerRequest = new CarrotCacheWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid(), 3);
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/carrot-wager/cashout/" + currentGame.getId())
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(wagerRequest)))
        .andReturn();
    }

     // AC10
    @Then("the current winnings is added to my point balance and the game ends")
    public void the_current_winnings_is_added_to_my_point_balance_and_the_game_ends() throws Exception {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        TerminalClickResponse cashoutResponse = objectMapper.readValue(responseJson, TerminalClickResponse.class);

        Assertions.assertThat(cashoutResponse).isNotNull();
        Assertions.assertThat(cashoutResponse).isInstanceOf(TerminalClickResponse.class);
        assertThat(cashoutResponse.status()).isEqualTo(WON);
        UserProfile user = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        assert user != null;
        assertThat(cashoutResponse.userPointBalance()).isEqualByComparingTo(user.getPoints());
        assertThat(prevUserPointBalance).isLessThan(user.getPoints());
    }

    // AC17
    @Then("I can see a message informing me that my final winnings will be floored.")
    public void i_can_see_a_message_informing_me_that_my_final_winnings_will_be_floored() throws Exception {
        String expectedMessage = "Note: Final winnings are floored.";
        String html = cucumberTestContext.currentMvcResult
            .getResponse()
            .getContentAsString();
        assertTrue(html.contains(expectedMessage));
    }
}