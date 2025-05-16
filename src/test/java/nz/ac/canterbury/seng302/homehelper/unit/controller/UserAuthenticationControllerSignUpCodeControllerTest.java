package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.UserAuthenticationController;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_SIGNUP_CODE;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.SIGNUP_CODE_ERROR_ATTRIBUTE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class UserAuthenticationControllerSignUpCodeControllerTest {
    private UserAuthenticationController userAuthenticationController;
    private TempUserService tempUserService;
    private UserValidator userValidator;
    private LocationService locationService;
    private RedirectAttributes redirectAttributes;

    @BeforeEach
    public void setup() {
        tempUserService = Mockito.mock(TempUserService.class);
        userValidator = Mockito.mock(UserValidator.class);
        locationService = Mockito.mock(LocationService.class);
        userAuthenticationController = new UserAuthenticationController(tempUserService, userValidator, locationService, Mockito.mock(LocationValidator.class));
        redirectAttributes = Mockito.mock(RedirectAttributes.class);
    }

    @Test
    void submitForm_WithEmptyCode_ReturnFormWithErrors() {
        Model model = new ConcurrentModel();
        String result = userAuthenticationController.submitCodeForm("", model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals(INVALID_SIGNUP_CODE, model.getAttribute(SIGNUP_CODE_ERROR_ATTRIBUTE));
    }

    @Test
    void submitForm_WithInvalidUniqueCode_ReturnsFormWithError() {
        Model model = new ConcurrentModel();
        String result = userAuthenticationController.submitCodeForm("fdfdljfsal;" +
                "fajdfl1232423435348329048-184203", model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals(INVALID_SIGNUP_CODE, model.getAttribute(SIGNUP_CODE_ERROR_ATTRIBUTE));
    }

    @Test
    void submitForm_WithUnknownUUniqueCode_ReturnsFormWithError() {
        Model model = new ConcurrentModel();
        Integer randomCode = tempUserService.createUniqueSignupCode();

        when(tempUserService.getTempUserByUniqueCode(randomCode)).thenReturn(null);

        String result = userAuthenticationController.submitCodeForm(randomCode.toString(), model, redirectAttributes);
        assertEquals("signUpCode", result);
        assertEquals(INVALID_SIGNUP_CODE, model.getAttribute(SIGNUP_CODE_ERROR_ATTRIBUTE));
    }

    @Test
    void submitForm_WithValidUniqueCode_ReturnsToLogIn() {
        Model model = new ConcurrentModel();
        Integer randomCode = tempUserService.createUniqueSignupCode();
        TempUser mockTempUserProfile = new TempUser("Maria", "Diaz",
                "testEmial@gmail123", "paswords1234@W");
        mockTempUserProfile.setUniqueCode(randomCode);
        when(tempUserService.getTempUserByUniqueCode(randomCode)).thenReturn(mockTempUserProfile);
        String result = userAuthenticationController.submitCodeForm(randomCode.toString(), model, redirectAttributes);
        assertEquals("redirect:/login", result);
    }
}
