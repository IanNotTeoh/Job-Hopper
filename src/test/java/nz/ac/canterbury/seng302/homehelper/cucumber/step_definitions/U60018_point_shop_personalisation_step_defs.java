package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.UnsupportedEncodingException;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60018_point_shop_personalisation_step_defs {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Before("@point-shop-personalisation")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Given("I navigate to the points shop page")
    public void navigate_to_points_shop() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/pointsShop/" + +cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("pointsShop"))
                .andReturn();
    }

    @Then("I can see my current balance of points and tickets displayed on the page")
    public void see_current_points_and_tickets() throws Exception {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();

        Assertions.assertTrue(content.contains("id=\"points-balance\""));
        Assertions.assertTrue(content.contains("id=\"tickets-balance\""));
    }

    @Then("I can see two tabs for different purchasable elements labelled  “Themes” and “Tickets”")
    public void see_theme_and_ticket_tabs() throws Exception {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();

        Assertions.assertTrue(content.contains("id=\"themes-pane\""));
        Assertions.assertTrue(content.contains("id=\"tickets-pane\""));
    }

    @When("I click on the “Tickets” tab")
    public void click_tickets_tab() {
        // No server-side action needed, just reuse existing content
        MvcResult result = cucumberTestContext.currentMvcResult;
        cucumberTestContext.currentMvcResult = result;
    }

    @Then("I can see a reusable purchasable option to buy more tickets to gamble with")
    public void see_ticket_purchase_option() throws Exception {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();
        Assertions.assertTrue(content.contains("id=\"buy-ticket\""));
    }

    @When("I see any purchasable item")
    public void i_see_any_purchasable_item() throws UnsupportedEncodingException {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();
        Assertions.assertTrue(content.contains("Theme Name") || content.contains("∞"));
    }


    @Then("I can see a “Buy” button for that item")
    public void see_buy_button_for_item() throws Exception {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();

        Assertions.assertTrue(content.contains("id=\"buy-ticket\"") || content.contains("id=\"buy-theme"));

    }
}
