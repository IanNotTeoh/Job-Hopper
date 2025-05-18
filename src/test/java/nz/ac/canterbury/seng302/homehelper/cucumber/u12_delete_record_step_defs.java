package nz.ac.canterbury.seng302.homehelper.cucumber;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class u12_delete_record_step_defs {
    @io.cucumber.java.en.Given("I am logged in with email {string} and password {string}")
    public void loggedInWithEmailAndPassword(String email, String password) {

    }

    @Given("I am on the {string} page")
    public void iAmOnTheMyRenovationsPage() {

    }

    @When("I see a list of my owned renovation records")
    public void iSeeAListOfMyOwnedRenovationRecords() {

    }

    @Then("I see a {string} button next to each renovation record")
    public void iSeeADeleteButtonNextToEachRenovationRecord() {

    }

    @When("I click the {string} button next to a renovation record")
    public void iClickTheDeleteButtonNextToARenovationRecord() {

    }

    @Then("I see a confirmation prompt asking {string}")
    public void iSeeAConfirmationPromptAskingAreYouSureYouWantToDeleteThisRenovationRecord() {

    }

    @And("I see a {string} button and a {string} button")
    public void iSeeACancelButtonAndADeleteButton() {

    }

    @Given("I am on the confirmation prompt for deleting a renovation record")
    public void iAmOnTheConfirmationPromptForDeletingARenovationRecord() {

    }

    @When("I click the {string} button")
    public void iClickTheDeleteButton() {

    }

    @Then("The renovation record is permanently deleted")
    public void theRenovationRecordIsPermanentlyDeleted() {

    }

    @And("I am redirected back to the {string} page")
    public void iAmRedirectedBackToTheMyRenovationsPage() {

    }

    @Then("The renovation record is not deleted")
    public void theRenovationRecordIsNotDeleted() {

    }

    @Given("I have successfully deleted a renovation record")
    public void iHaveSuccessfullyDeletedARenovationRecord() {

    }

    @Then("The deleted renovation record is no longer visible in the list of renovation records")
    public void theDeletedRenovationRecordIsNoLongerVisibleInTheListOfRenovationRecords() {
    }
}
