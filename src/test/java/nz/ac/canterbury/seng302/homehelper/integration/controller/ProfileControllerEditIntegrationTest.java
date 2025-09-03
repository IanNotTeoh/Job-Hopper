package nz.ac.canterbury.seng302.homehelper.integration.controller;


import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.ProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.EMAIL_ERROR_ATTRIBUTE;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_EMAIL_FORMAT;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ProfileControllerEditIntegrationTest {
    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "janedoe@gmail.com", "testImage.jpg", validUserPassword_1, 50L);
    private final String validUserPassword_2 = "Password123!1";
    private final UserProfile validUser_2 = new UserProfile("Jhon", "Doe", "johndoe@gmail.com", "testImage.jpg", validUserPassword_2, 50L);
    private final MockMultipartFile file = new MockMultipartFile("image", "testImage.jpg", "image/jpeg", "testImagecontent".getBytes());
    private final MockMultipartFile nullFile = null;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProfileController profileController;
    @Autowired
    private LocationService locationService;

    @BeforeEach
    void setup() {
        SecurityContextHolder.clearContext();
    }

    private UserProfile saveUser1() {
        validUser_1.grantAuthority("ROLE_USER");
        UserProfile user = userService.addUser(validUser_1);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));

        SecurityContextHolder.getContext().setAuthentication(key);
        return user;
    }

    private UserProfile saveUser2() {
        validUser_2.grantAuthority("ROLE_USER");
        UserProfile user = userService.addUser(validUser_2);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_2.getEmail(),
                        validUserPassword_2));
        SecurityContextHolder.getContext().setAuthentication(key);
        return user;
    }

    @Test
    void EditButton_RedirectsEditUserProfile() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(get("/profile/redirect-edit-profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile/" + user.getUid() + "/edit-profile"));
    }


    @Test
    void ViewEditProfilePage_UserIDValidAndLoggedIn_UserInfoPrepopulatedCorrectly() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(get("/profile/" + user.getUid() + "/edit-profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("editProfile.html"))
                .andExpect(model().attribute("firstName", validUser_1.getFirstName()))
                .andExpect(model().attribute("lastName", validUser_1.getLastName()))
                .andExpect(model().attribute("email", validUser_1.getEmail()));
    }


    @Test
    public void EditProfilePage_NotLoggedInUser_ForwardToError() throws Exception {
        MvcResult result = mockMvc.perform(get("/profile/1/edit-profile"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        Assertions.assertTrue(redirectedUrl != null && redirectedUrl.endsWith("/login"));
    }

    @Test
    public void EditProfilePage_DifferentUser_ForwardToError() throws Exception {
        userRepository.deleteAll();
        saveUser1();
        SecurityContextHolder.clearContext();
        saveUser2();
        mockMvc.perform(get("/profile/1/edit-profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    public void AccessEditProfilePage_NoLogIn_ForwardToError() throws Exception {
        MvcResult result = mockMvc.perform(get("/profile/1/edit-profile"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        Assertions.assertTrue(redirectedUrl != null && redirectedUrl.endsWith("/login"));
    }

    @Test
    public void AccessEditProfilePage_NotExistingID() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        mockMvc.perform(get("/profile/343984903/edit-profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    public void SubmitEditedEmail_UserIsLoggedIn_UserEmailIsChanged() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(multipart("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "IanWasHere")
                        .param("lastName", "Teo")
                        .param("email", "ianteo@gmail.com")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/redirect-user-profile"));
        UserProfile updatedUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("IanWasHere", updatedUser.getFirstName());
        Assertions.assertEquals("Teo", updatedUser.getLastName());
        Assertions.assertEquals("ianteo@gmail.com", updatedUser.getEmail());
    }

    @Test
    public void SubmitEditedEmail_EmailIsInvalid_ErrorMessageShownAndUserDetailsNotUpdatedInDB() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "Potato")
                        .param("email", "I PLAN TO TAKEOVER THE WORLD")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("editProfile.html"))
                .andExpect(model().attribute(EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT));

        UserProfile existingUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals(existingUser.getFirstName(), validUser_1.getFirstName());
        Assertions.assertEquals(existingUser.getLastName(), validUser_1.getLastName());
        Assertions.assertEquals(existingUser.getEmail(), validUser_1.getEmail());
    }


    @Test
    public void AccessEditProfilePage_ValidFirstName_UserRepositoryUpdates_RedirectToProfilePage() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "Jay")
                        .param("lastName", "Doe")
                        .param("email", "janedoe@gmail.com")
                        .with(csrf()))
                .andExpect(view().name("redirect:/redirect-user-profile"));
        UserProfile updatedUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("Jay", updatedUser.getFirstName());
    }

    @Test
    public void AccessEditProfilePage_ValidLastName_UserRepositoryUpdates_RedirectToProfilePage() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "Jane")
                        .param("lastName", "Yeeeeeee")
                        .param("email", "janedoe@gmail.com")
                        .with(csrf()))
                .andExpect(view().name("redirect:/redirect-user-profile"));
        UserProfile updatedUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("Yeeeeeee", updatedUser.getLastName());
    }

    @Test
    public void AccessEditProfilePage_InvalidLastName_UserRepositoryNoUpdate_RedirectToProfilePage() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "Jane")
                        .param("lastName", "1234")
                        .param("email", "janedoe@gmail.com")
                        .with(csrf()))
                .andExpect(view().name("editProfile.html"));
        UserProfile existingUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("Doe", existingUser.getLastName());
    }

    @Test
    public void AccessEditProfilePage_InvalidFirstName_UserRepositoryNoUpdate_RedirectToProfilePage() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "1234")
                        .param("lastName", "Doe")
                        .param("email", "janedoe@gmail.com")
                        .with(csrf()))
                .andExpect(view().name(("editProfile.html")));
        UserProfile existingUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("Jane", existingUser.getFirstName());
    }

    @Test
    public void EditUser_UploadProfilePicOnly_SuccessRedirection() throws Exception {
        UserProfile user = saveUser1();

        mockMvc.perform(multipart("/profile/" + user.getUid() + "/edit-profile")
                        .file(file)
                        .param("firstName", "Jane")
                        .param("lastName", "Doe")
                        .param("email", "jane@doe@gmail.com")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("editProfile.html"));

        UserProfile updatedUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("Jane", updatedUser.getFirstName());
        Assertions.assertEquals("Doe", updatedUser.getLastName());
        Assertions.assertTrue(updatedUser.getProfilePicFilePath().contains("testImage.jpg"));
        Files.deleteIfExists(Path.of(updatedUser.getProfilePicFilePath()));
    }

    @Test
    public void EditUser_InvalidUploadProfilePic_SuccessRedirection() {
        UserProfile user = saveUser1();
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            mockMvc.perform(multipart("/profile/" + user.getUid() + "/edit-profile")
                            .file(nullFile)
                            .param("firstName", "Jane")
                            .param("lastName", "Doe")
                            .param("email", "jane@doe@gmail.com")
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(view().name("editProfile.html"));
        });
        UserProfile existingUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("Jane", existingUser.getFirstName());
        Assertions.assertEquals("Doe", existingUser.getLastName());
        Assertions.assertTrue(existingUser.getProfilePicFilePath().contains("testImage.jpg"));
    }

    @Test
    public void SubmitEditedEmailWithFile_UserIsLoggedIn_UserEmailIsChanged() throws Exception {
        UserProfile user = saveUser1();

        mockMvc.perform(multipart("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "IanWasHere")
                        .param("lastName", "Teo")
                        .param("email", "ianteo@gmail.com")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/redirect-user-profile"));

        UserProfile updatedUser = userService.getUserById(user.getUid()).get();
        Assertions.assertEquals("IanWasHere", updatedUser.getFirstName());
        Assertions.assertEquals("Teo", updatedUser.getLastName());
        Assertions.assertEquals("ianteo@gmail.com", updatedUser.getEmail());
    }

    @Test
    void SubmitEditedLocation_UserIsLoggedIn_UserLocationIsAdded() throws Exception {
        UserProfile user = saveUser1();
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "IanWasHere")
                        .param("lastName", "Teo")
                        .param("email", "ianteo@gmail.com")
                        .param("streetAddress", "testAddress")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/redirect-user-profile"));
        UserProfile updatedUser = userService.getUserByEmail("ianteo@gmail.com").orElse(null);
        Assertions.assertNotNull(updatedUser);
        Location location = updatedUser.getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testAddress", location.getStreetAddress());
        Assertions.assertEquals("testSuburb", location.getSuburb());
        Assertions.assertEquals("testPostcode", location.getPostcode());
        Assertions.assertEquals("testCountry", location.getCountry());
    }

    @Test
    void SubmitEditedLocation_UserIsLoggedIn_UserLocationIsChanged() throws Exception {
        UserProfile user = saveUser1();
        Location location = new Location("streetAddress", "suburb", "city", "postcode", "country");
        user.setLocation(location);
        userService.updateUser(user);
        mockMvc.perform(post("/profile/" + user.getUid() + "/edit-profile")
                        .param("firstName", "IanWasHere")
                        .param("lastName", "Teo")
                        .param("email", "ianteo@gmail.com")
                        .param("streetAddress", "testAddress")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/redirect-user-profile"));
        UserProfile updatedUser = userService.getUserByEmail("ianteo@gmail.com").orElse(null);
        Assertions.assertNotNull(updatedUser);
        Location locationGet = updatedUser.getLocation();
        Assertions.assertEquals("testCity", locationGet.getCity());
        Assertions.assertEquals("testAddress", locationGet.getStreetAddress());
        Assertions.assertEquals("testSuburb", locationGet.getSuburb());
        Assertions.assertEquals("testPostcode", locationGet.getPostcode());
        Assertions.assertEquals("testCountry", locationGet.getCountry());
    }
}
