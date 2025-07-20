package nz.ac.canterbury.seng302.homehelper.e2e.step_definations;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class U2_Login_step_defs {
    @Given("I am on the login form")
    public void iSeeTheHomePage() {
        assertThat(RunE2ETests.page).hasURL(RunE2ETests.baseUrl + "/login");
    }

    @Then("it includes a button labelled \"Sign In\"")
    public void pageHasSignInButton() {
        assertThat(RunE2ETests.page.locator("#primary")).isVisible();
    }

    @And("I enter an email address and its corresponding password for an account that exists on the system")
    public void iEnterAnEmailAddressAndItsCorrespondingPasswordForAnAccountThatExistsOnTheSystem() {

    }

    @Then("I am taken to the main page of the application")
    public void iAmTakenToTheMainPageOfTheApplication() {
    }

    @When("I click a highlighted link with the text {string}")
    public void iClickAHighlightedLinkWithTheText(String arg0) {
    }

    @Then("I am taken to the registration page")
    public void iAmTakenToTheRegistrationPage() {
    }

    @And("I enter Password as {string}")
    public void iEnterPasswordAs(String arg0) {
    }

    @Then("I am taken back to the system's home page")
    public void iAmTakenBackToTheSystemSHomePage() {
    }
}