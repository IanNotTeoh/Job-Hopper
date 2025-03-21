package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;

public class RegisterControllerTest {

    private RegisterController registerController;
    private UserService userServiceSpy;
    private UserValidator userValidatorSpy;
    private AuthenticationManager authenticationManagerMock;
    private Model model;
    private HttpServletRequest request;
    private HttpSession session;
    private SendEmailService sendEmailService;

    @BeforeEach
    public void setUp() {
        userServiceSpy = Mockito.mock(UserService.class);
        userValidatorSpy = Mockito.mock(UserValidator.class);
        authenticationManagerMock = Mockito.mock(AuthenticationManager.class);
        sendEmailService = Mockito.mock(SendEmailService.class);
        registerController = new RegisterController(userServiceSpy, userValidatorSpy, authenticationManagerMock, sendEmailService);
        request = Mockito.mock(HttpServletRequest.class);
        session = Mockito.mock(HttpSession.class);
        Mockito.when(request.getSession()).thenReturn(session);

        model = Mockito.mock(Model.class);
    }

    // Basic tests display values
    @Test
    void GetRegister_EmptyParamPassed_ParamAddedToModelAndRegisterReturned() {
        String viewEntries = registerController.getRegister("", "", "", "", "", null, model);

        Assertions.assertEquals("register.html", viewEntries);
        Mockito.verify(model).addAttribute("displayFirstName", "");
        Mockito.verify(model).addAttribute("displayLastName", "");
        Mockito.verify(model).addAttribute("displayEmail", "");
        Mockito.verify(model).addAttribute("displayPassword", "");
        Mockito.verify(model).addAttribute("displayRePassword", "");
        Mockito.verify(model).addAttribute("errorMessage", null);
    }

    // test valid entries
    @Test
    void PostRegister_ValidUserProvided_RegisterSuccess() {
        Mockito.when(userServiceSpy.addUser(Mockito.any(UserProfile.class))).thenReturn(null);

        String firstName = "Jane";
        String lastName = "Doe";
        String email = "jane.doe@gmail.com";
        String password = "Hello123!";
        String rePassword = "Hello123!";

        Mockito.when(userServiceSpy.addUser(Mockito.any(UserProfile.class))).thenReturn(null);

        Authentication mockAuthentication = Mockito.mock(Authentication.class);
        Mockito.when(authenticationManagerMock.authenticate(Mockito.any())).thenReturn(mockAuthentication);
        Mockito.when(mockAuthentication.getName()).thenReturn(email);
        String view = registerController.submitForm(
                firstName, lastName, email, password, rePassword, null, model, request
        );

        Assertions.assertEquals("redirect:/signupCode", view);
    }

    // test mis matching passwords
    @Test
    public void PostRegister_PasswordMismatched_ErrorDisplayed() {
        String firstName = "Jane";
        String lastName = "Doe";
        String email = "jane.doe@gmail.com";
        String password = "Hello123!";
        String rePassword = "Hello456!";
        Mockito.when(userValidatorSpy.validateUser(Mockito.any(UserProfile.class), Mockito.any(String.class)))
                .thenThrow(new IllegalArgumentException("Passwords do not match"));

        String view = registerController.submitForm(firstName, lastName, email, password, rePassword, null, model, request);
        Assertions.assertEquals("register.html", view);

        Mockito.verify(model).addAttribute("firstName", firstName);
        Mockito.verify(model).addAttribute("lastName", lastName);
        Mockito.verify(model).addAttribute("email", email);
        Mockito.verify(model).addAttribute("password", password);
        Mockito.verify(model).addAttribute("rePassword", rePassword);
        Mockito.verify(model).addAttribute(Mockito.eq("errorMessage"), Mockito.eq("Invalid input: Passwords do not match"));
    }
}
