package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerDeleteIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Jane", "Doe", "janedoe@gmail.com", validUserPassword);

    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationService renovationService;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private RenovationRecordController renovationRecordController;
    private Long userId;

    @Autowired
    private RenovationControllerDeleteIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void resetRepository() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    private void saveUser() {
        UserProfile savedUser = userService.addUser(validUser);
        this.userId = savedUser.getUid();
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    public RenovationRecord saveRecords(UserProfile userProfile) {

        RenovationRecord record1 = new RenovationRecord("Record1", "A record", userProfile);
        Room room1    = new Room("room1",record1);
        Room room2 = new Room("room2",record1);
        Room room3 = new Room("room3",record1);
        List<Room> rooms = List.of(room1, room2, room3);

        record1.setRoomsList(rooms);

        renovationService.newRenovationRecord(record1);
        return record1;
    }

    @Test
    void DeleteRenovation_UserIsInvalid_LoginErrorShown() throws Exception {
        saveUser();
        mockMvc.perform(post("/renovation/2/delete/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("loggedInError"));
    }

    @Test
    void DeleteRenovation_UserIsValid_DeleteRenovation() throws Exception {
        saveUser();
        RenovationRecord userRecord = saveRecords(validUser);

        Assertions.assertNotNull(renovationService.getRenovationRecord("Record1", 1));
        MvcResult result = mockMvc.perform(post("/renovation/" + userId + "/delete/" + userRecord.getRenovationId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/redirect-all-renovations"))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("navRenovationRecords");
        Assertions.assertNull(modelRecords);
        Assertions.assertNull(renovationService.getRenovationRecord("Record1", 1));
    }
}
