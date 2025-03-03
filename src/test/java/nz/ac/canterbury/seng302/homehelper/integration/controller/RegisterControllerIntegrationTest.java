package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.apache.el.parser.AstSetData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class RegisterControllerIntegrationTest {
    @Autowired
    private RegisterController registerController;

    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @MockBean
    private UserRepository userRepository;

    @PostConstruct // Set up MockMvc manually
    public void setup() {mockMvc = MockMvcBuilders.standaloneSetup(registerController).build();}

    @Test
    void testGetRegisterPage() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register.html"))
                .andExpect(model().attributeExists("displayFirstName"))
                .andExpect(model().attributeExists("displayLastName"))
                .andExpect(model().attributeExists("displayEmail"))
                .andExpect(model().attributeExists("displayPassword"))
                .andExpect(model().attributeExists("displayRePassword"))
                .andExpect(model().attributeDoesNotExist("errorMessage"));
    }

    @Test
    void testPostRegisterSuccess() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Jane")
                        .param("lastName", "Doe")
                        .param("email", "janedoe@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                //TODO: update to relevant page once userprofile merged
                .andExpect(view().name("redirect:/redirectToUserProfile"));
//                .andExpect(model().attributeExists("displayFirstName", "Jane"))
//                .andExpect(model().attributeExists("displayLastName","Doe"))
//                .andExpect(model().attributeExists("displayEmail","janedoe@gmail.com"))
//                .andExpect(model().attributeExists("displayPassword","Pa$$word1"))
//                .andExpect(model().attributeExists("displayRePassword","Pa$$word1"))
//                .andExpect(model().attributeExists("errorMessage"));

//        ArgumentCaptor<UserProfile> userProfileArgumentCaptor = ArgumentCaptor.forClass(UserProfile.class);
//        Mockito.verify(userRepository).save(userProfileArgumentCaptor.capture());

        Optional<UserProfile> userProfileCaptor = userRepository.findByEmail("janedoe@gmail.com");
        Assertions.assertNotNull(userProfileCaptor);
        UserProfile capturedUserProfile = userProfileCaptor.get();

        Assertions.assertEquals("Jane", capturedUserProfile.getFirstName());
        Assertions.assertEquals("Doe", capturedUserProfile.getLastName());
        Assertions.assertEquals("janedoe@gmail.com", capturedUserProfile.getEmail());
        Assertions.assertNotNull(capturedUserProfile.getPassword());
        Assertions.assertNotEquals("Pa$$w0rd", capturedUserProfile.getPassword());
        Assertions.assertNotNull(capturedUserProfile.getCreatedTimestamp());
    }
    //null fields
    @Test
    void postNullUserTest() throws Exception {
        mockMvc.perform(post("/register")
                .param("firstName", "")
                .param("lastName", "")
                .param("email", "")
                .param("password", "")
                .param("rePassword", "")
                .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(view().name("register.html"));
        Assertions.assertTrue(userRepository.findAll().isEmpty());
    }

    // invalid entry returns correct error message
    @Test
    void postInvalidEmailTest() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Jane")
                        .param("lastName", "")
                        .param("email", "janedoe.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage","Invalid input: Email address must be in the form `jane@doe.nz`"))
                .andExpect(view().name("register.html"));
    }
    // duplicate emails
    @Test
    void postDuplicateEmailTest() throws Exception {
        UserProfile user1 = new UserProfile("janice", "doe", "janicedoe@gmail.com", "janespic","Pa$$word1");
        userService.addUser(user1);

        mockMvc.perform(post("/register")
                        .param("firstName", "Jock")
                        .param("lastName", "Bro")
                        .param("email", "janicedoe@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage","Invalid input: This email address is already in use."))
                .andExpect(view().name("register.html"));
    }
    // weak password
    // invalid last name
    // long last name
    // empty first name
    //invalid first name
    // long first name
    // passwords dont match


}
