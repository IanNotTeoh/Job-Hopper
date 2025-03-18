package nz.ac.canterbury.seng302.homehelper.integration.controller;


import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.controller.EditProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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


    @Autowired
    private UserService userService;


    @Autowired
    private UserRepository userRepository;


    @Autowired
    private final AuthenticationManager authenticationManager;


    @Autowired
    private EditProfileController editProfileController;


    @Autowired
    public EditProfileControllerIntegrationTest(AuthenticationManager authenticationManager) {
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
        userService.addUser(validUser_1);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));
        SecurityContextHolder.getContext().setAuthentication(key);
    }


    private void saveUser2() {
        userService.addUser(validUser_2);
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
    void ViewEditProfilePage_UserIDValidAndLoggedIn_UserInfoPrepopulatedCorrectly() throws Exception {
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

    @Test
    public void SubmitEditedEmail_UserIsLoggedIn_UserEmailIsChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(post("/profile/1/editProfile")
                .param("firstName", "IanWasHere")
                .param("lastName", "Teo")
                .param("email", "ianteo@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/redirectToUserProfile"));
        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertEquals(user.getFirstName(), "IanWasHere");
        Assertions.assertEquals(user.getLastName(), "Teo");
        Assertions.assertEquals(user.getEmail(), "ianteo@gmail.com");
    }

    @Test
    public void SubmitEditedEmail_EmailIsInvalid_ErrorMessageShownAndUserDetailsNotUpdatedInDB() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(post("/profile/1/editProfile")
                        .param("email", "I PLAN TO TAKEOVER THE WORLD"))
                .andExpect(status().isOk())
                .andExpect(view().name("editProfile.html"))
                .andExpect(model().attribute("errorMessage", "Invalid input: Email address must be in the form `jane@doe.nz`"));
        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertEquals(user.getFirstName(), validUser_1.getFirstName());
        Assertions.assertEquals(user.getLastName(), validUser_1.getLastName());
        Assertions.assertEquals(user.getEmail(), validUser_1.getEmail());
    }


    @Test
    public void AccessEditProfilePage_ValidFirstName_UserRepositoryUpdates_RedirectToProfilePage() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(post("/profile/1/editProfile")
                        .param("firstName", "Jay")
                        .param("lastName", "Doe")
                        .param("email", "Jane_Doe@gmail.com"))
                .andExpect(view().name("redirect:/redirectToUserProfile"));
        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertEquals(user.getFirstName(), "Jay");
    }

    @Test
    public void AccessEditProfilePage_ValidLastName_UserRepositoryUpdates_RedirectToProfilePage() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(post("/profile/1/editProfile")
                        .param("firstName", "Jane")
                        .param("lastName", "Yeeeeeee")
                        .param("email", "Jane_Doe@gmail.com"))
                .andExpect(view().name("redirect:/redirectToUserProfile"));
        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertEquals(user.getLastName(), "Yeeeeeee");
    }

    @Test
    public void AccessEditProfilePage_InvalidLastName_UserRepositoryNoUpdate_RedirectToProfilePage() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(post("/profile/1/editProfile")
                        .param("firstName", "Jane")
                        .param("lastName", "1234")
                        .param("email", "Jane_Doe@gmail.com"))
                .andExpect(view().name("editProfile.html"));
        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertEquals(user.getLastName(), "Doe");
    }

    @Test
    public void AccessEditProfilePage_InvalidFirstName_UserRepositoryNoUpdate_RedirectToProfilePage() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(post("/profile/1/editProfile")
                        .param("firstName", "1234")
                        .param("lastName", "Doe")
                        .param("email", "Jane_Doe@gmail.com"))
                .andExpect(view().name("editProfile.html"));
        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertEquals(user.getFirstName(), "Jane");
    }
}