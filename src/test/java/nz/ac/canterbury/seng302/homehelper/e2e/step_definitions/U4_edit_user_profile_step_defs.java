package nz.ac.canterbury.seng302.homehelper.e2e.step_definitions;

import com.microsoft.playwright.options.AriaRole;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@SpringBootTest
public class U4_edit_user_profile_step_defs {
    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "janedoe@gmail.com", "testImage.jpg", validUserPassword_1);

    @Autowired
    private final AuthenticationManager authenticationManager;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;


    public U4_edit_user_profile_step_defs(AuthenticationManager authenticationManager) {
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

    @Given("I am on my user profile page")
    public void iAmOnMyUserProfilePage() {
        RunE2ETests.page.navigate(RunE2ETests.baseUrl + "/profile/{id}");
        assertThat(RunE2ETests.page).hasURL(Pattern.compile(".*/profile.*"));
        String currentUrl = RunE2ETests.page.url();
        System.out.println("Current URL: " + currentUrl); // print to console
    }

    @When("I click the “Edit” button")
    public void iClickTheEditButton() {
        System.out.println("Navigated to: " + RunE2ETests.page.url());
        RunE2ETests.page.waitForNavigation(() -> {
            RunE2ETests.page.locator("#secondary").click();
        });

        assertThat(RunE2ETests.page).hasURL(Pattern.compile(".*/edit-profile.*"));
        System.out.println("Navigated to: " + RunE2ETests.page.url());
    }

    @Then("I see the edit profile form with the following details prepopulated")
    public void iSeeTheEditProfileFormWithTheFollowingDetailsPrepopulated(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        String fName = data.get("First Name");
        String lName = data.get("Last Name");
        String email = data.get("Email");
        assertThat(RunE2ETests.page.locator("#firstName")).hasText(fName);
        assertThat(RunE2ETests.page.locator("#lastName")).hasText(lName);
        assertThat(RunE2ETests.page.locator("#email")).hasText(email);
    }


    @And("my password field is empty")
    public void myPasswordFieldIsEmpty() {
        assertThat(RunE2ETests.page.locator("#secondaryFull2")).isEmpty();
    }

    @Given("I am on the edit profile form")
    public void iAmOnTheEditProfileForm() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/profile/{id}/edit-profile");
    }

    @When("I enter valid values for my first name, last name, and email address")
    public void iEnterValidValuesForMyFirstNameLastNameAndEmailAddress(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        String fName = data.get("First Name");
        String lName = data.get("Last Name");
        String email = data.get("Email");
        RunE2ETests.page.locator("#firstName-required").fill(fName);
        RunE2ETests.page.locator("#lastName").fill(lName);
        RunE2ETests.page.locator("#email").fill(email);
    }

    @Then("My new details are saved")
    public void myNewDetailsAreSaved() {
        String fName = "Jane";
        String lName = "Doe";
        String email = "jane.doe@example.com";

        assertThat(RunE2ETests.page.locator("#firstName")).hasText(fName);
        assertThat(RunE2ETests.page.locator("#lastName")).hasText(lName);
        assertThat(RunE2ETests.page.locator("#email")).hasText(email);
    }

    @And("I am taken back to my profile page")
    public void iAmTakenBackToMyProfilePage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/profile/{id}");
    }

    @When("I enter {string} as {string}")
    public void iEnterAs(String name, String value) {
        if (name.equals("First Name")) {
            RunE2ETests.page.locator("#firstName").fill(value);
        } else if (name.equals("Last Name")) {
            RunE2ETests.page.locator("#lastName").fill(value);
        }
    }

    @Then("An error message tells {string}")
    public void anErrorMessageTells(String errorMessage) {
        assertThat(RunE2ETests.page.getByRole(AriaRole.ALERT)).hasText(errorMessage);
    }

    @And("no changes are saved")
    public void noChangesAreSaved() {
        Assertions.assertTrue(validUser_1.getFirstName() == "Jane" && validUser_1.getLastName() == "Doe" && validUser_1.getEmail() == "jane.doe@example.com");
    }

    @When("I enter Email as {string}")
    public void iEnterEmailAs(String email) {
        RunE2ETests.page.locator("#email").fill(email);
    }

    @And("another user exists with the email {string}")
    public void anotherUserExistsWithTheEmail(String email) {

    }

    @Then("I see the error message “This email address is already in use”")
    public void iSeeTheErrorMessageThisEmailAddressIsAlreadyInUse() {
        assertThat(RunE2ETests.page.getByRole(AriaRole.ALERT)).hasText("This email address is already in use");
    }

    @And("no changes have been made to my profile")
    public void noChangesHaveBeenMadeToMyProfile() {
        //How
    }


}
