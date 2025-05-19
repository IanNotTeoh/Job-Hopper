package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@SpringBootTest
public class u12_delete_record_step_defs {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private RenovationService renovationService;
    @MockBean
    private SendEmailService sendEmailService = Mockito.mock(SendEmailService.class);
    @Autowired
    private LocationService locationService;
    private Model model;
    private UserProfile savedUser;
    private RenovationRecord savedRecord;
    private MvcResult result;

    @Given("I am logged in with email {string} and password {string}")
    public void loggedInWithEmailAndPassword(String email, String password) {
        UserProfile validUser = new UserProfile("John", "Cucumber", email, password);
        savedUser = userService.addUser(validUser);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(email, password));
    }

    @Given("My account has at least one renovation record")
    public void accountHasAtLeastOneRecord() {
        RenovationRecord validRecord = new RenovationRecord("My Record", "My Test Record", savedUser);
        savedRecord = renovationService.newRenovationRecord(validRecord);
    }

    @Given("I see a confirmation prompt asking \\'Are you sure you want to delete this renovation record?\\'")
    public void renovationRecordDeletionPromptOnScreen() throws Exception {
        ModelAndView modelAndView = mockMvc.perform(get("/renovation/all/" + savedUser.getUid(), model))
                .andExpect(view().name("allRenovations.html"))
                .andReturn().getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("navRenovationRecords");
        Assertions.assertTrue(modelRecords.contains(savedRecord));
    }

    @When("I click the \\'Delete\\' button")
    public void renovationRecordDeletionPromptDeleteButtonClicked() throws Exception {
        result = mockMvc.perform(post("/renovation/" + savedUser.getUid() + "/delete/" + savedRecord.getRenovationId()))
                .andReturn();
    }

    @Then("The renovation record is permanently deleted")
    public void renovationRecordIsPermanentlyDeleted() {
        Assertions.assertNull(renovationService.getRenovationRecord("My Record", savedUser.getUid().intValue()));
    }

    @And("I am redirected back to the \\'My Renovations\\' page")
    public void redirectedToViewAllRenovationsPage() {
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Assertions.assertEquals("redirect:/redirect-all-renovations", modelAndView.getViewName());
    }

    @When("I click the \\'Cancel\\' button")
    public void renovationRecordDeletionPromptCancelButtonClicked() {
        //No backend relevance
    }

    @Then("The renovation record is not deleted")
    public void renovationRecordIsNotDeleted() {
        Assertions.assertNotNull(renovationService.getRenovationRecord("My Record", savedUser.getUid().intValue()));
    }

    @Then("The deleted renovation record is no longer visible in the list of renovation records")
    public void deletedRenovationRecordNotPresentOnViewAllRenovationsPage() {
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("navRenovationRecords");
        Assertions.assertFalse(modelRecords.contains(savedRecord));
    }
}
