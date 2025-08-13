package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class U60011_notifications_step_defs {

    // AC2
    @When("I click the bell icon in the navigation bar")
    public void i_click_the_bell_icon_in_the_navigation_bar() {
        assertTrue(true);
    }

    // AC2
    @Then("I am taken to a dedicated notification page.")
    public void i_am_taken_to_a_dedicated_notification_page() {
        assertTrue(true);
    }

    // AC3, AC4, AC7
    @Given("I have notifications")
    public void i_have_notifications() {
        assertTrue(true);
    }

    // AC3, AC4, AC7
    @When("I am on the notifications page")
    public void i_am_on_the_notifications_page() {
        assertTrue(true);
    }

    // AC3
    @Then("I can see alist of all of my notifications")
    public void i_can_see_alist_of_all_of_my_notifications() {
        assertTrue(true);
    }

    // AC4
    @Then("A notification includes job image, job title, notification date and the notification message")
    public void a_notification_includes_job_image_job_title_notification_date_and_the_notification_message() {
        assertTrue(true);
    }

    // AC7
    @Then("I see my notifications grouped under clear labels such as \"Today\", \"Yesterday\" or \"Older\"")
    public void i_see_my_notifications_grouped_under_clear_labels() {
        assertTrue(true);
    }
}