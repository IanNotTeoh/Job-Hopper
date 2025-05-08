package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.UserAuthenticationController;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class UserAuthenticationControllerRegisterIntegrationTest {
    @Autowired
    private UserAuthenticationController userAuthenticationController;

    private MockMvc mockMvc;

    @Autowired
    private TempUserService tempUserService;

    @Autowired
    private UserValidator userValidator;

    @Autowired
    private TempUserRepository tempUserRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    @PostConstruct // Set up MockMvc manually
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userAuthenticationController).build();
    }

    @AfterEach
    void resetRepository() {
        tempUserRepository.deleteAll();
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
                .andExpect(view().name("redirect:/sign-up-code"));

        TempUser newlyAddedTempUser = tempUserService.getTempUserByEmail("janedoe@gmail.com");
        Assertions.assertNotNull(newlyAddedTempUser);
        Assertions.assertEquals("Jane", newlyAddedTempUser.getFirstName());
        Assertions.assertEquals("Doe", newlyAddedTempUser.getLastName());
        Assertions.assertEquals("janedoe@gmail.com", newlyAddedTempUser.getEmail());
        Assertions.assertNotNull(newlyAddedTempUser.getPassword());
        Assertions.assertNotEquals("Pa$$w0rd", newlyAddedTempUser.getPassword());
        Assertions.assertNotNull(newlyAddedTempUser.getCreatedTimestamp());
    }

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
                .andExpect(view().name("register.html"));
        Assertions.assertTrue(tempUserRepository.findAll().isEmpty());
    }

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
                .andExpect(model().attribute(EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT))
                .andExpect(view().name("register.html"));
    }

    @Test
    void RegisterUser_PostDuplicateEmail_RegisterFail() throws Exception {
        TempUser user1 = new TempUser("janice", "doe", "janicedoe@gmail.com", "Pa$$word1");
        userValidator.validateUser(user1, user1.getPassword());
        tempUserService.addTempUser(user1);

        mockMvc.perform(post("/register")
                        .param("firstName", "Jock")
                        .param("lastName", "Bro")
                        .param("email", "janicedoe@gmail.com")
                        .param("password", "Pa$$word1")
                        .param("rePassword", "Pa$$word1")
                        .param("errorMessage", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute(EMAIL_ERROR_ATTRIBUTE, PREEXISTING_EMAIL))
                .andExpect(view().name("register.html"));
    }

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
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, INVALID_PASSWORD_FORMAT))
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
                .andExpect(model().attribute(LASTNAME_ERROR_ATTRIBUTE, INVALID_LASTNAME_FORMAT))
                .andExpect(view().name("register.html"));
    }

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
                .andExpect(model().attribute(FIRSTNAME_ERROR_ATTRIBUTE, INVALID_FIRSTNAME_LENGTH))
                .andExpect(view().name("register.html"));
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
                .andExpect(model().attribute(FIRSTNAME_ERROR_ATTRIBUTE, FIRSTNAME_EMPTY))
                .andExpect(view().name("register.html"));
    }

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
                .andExpect(model().attribute(FIRSTNAME_ERROR_ATTRIBUTE, INVALID_FIRSTNAME_FORMAT))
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
                .andExpect(model().attribute(REPASSWORD_ERROR_ATTRIBUTE, PASSWORD_MISMATCH))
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
                .andExpect(model().attribute(FIRSTNAME_ERROR_ATTRIBUTE, INVALID_FIRSTNAME_FORMAT))
                .andExpect(model().attribute(EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT))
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
                .andExpect(model().attribute(FIRSTNAME_ERROR_ATTRIBUTE, INVALID_FIRSTNAME_FORMAT))
                .andExpect(model().attribute(EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, INVALID_PASSWORD_FORMAT))
                .andExpect(view().name("register.html"));
    }

    @Test
    void RegisterUser_UserHasValidLocation_LocationIsAdded() throws Exception {
        mockMvc.perform(post("/register")
                        .param("firstName", "Janice")
                        .param("lastName", "Dope")
                        .param("email", "janice@gmail.com")
                        .param("password", "Password123!")
                        .param("rePassword", "Password123!")
                        .param("streetAddress", "5 Greyrat Street")
                        .param("suburb", "Asura")
                        .param("city", "Ranoa City")
                        .param("postcode", "1011")
                        .param("country", "Six Faced World"))
                .andExpect(status().is(302))
                .andExpect(view().name("redirect:/sign-up-code"));
        TempUser tempUser = tempUserService.getTempUserWithLocation(tempUserService.getTempUserByEmail("janice@gmail.com").getUniqueCode());
        Location location = tempUser.getLocation();
        Assertions.assertEquals("Ranoa City", location.getCity());
        Assertions.assertEquals("5 Greyrat Street", location.getStreetAddress());
        Assertions.assertEquals("Asura", location.getSuburb());
        Assertions.assertEquals("1011", location.getPostcode());
        Assertions.assertEquals("Six Faced World", location.getCountry());
    }
}
