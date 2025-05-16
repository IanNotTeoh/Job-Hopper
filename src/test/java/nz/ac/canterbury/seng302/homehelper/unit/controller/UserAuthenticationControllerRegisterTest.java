package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.UserAuthenticationController;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

public class UserAuthenticationControllerRegisterTest {
    private UserAuthenticationController userAuthenticationController;
    private TempUserService tempUserService;
    private UserValidator userValidator;
    private Model model;
    private LocationService locationService;
    private LocationValidator locationValidator;

    @BeforeEach
    public void setUp() {
        locationValidator = Mockito.mock(LocationValidator.class);
        tempUserService = Mockito.mock(TempUserService.class);
        userValidator = Mockito.mock(UserValidator.class);
        locationService = Mockito.mock(LocationService.class);
        userAuthenticationController = new UserAuthenticationController(tempUserService, userValidator, locationService, locationValidator);
        model = Mockito.mock(Model.class);
    }

    // Basic tests display values
    @Test
    void GetRegister_EmptyParamPassed_ParamAddedToModelAndRegisterReturned() {
        String viewEntries = userAuthenticationController.getRegister("", "", "", "", "", model);

        Assertions.assertEquals("register.html", viewEntries);
        Mockito.verify(model).addAttribute("displayFirstName", "");
        Mockito.verify(model).addAttribute("displayLastName", "");
        Mockito.verify(model).addAttribute("displayEmail", "");
        Mockito.verify(model).addAttribute("displayPassword", "");
        Mockito.verify(model).addAttribute("displayRePassword", "");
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

        String view = userAuthenticationController.submitRegisterForm(firstName, lastName, email, password, rePassword, "", "", "", "", "", model);

        Assertions.assertEquals("redirect:/sign-up-code", view);
    }
}
