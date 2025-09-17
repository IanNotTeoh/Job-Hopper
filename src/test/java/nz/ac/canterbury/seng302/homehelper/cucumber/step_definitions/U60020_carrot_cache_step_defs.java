package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.InvalidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
        CarrotCacheWagerRequest wagerRequest = new CarrotCacheWagerRequest(cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid());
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
        Assertions.assertThat(user.getPoints()).isEqualTo(BigDecimal.valueOf(updatedPoints).setScale(4, RoundingMode.UNNECESSARY));
    }
}