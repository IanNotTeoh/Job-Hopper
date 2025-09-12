package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;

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

    @Given("I can see the navigation bar")
    public void i_can_see_the_navigation_bar() throws UnsupportedEncodingException {
        MvcResult getPageResult = cucumberTestContext.currentMvcResult;

        String content = getPageResult.getResponse().getContentAsString();
        ModelAndView modelAndView = getPageResult.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        ModelMap modelMap = modelAndView.getModelMap();
        Assertions.assertNotNull(modelMap);

        Assertions.assertTrue(content.contains("Point Shop"));
        Assertions.assertTrue(content.contains("id=\"text-8\""));

    }
    @When("I click on the profile dropdown element that says “Point Shop”")
    public void i_click_on_the_profile_dropdown_element_that_says_point_shop() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/pointsShop/" + cucumberTestContext.currentUser.getUid()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Given("I go to the points shop page.")
    public void go_to_points_shop() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/pointsShop/" + +cucumberTestContext.currentUser.getUid()))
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
        Assertions.assertTrue(content.contains("Points Shop"));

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
