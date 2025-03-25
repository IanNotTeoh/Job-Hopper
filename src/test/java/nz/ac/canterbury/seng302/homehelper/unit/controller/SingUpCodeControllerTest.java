package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.SignupCodeController;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class SingUpCodeControllerTest {
    private SignupCodeController signupCodeController;
    private TempUserService tempUserService;
    private RedirectAttributes redirectAttributes;
    private UserService userService;

    @BeforeEach
    public void setup() {
        userService = Mockito.mock(UserService.class);
        tempUserService = Mockito.mock(TempUserService.class);
        signupCodeController = new SignupCodeController(userService, tempUserService);
        redirectAttributes = Mockito.mock(RedirectAttributes.class);
    }

    @Test
    void submitForm_WithEmptyCode_ReturnFormWithErrors() {
        Model model = new ConcurrentModel();
        String result = signupCodeController.submitForm("", null, model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals("Signup code invalid", model.getAttribute("errorMessage"));
    }

    @Test
    void submitForm_WithInvalidUUID_ReturnsFormWithError() {
        Model model = new ConcurrentModel();
        String result = signupCodeController.submitForm("fdfdljfsal;" +
                "fajdfl1232423435348329048-184203", null, model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals("Signup code invalid", model.getAttribute("errorMessage"));
    }

    @Test
    void submitForm_WithUnknownUUID_ReturnsFormWithError() {
        Model model = new ConcurrentModel();
        UUID randomCode = UUID.randomUUID();

        when(tempUserService.getUserByUniqueCode(randomCode)).thenReturn(null);

        String result = signupCodeController.submitForm(randomCode.toString(), null,
                model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals("Signup code invalid", model.getAttribute("errorMessage"));
    }

    @Test
    void submitForm_WithValidUUID_ReturnsToLogIn() {
        Model model = new ConcurrentModel();
        UUID randomCode = UUID.randomUUID();
        TempUser mockTempUserProfile = new TempUser("Maria", "Diaz",
                "testEmial@gmail123", "paswords1234@W");
        mockTempUserProfile.setUniqueCode(randomCode);
        when(tempUserService.getUserByUniqueCode(randomCode)).thenReturn(mockTempUserProfile);
        String result = signupCodeController.submitForm(randomCode.toString(), null, model, redirectAttributes);
        assertEquals("redirect:/login", result);
    }

}
