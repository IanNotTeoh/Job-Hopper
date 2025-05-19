package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.Model;


@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@SpringBootTest
public class u13_add_task_to_record_step_defs {
//    @Autowired
//    private MockMvc mockMvc;
//    private UserService userService;
//    @Autowired
//    private RenovationService renovationService;
//    @MockBean
//    private SendEmailService sendEmailService = Mockito.mock(SendEmailService.class);
//    @Autowired
//    private LocationService locationService;
//    private Model model;
//    private UserProfile savedUser;
    private RenovationRecord savedRecord;

}
