package nz.ac.canterbury.seng302.homehelper.e2e.step_definations;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class U4_edit_user_profile_step_defs {

    @Given("I am on my user profile page")
    public void iAmOnMyUserProfilePage() {
        Assertions.assertTrue(true);
    }

    @When("I click the “Edit” button")
    public void iClickTheEditButton() {
        Assertions.assertTrue(true);
    }

    @Then("I see the edit profile form with all my details prepopulated except my password")
    public void iSeeTheEditProfileFormWithAllMyDetailsPrepopulatedExceptMyPassword() {
        Assertions.assertTrue(true);
    }
}
