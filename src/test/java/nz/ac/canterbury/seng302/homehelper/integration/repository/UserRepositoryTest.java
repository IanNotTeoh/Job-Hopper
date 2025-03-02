package nz.ac.canterbury.seng302.homehelper.integration.repository;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.LoginController;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
class UserRepositoryTest {

    // Injecting the dependencies of the following auto wired beans into this test file
    @Autowired
    private UserRepository userRepository;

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
        mockMvc = MockMvcBuilders.standaloneSetup(loginController, registerController).build();
    }

    @Test
    public void addUserThroughRegisterControllerTest() throws Exception{
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
//                .andExpect(model().attribute("displayFirstName", "John"))
//                .andExpect(model().attribute("displayLastName", "Smith"))
//                .andExpect(model().attribute("displayEmail", "johnsmith@gmail.com"))
//                .andExpect(model().attribute("displayPassword", "John1234@"))
//                .andExpect(model().attribute("errorMessage", "Invalid input"))
        ;
    }

}
