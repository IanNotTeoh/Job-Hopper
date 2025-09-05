package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U12_delete_record_step_defs {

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

    @Autowired
    private CucumberTestContext cucumberTestContext;

    private Model model;
    private UserProfile savedUser;
    private RenovationRecord savedRecord;
    private MvcResult result;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Before
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @Given("I am logged in with email {string} and password {string} on an account with at least one renovation record")
    public void loggedInWithEmailAndPassword(String email, String password) {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
        UserProfile validUser = new UserProfile("John", "Cucumber", email, password, BigDecimal.valueOf(50));
        savedUser = userService.addUser(validUser);
        SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password)));

        RenovationRecord validRecord = new RenovationRecord("My Record", "My Test Record", savedUser);
        savedRecord = renovationService.newRenovationRecord(validRecord);
    }

    @Given("I see a confirmation prompt asking Are you sure you want to delete this renovation record?")
    public void renovationRecordDeletionPromptOnScreen() throws Exception {
        result = cucumberTestContext.mockMvc.perform(get("/renovation/all/" + savedUser.getUid(), model)
                        .with(csrf()))
                .andExpect(view().name("allRenovations"))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> recordPage = (Page<RenovationRecord>) modelAndView.getModel().get("renovationRecords");
        List<RenovationRecord> modelRecords = recordPage.getContent();
        Assertions.assertTrue(modelRecords.stream().anyMatch(rec ->
                rec.getRenovationId().equals(savedRecord.getRenovationId())));
    }

    @When("I click the Delete button")
    public void renovationRecordDeletionPromptDeleteButtonClicked() throws Exception {
        result = cucumberTestContext.mockMvc.perform(post("/renovation/" + savedUser.getUid() + "/delete/" + savedRecord.getRenovationId()))
                .andReturn();
    }

    @Then("The renovation record is permanently deleted")
    public void renovationRecordIsPermanentlyDeleted() {
        Assertions.assertNull(renovationService.getRenovationRecordByNameAndId("My Record", savedUser.getUid().intValue()));
    }

    @And("I am redirected back to the My Renovations page")
    public void redirectedToViewAllRenovationsPage() {
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Assertions.assertEquals("redirect:/redirect-all-renovations", modelAndView.getViewName());
    }

    @And("I am returned back to the My Renovations page")
    public void returnedToViewAllRenovationsPage() {
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Assertions.assertEquals("allRenovations", modelAndView.getViewName());
    }

    @When("I click the Cancel button")
    public void renovationRecordDeletionPromptCancelButtonClicked() {
        //No backend relevance
    }

    @Then("The renovation record is not deleted")
    public void renovationRecordIsNotDeleted() {
        Assertions.assertNotNull(renovationService.getRenovationRecordByNameAndId("My Record", savedUser.getUid().intValue()));
    }

    @Given("The renovation record has been permanently deleted")
    public void renovationRecordAlreadyPermanentlyDeleted() throws Exception {
        result = cucumberTestContext.mockMvc.perform(post("/renovation/" + savedUser.getUid() + "/delete/" + savedRecord.getRenovationId()))
                .andReturn();
        Assertions.assertNull(renovationService.getRenovationRecordByNameAndId("My Record", savedUser.getUid().intValue()));
    }

    @Then("The deleted renovation record is no longer visible in the list of renovation records")
    public void deletedRenovationRecordNotPresentOnViewAllRenovationsPage() {
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> recordPage = (Page<RenovationRecord>) modelAndView.getModel().get("renovationRecords");
        Assertions.assertNull(recordPage);
    }
}
