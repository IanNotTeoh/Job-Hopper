package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.SignupCodeController;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class SignUpCodeControllerTest {
    private SignupCodeController signupCodeController;
    private TempUserService tempUserService;
    private RedirectAttributes redirectAttributes;

    @BeforeEach
    public void setup() {
        tempUserService = Mockito.mock(TempUserService.class);
        signupCodeController = new SignupCodeController(tempUserService);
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
    void submitForm_WithInvalidUniqueCode_ReturnsFormWithError() {
        Model model = new ConcurrentModel();
        String result = signupCodeController.submitForm("fdfdljfsal;" +
                "fajdfl1232423435348329048-184203", null, model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals("Signup code invalid", model.getAttribute("errorMessage"));
    }

    @Test
    void submitForm_WithUnknownUUniqueCode_ReturnsFormWithError() {
        Model model = new ConcurrentModel();
        Integer randomCode = tempUserService.createUniqueSignupCode();

        when(tempUserService.getTempUserByUniqueCode(randomCode)).thenReturn(null);

        String result = signupCodeController.submitForm(randomCode.toString(), null,
                model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals("Signup code invalid", model.getAttribute("errorMessage"));
    }

    @Test
    void submitForm_WithValidUniqueCode_ReturnsToLogIn() {
        Model model = new ConcurrentModel();
        Integer randomCode = tempUserService.createUniqueSignupCode();
        TempUser mockTempUserProfile = new TempUser("Maria", "Diaz",
                "testEmial@gmail123", "paswords1234@W");
        mockTempUserProfile.setUniqueCode(randomCode);
        when(tempUserService.getTempUserByUniqueCode(randomCode)).thenReturn(mockTempUserProfile);
        String result = signupCodeController.submitForm(randomCode.toString(), null, model, redirectAttributes);
        assertEquals("redirect:/login", result);
    }
}
