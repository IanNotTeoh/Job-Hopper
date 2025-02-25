package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RegisterController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;


public class RegisterControllerTest {

    @Test
    void testForm_DefaultValues() {
        UserService userServiceSpy = Mockito.mock(UserService.class);
        RegisterController registerController = new RegisterController(userServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewEntries = registerController.getRegister("","","","","",null, model);

        Assertions.assertEquals("register", viewEntries);
        Mockito.verify(model).addAttribute("displayFirstName", "");
        Mockito.verify(model).addAttribute("displayLastName", "");
        Mockito.verify(model).addAttribute("displayEmail", "");
        Mockito.verify(model).addAttribute("displayPassword", "");
        Mockito.verify(model).addAttribute("displayRePassword", "");
        Mockito.verify(model).addAttribute("errorMessage", null);
    }
}
