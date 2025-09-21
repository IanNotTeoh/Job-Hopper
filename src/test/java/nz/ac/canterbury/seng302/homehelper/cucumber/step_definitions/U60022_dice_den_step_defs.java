package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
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
}
