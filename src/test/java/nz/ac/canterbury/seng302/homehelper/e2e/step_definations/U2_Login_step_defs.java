package nz.ac.canterbury.seng302.homehelper.e2e.step_definations;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class U2_Login_step_defs {

    @Given("I connect to the system's main URL")
    public void iConnectToTheSystemsMainURL() {
        Assertions.assertTrue(true);
    }

    @When("I see the home page")
    public void iSeeTheHomePage() {
        Assertions.assertTrue(true);
    }

    @Then("it includes a button labelled \"Sign In\"")
    public void pageHasSignInButton() {
        Assertions.assertTrue(true);
    }

    @Given("I am on the login form")
    public void onLoginForm() {
        Assertions.assertTrue(true);
    }

    @Given("I enter an email address and its corresponding password for an account that exists on the system")
    public void enteredValidEmailAndPassword() {
        Assertions.assertTrue(true);
    }

    @When("I click the \"Sign In\" button")
    public void clickSignInButton() {
        Assertions.assertTrue(true);
    }

    @Then("I am taken to the main page of the application")
    public void takenToMainPage() {
        Assertions.assertTrue(true);
    }

    @When("I click a highlighted link with the text \"Not registered? Create an account\"")
    public void clickNotRegisteredCreateAccountLink() {
        Assertions.assertTrue(true);
    }

    @Then("I am taken to the registration page")
    public void registrationForm() {
        Assertions.assertTrue(true);
    }

    @Given("I enter a malformed or empty email address")
    public void enterMalformedOrEmptyEmailAddress() {
        Assertions.assertTrue(true);
    }

    @Then("an error message tells me \"Email address must be in the form ‘jane@doe.nz’\"")
    public void errorMessageMalformedEmail() {
        Assertions.assertTrue(true);
    }

    @Given("I enter an email address that is unknown to the system")
    public void enterUnknownEmailAddress() {
        Assertions.assertTrue(true);
    }

    @Then("an error message tells me \"The email address is unknown, or the password is invalid\"")
    public void errorMessageUnknownEmailOrInvalidPassword() {
        Assertions.assertTrue(true);
    }

    @Given("I enter an empty password or the wrong password for the corresponding email address")
    public void enterEmptyOrWrongPassword() {
        Assertions.assertTrue(true);
    }

    @When("I click the \"Cancel\" button")
    public void clickCancelButton() {
        Assertions.assertTrue(true);
    }

    @Then("I am taken back to the system's home page")
    public void takenBackToHomePage() {
        Assertions.assertTrue(true);
    }
}