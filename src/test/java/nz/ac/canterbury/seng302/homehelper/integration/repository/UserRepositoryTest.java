package nz.ac.canterbury.seng302.homehelper.integration.repository;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.configuration.SecurityConfiguration;
import nz.ac.canterbury.seng302.homehelper.controller.LoginController;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
class UserRepositoryTest {

    // Injecting the dependencies of the following auto wired beans into this test file
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LoginController loginController;

    @Autowired
    private RegisterController registerController;

    private MockMvc mockMvc;

    // Stage after Spring's dependencies have been injected but before any testing
    /* Note: MockMvc is not a Spring bean (a bean injects the dependencies of said bean into a file) so it has
             to be manually set up after Spring hence its @PostConstruct annotation.*/
    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(registerController).build();
    }

    @AfterEach
    void resetRepository() {
        userRepository.deleteAll();
    }

    @Test
    public void addUserThroughRegisterControllerTest() throws Exception{
        mockMvc.perform(get("/register")
                        .param("displayFirstName", "John")
                        .param("displayLastName", "Smith")
                        .param("displayEmail", "johnsmith@gmail.com")
                        .param("displayPassword", "John1234@")
                        .param("errorMessage", "Invalid input"))
                .andExpect(status().isOk())
                .andExpect(view().name("register.html"))
                .andExpect(model().attribute("displayFirstName", "John"))
                .andExpect(model().attribute("displayLastName", "Smith"))
                .andExpect(model().attribute("displayEmail", "johnsmith@gmail.com"))
                .andExpect(model().attribute("displayPassword", "John1234@"))
                .andExpect(model().attribute("errorMessage", "Invalid input"));
    }

    @Test
    public void inputsAddedToUserRepositoryTest() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "John")
                        .param("lastName", "Smith")
                        .param("email", "johnsmith@gmail.com")
                        .param("password", "John1234@")
                        .param("rePassword", "John1234@")
                        .param("errorMessage", "Invalid input"))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/redirectToUserProfile"));

        // Check the data in the repository.
        List<UserProfile> users = userRepository.findAll();
        assertEquals(1, users.size());
        assertEquals("John", users.get(0).getFirstName());
        assertEquals("Smith", users.get(0).getLastName());
        assertEquals("johnsmith@gmail.com", users.get(0).getEmail());

        // Password in repository checks. Note: could not do direct password value comparison due to encryption
        assertNotNull(users.get(0).getPassword()); // Ensure password is not null
        assertFalse(users.get(0).getPassword().isEmpty()); // Ensure password is not empty
        assertNotEquals("John1234@", users.get(0).getPassword()); // Ensure password is encrypted
    }
}
