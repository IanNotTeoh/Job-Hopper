package nz.ac.canterbury.seng302.homehelper.e2e.step_definitions;

import com.microsoft.playwright.options.AriaRole;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;


@SpringBootTest
public class U2_Login_step_defs {
    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "janedoe@gmail.com", "testImage.jpg", validUserPassword_1);
    @Autowired
    private final AuthenticationManager authenticationManager;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    public U2_Login_step_defs(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @PostConstruct
    private void setup() {
        userRepository.deleteAll();
        userService.addUser(validUser_1);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));

        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Given("I am on the home page")
    public void iSeeTheHomePage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/index");
    }

    @Given("I am on the login form")
    public void iAmOnTheLoginForm() {
        RunE2ETests.page.navigate(RunE2ETests.baseUrl + "/login");
    }


    @And("I enter an email address and its corresponding password for an account that exists on the system")
    public void iEnterAnEmailAddressAndItsCorrespondingPasswordForAnAccountThatExistsOnTheSystem() {
        RunE2ETests.page.locator("#password-required").fill(validUserPassword_1);
        RunE2ETests.page.locator("#email").fill(validUser_1.getEmail());
    }

    @When("I click a highlighted link with the text {string}")
    public void iClickAHighlightedLinkWithTheText(String createAccountLink) {
        RunE2ETests.page.locator("a:has-text('" + createAccountLink + "')").click();
    }

    @When("I enter email as {string}")
    public void i_enter_email_as(String email) {
        RunE2ETests.page.locator("#email").fill(email);
    }

    @And("I enter Password as {string}")
    public void iEnterPasswordAs(String password) {
        RunE2ETests.page.locator("#password-required").fill(password);
    }

    @When("I click the {string} button")
    public void iClickTheButton(String buttonName) {
        if (buttonName.equals("Sign In") || buttonName.equals("Submit")) {
            RunE2ETests.page.locator("#primary").click();
        } else if (buttonName.equals("Cancel") || buttonName.equals("Edit")) {
            RunE2ETests.page.locator("#secondary").click();
        }
    }

    @Then("it includes a button labelled \"Sign In\"")
    public void pageHasSignInButton() {
        assertThat(RunE2ETests.page.locator("#indexButton-1")).isVisible();
    }

    @Then("I am taken to the main page of the application")
    public void iAmTakenToTheMainPageOfTheApplication() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/main");
    }

    @Then("I am taken to the registration page")
    public void iAmTakenToTheRegistrationPage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/register");
    }

    @Then("I am taken back to the system's home page")
    public void iAmTakenBackToTheSystemSHomePage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/index");
    }

    @Then("an error message is shown saying {string}")
    public void anErrorMessageIsShownSaying(String errorMessage) {
        assertThat(RunE2ETests.page.getByRole(AriaRole.ALERT)).hasText(errorMessage);
    }
}
