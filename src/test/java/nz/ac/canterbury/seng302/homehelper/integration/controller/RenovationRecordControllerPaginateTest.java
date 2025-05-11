package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationRecordControllerPaginateTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);

    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RenovationRepository renovationRepository;

    @BeforeEach
    void resetRepository() {
        renovationRepository.deleteAll();
    }
    @PostConstruct // Set up MockMvc manually
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
    }

    @Test
    public void testPagination() throws Exception {
        userRepository.save(validUser);
        for (int i = 1; i <= 25; i++) {
            RenovationRecord record = new RenovationRecord();
            record.setName("Test Record " + i);
            renovationRepository.save(record);
        }

        mockMvc.perform(get("/renovation/search/"+validUser.getUid())
                .param("pageNo", "1")
                .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("userId", validUser.getUid().intValue()))
                .andExpect(model().attribute("searchString", ""));

        mockMvc.perform(get("/renovation/search/"+validUser.getUid())
                        .param("pageNo", "4")
                        .param("pageSize", "6")
                .param("searchString", "room"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 4))
                .andExpect(model().attribute("searchString", "room"));

    }
}
