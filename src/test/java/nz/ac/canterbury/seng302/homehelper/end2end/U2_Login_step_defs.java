package nz.ac.canterbury.seng302.homehelper.end2end;

import com.microsoft.playwright.options.LoadState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class U2_Login_step_defs {

    @Given("I connect to the system's main URL")
    public void iConnectToTheSystemsMainURL() {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + "/index");
    }

    @When("I see the home page")
    public void iSeeTheHomePage() {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + "/index");
    }

    @Then("it includes a button labelled \"Sign In\"")
    public void pageHasSignInButton() {
        PlaywrightCucumberTest.page.waitForLoadState(LoadState.NETWORKIDLE);
        Assertions.assertEquals("Sign In", PlaywrightCucumberTest.page.locator("#primary").innerText());
    }

    @Given("I am on the login form")
    public void onLoginForm() {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + "/login");
    }

    @Given("I enter an email address and its corresponding password for an account that exists on the system")
    public void enteredValidEmailAndPassword() {
        PlaywrightCucumberTest.page.locator("#email").fill("");
    }

    @When("I click the \"Sign In\" button")
    public void clickSignInButton() {

    }

    @Then("I am taken to the main page of the application")
    public void takenToMainPage() {

    }

}
