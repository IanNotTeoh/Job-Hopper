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
    UserProfile user;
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
        user =userService.addUser(validUser_1);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));

        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Given("I am on my user profile page")
    public void iAmOnMyUserProfilePage() {
        RunE2ETests.page.navigate(RunE2ETests.baseUrl + "/profile/" + user.getUid());
        assertThat(RunE2ETests.page).hasURL(Pattern.compile(".*/profile.*"));
        String currentUrl = RunE2ETests.page.url();
        System.out.println("Current URL: " + currentUrl);
    }

    @When("I click the “Edit” button")
    public void iClickTheEditButton() {
        RunE2ETests.page.locator("#secondary").click();
        assertThat(RunE2ETests.page).hasURL(Pattern.compile(".*/edit-profile.*"));
        String currentUrl = RunE2ETests.page.url();
        System.out.println("Current URL: " + currentUrl);
    }

    @Then("I see the edit profile form with the following details prepopulated")
    public void iSeeTheEditProfileFormWithTheFollowingDetailsPrepopulated(DataTable dataTable) {
        Map<String, String> raw = dataTable.asMap(String.class, String.class);
        Map<String, String> data = new java.util.HashMap<>();
        raw.forEach((k, v) -> data.put(k.trim().toLowerCase(), v));

        String fName = data.get("first name");
        String lName = data.get("last name");
        String email = data.get("email");

        assertThat(RunE2ETests.page).hasURL(Pattern.compile(".*/edit-profile.*"));

        assertThat(RunE2ETests.page.locator("#firstName")).hasValue(fName);
        assertThat(RunE2ETests.page.locator("#lastName")).hasValue(lName);
        assertThat(RunE2ETests.page.locator("#email")).hasValue(email);
    }

    @And("my password field is empty")
    public void myPasswordFieldIsEmpty() {
        var btn = RunE2ETests.page.locator("#secondaryFull2");
        assertThat(btn).isVisible();
        assertThat(btn).isEnabled();
        btn.scrollIntoViewIfNeeded();

        RunE2ETests.page.waitForNavigation(() -> btn.click());


        var oldPwd = RunE2ETests.page.locator("#oldPassword");
        assertThat(oldPwd).isVisible();
        assertThat(oldPwd).hasValue("");
    }

    @Given("I am on the edit profile form")
    public void iAmOnTheEditProfileForm() {
        RunE2ETests.page.navigate(RunE2ETests.baseUrl + "/profile/"+user.getUid()+"/edit-profile");
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/profile/"+user.getUid()+"/edit-profile");
    }

    @When("I enter valid values for my first name, last name, and email address")
    public void iEnterValidValuesForMyFirstNameLastNameAndEmailAddress(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        String fName = data.get("First name");
        String lName = data.get("Last name");
        String email = data.get("Email");

        RunE2ETests.page.locator("#firstName").fill(fName);
        RunE2ETests.page.locator("#lastName").fill(lName);
        RunE2ETests.page.locator("#email").fill(email);
    }

    @Then("My new details are saved")
    public void myNewDetailsAreSaved() {
        assertThat(RunE2ETests.page.locator("#user_name")).hasText("Wen Adams");
        assertThat(RunE2ETests.page.locator("#user_email")).hasText("janedoe@example.com");
    }

    @And("I am taken back to my profile page")
    public void iAmTakenBackToMyProfilePage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/profile/"+user.getUid());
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
        assertThat(RunE2ETests.page.getByRole(AriaRole.ALERT)).containsText(errorMessage);
    }

    @And("no changes are saved")
    public void noChangesAreSaved() {
        var persisted = userRepository.findById(user.getUid())
                .orElseThrow(() -> new AssertionError("User not found: id=" + user.getUid()));
        String expectedFirst = "Jane";
        String expectedLast  = "Doe";
        String expectedEmail = "janedoe@gmail.com";

        org.junit.jupiter.api.Assertions.assertAll(
                () -> org.junit.jupiter.api.Assertions.assertEquals(expectedFirst, persisted.getFirstName(), "First name changed unexpectedly"),
                () -> org.junit.jupiter.api.Assertions.assertEquals(expectedLast,  persisted.getLastName(),  "Last name changed unexpectedly"),
                () -> org.junit.jupiter.api.Assertions.assertEquals(expectedEmail, persisted.getEmail(),     "Email changed unexpectedly")
        );
    }

    @When("I enter Email as {string}")
    public void iEnterEmailAs(String email) {
        RunE2ETests.page.locator("#email").fill(email);
    }

    @And("another user exists with the email {string}")
    public void anotherUserExistsWithTheEmail(String email) {
        String validUserPassword_2 = "Password123!2";
        UserProfile validUser_2 = new UserProfile("John", "Doe",
                email, "testImage.jpg", validUserPassword_2);
        userService.addUser(validUser_2);
    }

    @Then("I see the error message “This email address is already in use”")
    public void iSeeTheErrorMessageThisEmailAddressIsAlreadyInUse() {
        assertThat(RunE2ETests.page.getByRole(AriaRole.ALERT)).hasText("This email address is already in use");
    }

    @And("I click the “Submit” button")
    public void iClickTheSubmitButton() {
        RunE2ETests.page.waitForNavigation(() ->
                RunE2ETests.page.locator("#primary").click()
        );
    }
}
