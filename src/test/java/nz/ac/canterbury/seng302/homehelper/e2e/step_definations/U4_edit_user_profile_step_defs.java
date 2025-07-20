package nz.ac.canterbury.seng302.homehelper.e2e.step_definations;

import com.microsoft.playwright.options.AriaRole;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

import javax.xml.crypto.Data;
import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class U4_edit_user_profile_step_defs {

    @Given("I am on my user profile page")
    public void iAmOnMyUserProfilePage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/profile/{id}");
    }

    @When("I click the “Edit” button")
    public void iClickTheEditButton() {
        RunE2ETests.page.locator("#secondary").click();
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

   //hmmm
    @And("my password field is empty")
    public void myPasswordFieldIsEmpty() {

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
        RunE2ETests.page.locator("#firstName").fill(fName);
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
    public void iEnterAs(String Name, String Value) {
        if(Name.equals("First Name")) {
            RunE2ETests.page.locator("#firstName").fill(Value);
        } else if (Name.equals("Last Name")) {
            RunE2ETests.page.locator("#lastName").fill(Value);
        }
    }

    @Then("The error message tells {string}")
    public void anErrorMessageTells(String errorMessage) {
        assertThat(RunE2ETests.page.getByRole(AriaRole.ALERT)).hasText(errorMessage);
    }

    @And("no changes are saved")
    public void noChangesAreSaved() {
        //how
    }

    @When("I enter Email as {string}")
    public void iEnterEmailAs(String arg0) {
        
    }

    @And("another user exists with the email {string}")
    public void anotherUserExistsWithTheEmail(String arg0) {
        
    }

    @Then("I see the error message “This email address is already in use”")
    public void iSeeTheErrorMessageThisEmailAddressIsAlreadyInUse() {
        
    }

    @And("no changes have been made to my profile")
    public void noChangesHaveBeenMadeToMyProfile() {
    }
}
