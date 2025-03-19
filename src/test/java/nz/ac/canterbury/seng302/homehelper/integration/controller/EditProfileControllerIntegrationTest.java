package nz.ac.canterbury.seng302.homehelper.integration.controller;


import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import nz.ac.canterbury.seng302.homehelper.controller.EditProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;


@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class EditProfileControllerIntegrationTest {
    private MockMvc mockMvc;


    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "Jane_Doe@gmail.com", validUserPassword_1);


    private final String validUserPassword_2 = "Password123!1";
    private final UserProfile validUser_2 = new UserProfile("Jhon", "Doe", "Jhon_Doe@gmail.com", validUserPassword_2);

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private final AuthenticationManager authenticationManager;


    @Autowired
    private EditProfileController editProfileController;


    @Autowired
    public EditProfileControllerIntegrationTest(AuthenticationManager authenticationManager, EntityManager entityManager) {
        this.authenticationManager = authenticationManager;
    }


    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }


    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(editProfileController).build();
    }


    private void saveUser1() {
        userService.addUser(validUser_1, validUserPassword_1);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));
        SecurityContextHolder.getContext().setAuthentication(key);
    }


    private void saveUser2() {
        userService.addUser(validUser_2, validUserPassword_2);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_2.getEmail(),
                        validUserPassword_2));
        SecurityContextHolder.getContext().setAuthentication(key);
    }


    @Test
    public void EditButton_RedirectsEditUserProfile() throws Exception {
        saveUser1();
        mockMvc.perform(get("/profile/redirectEditProfile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile/1/editProfile"));
    }


    @Test
    void RegisterUser_PostInvalidNameAndEmail_RegisterFail() throws Exception {
        saveUser1();
        mockMvc.perform(get("/profile/1/editProfile"))
                .andExpect(status().isOk())
                .andExpect(view().name("editProfile.html"))
                .andExpect(model().attribute("firstName", validUser_1.getFirstName()))
                .andExpect(model().attribute("lastName", validUser_1.getLastName()))
                .andExpect(model().attribute("email", validUser_1.getEmail()));
    }


    @Test
    public void EditProfilePage_NotLoggedInUser_ForwardToError() throws Exception {
        mockMvc.perform(get("/profile/1/editProfile"))
                .andExpect(status().isOk())
                .andExpect(view().name("forward:/error"))
                .andExpect(model().attribute("error", "User not logged in"));
    }


    @Test
    public void EditProfilePage_DifferentUser_ForwardToError() throws Exception {
        userRepository.deleteAll();
        saveUser1();
        SecurityContextHolder.clearContext();
        saveUser2();
        mockMvc.perform(get("/profile/1/editProfile"))
                .andExpect(status().isOk())
                .andExpect(view().name("forward:/error"))
                .andExpect(model().attribute("error", "Oops, you're not allowed to access this!"));
    }


    @Test
    public void AccessEditProfilePage_NoLogIn_ForwardToError() throws Exception {
        SecurityContextHolder.clearContext();


        mockMvc.perform(get("/profile/1/editProfile"))
                .andExpect(status().isOk())
                .andExpect(view().name("forward:/error"))
                .andExpect(model().attribute("error", "User not logged in"));
    }


    //    Oops, you're not allowed to access this!
    @Test
    public void AccessEditProfilePage_NotExistingID() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(get("/profile/343984903/editProfile"))
                .andExpect(status().isOk())
                .andExpect(view().name("forward:/error"))
                .andExpect(model().attribute("error", "Oops, you're not allowed to access this!"));
    }
}
