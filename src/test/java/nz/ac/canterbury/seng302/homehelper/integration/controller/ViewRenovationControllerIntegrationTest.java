package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.ViewRenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ViewRenovationControllerIntegrationTest {

    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private SessionValidator sessionValidator;

    @Autowired
    private ViewRenovationRecordController viewRenovationRecordController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecordRepository recordRepository;

    private UserProfile validUser;
    private RenovationRecord renovationRecord;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(viewRenovationRecordController).build();
        validUser = userRepository.save(new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!"));
        renovationRecord = recordRepository.save(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));
    }

    @Test
    void testViewRecord_ValidUserAndRecord_ReturnsRecordPage() throws Exception {
        // make sure user is logged in and owns the record
        when(sessionValidator.isUserLoggedIn(validUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(validUser.getUid(), renovationRecord.getRenovationId())).thenReturn(true);
        // blue sky scenario
        mockMvc.perform(get("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRecord"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("userId", validUser.getUid().intValue()));
    }

    @Test
    public void testViewRecord_UserNotLoggedIn_RedirectToLoginPage() throws Exception {
        // make sure user is logged out
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(false);
        // Expect redirect to error page
        mockMvc.perform(get("/renovation/1/view/1"))
                .andExpect(redirectedUrl("/login"));
    }
}