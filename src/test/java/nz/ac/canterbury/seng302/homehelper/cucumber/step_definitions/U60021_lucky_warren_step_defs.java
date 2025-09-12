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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
        String request = "/rabbit-hole/lucky-warren";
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