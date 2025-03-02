//package nz.ac.canterbury.seng302.homehelper.unit.controller;
//
//import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
//import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
//import nz.ac.canterbury.seng302.homehelper.service.UserService;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.ui.Model;
//
//import static org.mockito.ArgumentMatchers.anyString;
//
//
//public class RegisterControllerTest {
//
//    private RegisterController registerController;
//    private UserService userService;
//    private Model model;
//
//    @BeforeEach
//    public void setUp() {
//        UserService userServiceSpy = Mockito.mock(UserService.class);
//        registerController = new RegisterController(userServiceSpy);
//
//        model = Mockito.mock(Model.class);
//    }
//
//    @Test
//    void testGetRegister() {
//        String viewEntries = registerController.getRegister("","","","","",null, model);
//
//        Assertions.assertEquals("register", viewEntries);
//        Mockito.verify(model).addAttribute("displayFirstName", "");
//        Mockito.verify(model).addAttribute("displayLastName", "");
//        Mockito.verify(model).addAttribute("displayEmail", "");
//        Mockito.verify(model).addAttribute("displayPassword", "");
//        Mockito.verify(model).addAttribute("displayRePassword", "");
//        Mockito.verify(model).addAttribute("errorMessage", null);
//    }
//
//    @Test
//    void testPostRegisterSuccess() {
//        UserService userServiceSpy = Mockito.mock(UserService.class);
//
//        String firstName = "Jane";
//        String lastName = "Doe";
//        String email = "jane.doe@gmail.com";
//        String password = "Hello123!";
//        String rePassword = "Hello123!";
//
//        // mocks behaviour of addUser on userServicespy object. Perform (nothing) action, to mock method
//        // no actions occurs when addUser is called by UserProfile
//        Mockito.when((userServiceSpy).addUser(Mockito.any(UserProfile.class))).thenReturn(null) ;
//
//        String viewEntries = registerController.submitForm("Jane", "Doe", "jane.doe@gmail.com", "Hello123!", "Hello123!", null, model);
//        Assertions.assertEquals("register", viewEntries);
//        Mockito.verify(model).addAttribute("firstName", firstName);
//        Mockito.verify(model).addAttribute("lastName", lastName);
//        Mockito.verify(model).addAttribute("email", email);
//        Mockito.verify(model).addAttribute("password", password);
//        Mockito.verify(model).addAttribute("rePassword", rePassword);
//        Mockito.verify(model).addAttribute("errorMessage", null);
//
//    }
//
//    @Test
//    public void testPostRegisterPasswordMismatch() {
//        UserService userServiceSpy = Mockito.mock(UserService.class);
//        registerController = new RegisterController(userServiceSpy);
//
//        String firstName = "Jane";
//        String lastName = "Doe";
//        String email = "jane.doe@gmail.com";
//        String password = "Hello123!";
//        String rePassword = "Hello456!";
//
//        Mockito.doThrow(new IllegalArgumentException("Passwords do not match"))
//                .when(userServiceSpy).validateReEnteredPassword(password, rePassword);
//
//        String view = registerController.submitForm(firstName, lastName, email, password, rePassword,null, model);
//        Assertions.assertEquals("register", view);
//        Mockito.verify(model).addAttribute("firstName", firstName);
//        Mockito.verify(model).addAttribute("lastName", lastName);
//        Mockito.verify(model).addAttribute("email", email);
//        Mockito.verify(model).addAttribute("password", password);
//        Mockito.verify(model).addAttribute("rePassword", rePassword);
//        Mockito.verify(model).addAttribute(Mockito.eq("errorMessage"), Mockito.eq("Invalid input: Passwords do not match"));
//    }
//
//
//
//
//}
