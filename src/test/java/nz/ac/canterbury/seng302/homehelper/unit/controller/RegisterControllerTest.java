package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;

import static org.mockito.ArgumentMatchers.anyString;


public class RegisterControllerTest {

    private RegisterController registerController;
    private UserService userServiceSpy;
    private AuthenticationManager authenticationManagerMock;
    private Model model;
    private HttpServletRequest request ;
    private HttpSession session;

    @BeforeEach
    public void setUp() {
        userServiceSpy = Mockito.mock(UserService.class);
        authenticationManagerMock = Mockito.mock(AuthenticationManager.class);
        registerController = new RegisterController(userServiceSpy, authenticationManagerMock);
        request = Mockito.mock(HttpServletRequest.class);
        session = Mockito.mock(HttpSession.class);
        Mockito.when(request.getSession()).thenReturn(session);

        model = Mockito.mock(Model.class);
    }

    // Basic tests display values
    @Test
    void testGetRegister() {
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
    void testPostRegisterSuccess() {
        Mockito.when(userServiceSpy.addUser(Mockito.any(UserProfile.class))).thenReturn(null);

        String firstName = "Jane";
        String lastName = "Doe";
        String email = "jane.doe@gmail.com";
        String password = "Hello123!";
        String rePassword = "Hello123!";

        Mockito.doNothing().when(userServiceSpy).validateReEnteredPassword(password, rePassword);
        Mockito.when(userServiceSpy.addUser(Mockito.any(UserProfile.class))).thenReturn(null);

        Authentication mockAuthentication = Mockito.mock(Authentication.class);
        Mockito.when(authenticationManagerMock.authenticate(Mockito.any())).thenReturn(mockAuthentication);
        Mockito.when(mockAuthentication.getName()).thenReturn(email);
        String view = registerController.submitForm(
                firstName, lastName, email, password, rePassword, null, model, request
        );

        Assertions.assertEquals("redirect:/redirectToUserProfile", view);
    }


    // test mis matching passwords
    @Test
    public void testPostRegisterPasswordMismatch() {
        String firstName = "Jane";
        String lastName = "Doe";
        String email = "jane.doe@gmail.com";
        String password = "Hello123!";
        String rePassword = "Hello456!";

        Mockito.doThrow(new IllegalArgumentException("Passwords do not match"))
                .when(userServiceSpy).validateReEnteredPassword(password, rePassword);

        String view = registerController.submitForm(firstName, lastName, email, password, rePassword, null, model,request);

        Assertions.assertEquals("register.html", view);

        Mockito.verify(model).addAttribute("firstName", firstName);
        Mockito.verify(model).addAttribute("lastName", lastName);
        Mockito.verify(model).addAttribute("email", email);
        Mockito.verify(model).addAttribute("password", password);
        Mockito.verify(model).addAttribute("rePassword", rePassword);
        Mockito.verify(model).addAttribute(Mockito.eq("errorMessage"), Mockito.eq("Invalid input: Passwords do not match"));
    }
}
