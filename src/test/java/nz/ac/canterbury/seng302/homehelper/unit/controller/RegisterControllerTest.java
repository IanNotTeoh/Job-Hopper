package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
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
    private TempUserService tempUserService;
    private UserValidator userValidator;
    private Model model;
    private HttpServletRequest request;
    private HttpSession session;
    private SendEmailService sendEmailService;

    @BeforeEach
    public void setUp() {
        tempUserService = Mockito.mock(TempUserService.class);
        userValidator = Mockito.mock(UserValidator.class);
        sendEmailService = Mockito.mock(SendEmailService.class);
        registerController = new RegisterController(tempUserService, userValidator, sendEmailService);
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
        Mockito.when(tempUserService.addTempUser(Mockito.any(TempUser.class))).thenReturn(null);

        String firstName = "Jane";
        String lastName = "Doe";
        String email = "jane.doe@gmail.com";
        String password = "Hello123!";
        String rePassword = "Hello123!";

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
        Mockito.when(userValidator.validateUser(Mockito.any(TempUser.class), Mockito.any(String.class)))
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
