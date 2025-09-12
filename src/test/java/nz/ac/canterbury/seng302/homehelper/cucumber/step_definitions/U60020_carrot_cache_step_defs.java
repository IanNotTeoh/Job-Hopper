package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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

    @Before("@carrot-cache")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }


    @When("I navigate to the Carrot Cache page")
    public void i_navigate_to_the_carrot_cache_page() throws Throwable {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        MockMvcRequestBuilders.get("/carrot-cache")
                                .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }
}
