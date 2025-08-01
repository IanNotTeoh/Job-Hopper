package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U600_8_Apply_for_Job_step_defs {

    private MockMvc mockMvc;
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RenovationService renovationService;

    @Autowired
    private SessionValidator sessionValidator;

    private MvcResult result;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Before
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }


    @Given("I navigate to the job posting page")
    public void iAmOnTheJobPostingPage() throws Exception {
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.get(
                        "/renovation/"+cucumberTestContext.otherUser.getUid()+
                                "/job/"+cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId()
                ).with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }
    @When("I submit an application with a message longer than 150 characters")
    public void iSubmitAnApplicationWithAMessageLongerThan150Characters() throws Exception {
        cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.post(
                        "/job/"+cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId()+
                                "/application/"+cucumberTestContext.currentUser.getUid()
                ).param("messageApplication", "I want to help with this job!".repeat(150))
                        .with(csrf()))
                .andExpect(status().isOk())
                //.andExpect(status().isBadRequest())
                .andReturn();
    }

    @Then("I see an error message in Json {string}")
    public void iSeeAnErrorMessageInJson(String expectedMessage) throws Exception {

        String jsonResponse = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(jsonResponse);
        JsonNode errorsNode = root.path("errors").path("jobApplicationMessageError");
        String actualMessage = errorsNode.asText();
        Assertions.assertEquals(expectedMessage, actualMessage,
                "Expected error message does not match actual.");

    }
}
