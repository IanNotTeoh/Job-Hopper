package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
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
public class RenovationRecordControllerSearchPaginateTest {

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
    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
    }

    private void populateRecords() {
        for (int i = 1; i <= 25; i++) {
            RenovationRecord record = new RenovationRecord();
            record.setName("Test Record " + i);
            renovationRepository.save(record);
        }
    }
    @Test
    public void displaySearchResults_EmptySearch_ShowResults() throws Exception {
        userRepository.save(validUser);
        populateRecords();

        mockMvc.perform(get("/renovation/search/" + validUser.getUid())
                        .param("pageNo", "1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("userId", validUser.getUid().intValue()))
                .andExpect(model().attribute("searchString", ""))
                .andExpect(model().attribute("hasRenovations",true));
    }

    @Test
    public void displaySearchWithPagination_EnterSearch_ShowResultsPaginated() throws Exception {
        userRepository.save(validUser);
        populateRecords();

        mockMvc.perform(get("/renovation/search/"+validUser.getUid())
                        .param("pageNo", "4")
                        .param("pageSize", "6")
                        .param("searchString", "Record"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 4))
                .andExpect(model().attribute("searchString", "Record"))
                .andExpect(model().attribute("hasRenovations",true));
    }

    @Test
    public void displaySearchWithPagination_EnterNoMatchSearch_ShowNoResultsPaginated() throws Exception {
        userRepository.save(validUser);
        populateRecords();

        mockMvc.perform(get("/renovation/search/"+validUser.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6")
                        .param("searchString", "StringThatd0esn!Mat8chAnyth1ng"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 0))
                .andExpect(model().attribute("searchString", "StringThatd0esn!Mat8chAnyth1ng"))
                .andExpect(model().attribute("hasRenovations",false));
    }

    @Test
    public void testPagination_PageOutOfRange_NotFoundPage() throws Exception {
        userRepository.save(validUser);
        populateRecords();

        mockMvc.perform(get("/renovation/search/" + validUser.getUid())
                        .param("pageNo", "10")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }

    @Test
    public void testPagination_InvalidNegativePage_NotFoundPage() throws Exception {
        userRepository.save(validUser);
        populateRecords();

        mockMvc.perform(get("/renovation/search/" + validUser.getUid())
                        .param("pageNo", "-1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound")); // Default/fallback or handled as first page
    }

    @Test
    public void testPagination_ZeroResults_showNoResults() throws Exception {
        userRepository.save(validUser);

        mockMvc.perform(get("/renovation/search/" + validUser.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attribute("hasRenovations", false))
                .andExpect(model().attributeExists("renovationRecords"));
    }
}
