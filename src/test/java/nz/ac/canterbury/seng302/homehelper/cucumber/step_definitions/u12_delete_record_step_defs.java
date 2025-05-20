package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@CucumberContextConfiguration
@SpringBootTest
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class u12_delete_record_step_defs {
    Logger logger = LoggerFactory.getLogger(u12_delete_record_step_defs.class);
    @MockBean
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private RenovationService renovationService;

    @MockBean
    private SessionValidator sessionValidator;

    private Model model;
    private UserProfile savedUser;
    private RenovationRecord savedRecord;
    private MvcResult result;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Before
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @Given("I am logged in with email {string} and password {string} on an account with at least one renovation record")
    public void loggedInWithEmailAndPassword(String email, String password) {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
        UserProfile validUser = new UserProfile("John", "Cucumber", email, password);
        savedUser = userService.addUser(validUser);
        SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password)));

        RenovationRecord validRecord = new RenovationRecord("My Record", "My Test Record", savedUser);
        savedRecord = renovationService.newRenovationRecord(validRecord);
    }

//    @Given("My account has at least one renovation record")
//    public void accountHasAtLeastOneRecord() {
//        RenovationRecord validRecord = new RenovationRecord("My Record", "My Test Record", savedUser);
//        savedRecord = renovationService.newRenovationRecord(validRecord);
//        logger.info(savedRecord.getName());
//        logger.info(savedRecord.getUserProfile().getUid().toString());
//    }

    @Given("I see a confirmation prompt asking Are you sure you want to delete this renovation record?")
    public void renovationRecordDeletionPromptOnScreen() throws Exception {
        result = mockMvc.perform(get("/renovation/all/" + savedUser.getUid(), model)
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
        result = mockMvc.perform(post("/renovation/" + savedUser.getUid() + "/delete/" + savedRecord.getRenovationId()))
                .andReturn();
    }

    @Then("The renovation record is permanently deleted")
    public void renovationRecordIsPermanentlyDeleted() {
        Assertions.assertNull(renovationService.getRenovationRecord("My Record", savedUser.getUid().intValue()));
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
        Assertions.assertNotNull(renovationService.getRenovationRecord("My Record", savedUser.getUid().intValue()));
    }

    @Given("The renovation record has been permanently deleted")
    public void renovationRecordAlreadyPermanentlyDeleted() throws Exception {
        result = mockMvc.perform(post("/renovation/" + savedUser.getUid() + "/delete/" + savedRecord.getRenovationId()))
                .andReturn();
        Assertions.assertNull(renovationService.getRenovationRecord("My Record", savedUser.getUid().intValue()));
    }

    @Then("The deleted renovation record is no longer visible in the list of renovation records")
    public void deletedRenovationRecordNotPresentOnViewAllRenovationsPage() {
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> recordPage = (Page<RenovationRecord>) modelAndView.getModel().get("renovationRecords");
        Assertions.assertNull(recordPage);
    }
}
