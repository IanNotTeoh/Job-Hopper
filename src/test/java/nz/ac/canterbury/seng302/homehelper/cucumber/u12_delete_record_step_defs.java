package nz.ac.canterbury.seng302.homehelper.cucumber;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.Model;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class u12_delete_record_step_defs {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    private Model model;
    private UserProfile savedUser;
    private Long userId;

    @Given("I am logged in with email {string} and password {string}")
    public void loggedInWithEmailAndPassword(String email, String password) {
        // pass for now until i can figure out how to setup a user for this mockmvc context
        UserProfile validUser = new UserProfile("John", "Cucumber", email, password);
        savedUser = userService.addUser(validUser);
        userId = savedUser.getUid();
    }

    @Given("I am on the \\'My Renovations\\' page")
    public void onViewAllRenovationsPage() throws Exception {
        mockMvc.perform(get("/renovation/all/" + savedUser.getUid(), model));
    }

    @When("I see a list of my owned renovation records")
    public void ownedRenovationRecordsPresent() {

    }

    @Then("I see a \\'Delete\\' button next to each renovation record")
    public void eachRenovationRecordHasDeleteButton() {

    }

    @When("I click the \\'Delete\\' button next to a renovation record")
    public void renovationRecordDeleteButtonClicked() {

    }

    @Then("I see a confirmation prompt asking \\'Are you sure you want to delete this renovation record?\\'")
    public void renovationRecordDeletionPromptOnScreen() {

    }

    @And("I see a \\'Cancel\\' button and a \\'Delete\\' button")
    public void renovationRecordDeletionPromptCancelAndDeleteButtonsOnScreen() {

    }

/*    @Given("I am on the confirmation prompt for deleting a renovation record")
    public void iAmOnTheConfirmationPromptForDeletingARenovationRecord() {

    }*/

    @When("I click the \\'Delete\\' button")
    public void renovationRecordDeletionPromptDeleteButtonClicked() {

    }

    @Then("The renovation record is permanently deleted")
    public void renovationRecordIsPermanentlyDeleted() {

    }

    @And("I am redirected back to the \\'My Renovations\\' page")
    public void redirectedToViewAllRenovationsPage() {

    }

    @When("I click the \\'Cancel\\' button")
    public void renovationRecordDeletionPromptCancelButtonClicked() {
    }

    @Then("The renovation record is not deleted")
    public void renovationRecordIsNotDeleted() {

    }

/*    @Given("I have successfully deleted a renovation record")
    public void ownedRenovationRecordHasBeeneletedARenovationRecord() {

    }*/

    @Then("The deleted renovation record is no longer visible in the list of renovation records")
    public void deletedRenovationRecordNotPresentOnViewAllRenovationsPage() {
    }

}
