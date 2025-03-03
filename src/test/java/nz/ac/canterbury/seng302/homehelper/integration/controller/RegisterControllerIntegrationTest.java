package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.apache.el.parser.AstSetData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs;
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

    @Autowired
    private UserRepository userRepository;

    @PostConstruct // Set up MockMvc manually
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(registerController).build();
    }

    @AfterEach
    void resetRepository() {
        userRepository.deleteAll();
    }

    @Test
    void RegisterUser_GetRegisterPage() throws Exception {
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
    void RegisterUser_PostValidUser_RegisterSuccess() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Jane")
                        .param("lastName", "Doe")
                        .param("email", "janedoe@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().is(302))
                .andExpect(view().name("redirect:/redirectToUserProfile"));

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
    void RegisterUser_PostNullUser_RegisterFail() throws Exception {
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
    void RegisterUser_PostInvalidEmail_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Jane")
                        .param("lastName", "")
                        .param("email", "janedoe.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: Email address must be in the form `jane@doe.nz`"))
                .andExpect(view().name("register.html"));
    }

    // duplicate emails
    @Test
    void RegisterUser_PostDuplicateEmail_RegisterFail() throws Exception {
        UserProfile user1 = new UserProfile("janice", "doe", "janicedoe@gmail.com", "janespic", "Pa$$word1");
        userService.addUser(user1, "Pa$$word1");

        mockMvc.perform(post("/register")
                        .param("firstName", "Jock")
                        .param("lastName", "Bro")
                        .param("email", "janicedoe@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: This email address is already in use."))
                .andExpect(view().name("register.html"));
    }

    // weak password
    @Test
    void RegisterUser_PostWeakPassword_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Janice")
                        .param("lastName", "Dope")
                        .param("email", "janicedope@gmail.com")
                        .param("password", "pass")
                        .param("rePassword", "pass")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character."))
                .andExpect(view().name("register.html"));
    }

    // invalid last name
    @Test
    void RegisterUser_PostInvalidLastName_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Janice")
                        .param("lastName", "D0pe123")
                        .param("email", "janicedope@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: Last name must only include letters, spaces, hyphens or apostrophes"))
                .andExpect(view().name("register.html"));
    }
        // long last name
    @Test
    void RegisterUser_PostLongFirstName_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJ" +
                                "JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJ" +
                                "JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJ")
                        .param("lastName", "")
                        .param("email", "janicedope@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: First name must be 64 characters long or less"))
                .andExpect(view().name("register.html"));
        // empty first name
    }
    @Test
    void RegisterUser_PostEmptyFirstName_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", " ")
                        .param("lastName", "")
                        .param("email", "janicedope@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: First name cannot be empty"))
                .andExpect(view().name("register.html"));
    }
        //invalid first name
        @Test
        void RegisterUser_PostInvalidFirstName_RegisterFail() throws Exception {
            mockMvc.perform(post("/register")
                            .param("firstName", "J@n1c3")
                            .param("lastName", "")
                            .param("email", "janicedope@gmail.com")
                            .param("password", "Pa$$word1")
                            .param("rePassword", "Pa$$word1")
                            .param("errorMessage", ""))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("errorMessage", "Invalid input: First name must only include letters, spaces, hyphens or apostrophes"))
                    .andExpect(view().name("register.html"));
    }
    @Test
    void RegisterUser_PostMisMatchPassword_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Janice")
                        .param("lastName", "Dope")
                        .param("email", "janicedope@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "P4ssw0rd")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: Passwords do not match"))
                .andExpect(view().name("register.html"));
    }

    @Test
    void RegisterUser_PostInvalidNameAndEmail_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "J4nice")
                        .param("lastName", "Dope")
                        .param("email", "janice@dope")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: First name must only include letters, spaces, hyphens or apostrophes<br>Email address must be in the form `jane@doe.nz`"))
                .andExpect(view().name("register.html"));
    }

    @Test
    void RegisterUser_PostInvalidEmailAndPassword_RegisterFail() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "J4nice")
                        .param("lastName", "Dope")
                        .param("email", "janice@dope")
                        .param("password", "Password")
                        .param("rePassword", "Password")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Invalid input: First name must only include letters, spaces, hyphens or apostrophes<br>Email address must be in the form `jane@doe.nz`<br>Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character."))
                .andExpect(view().name("register.html"));
    }

}
