package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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

    @Autowired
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
                .andExpect(view().name("index.html"))
//                .andExpect(model().attributeExists("displayFirstName", "Jane"))
//                .andExpect(model().attributeExists("displayLastName","Doe"))
//                .andExpect(model().attributeExists("displayEmail","janedoe@gmail.com"))
//                .andExpect(model().attributeExists("displayPassword","Pa$$word1"))
//                .andExpect(model().attributeExists("displayRePassword","Pa$$word1"))
                .andExpect(model().attributeExists("errorMessage"));

        ArgumentCaptor<UserProfile> userProfileArgumentCaptor = ArgumentCaptor.forClass(UserProfile.class);
        Mockito.verify(userRepository).save(userProfileArgumentCaptor.capture());

        UserProfile capturedUserProfile = userProfileArgumentCaptor.getValue();
        Assertions.assertEquals("Jane", capturedUserProfile.getFirstName());
        Assertions.assertEquals("Doe", capturedUserProfile.getLastName());
        Assertions.assertEquals("janedoe@gmail.com", capturedUserProfile.getEmail());
        Assertions.assertTrue(passwordEncoder.matches("ThisIsATest123!", capturedUserProfile.getPassword()));
        Assertions.assertNotEquals("Pa$$w0rd", capturedUserProfile.getPassword());
        Assertions.assertNotNull(capturedUserProfile.getCreatedTimestamp());
    }
    // null fields
    // invalid email
    //invalid password
    // duplicate emails
    // empty
    // weak password
    // security without authentication

}
