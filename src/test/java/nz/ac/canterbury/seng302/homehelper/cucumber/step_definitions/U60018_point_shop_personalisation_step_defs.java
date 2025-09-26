package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.DEFAULT_THEME_FILE;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60018_point_shop_personalisation_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private ThemeService themeService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SessionValidator sessionValidator;

    @Before("@point-shop-personalisation")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
    }

    @After("@point-shop-personalisation")
    public void cleanUp() {
        userRepository.deleteAll();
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
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/shop/" + cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Given("I go to the points shop page")
    public void go_to_points_shop() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/shop/" + +cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("shop"))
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
        // Not testable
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


    @Then("I can see a buy button for that item")
    public void see_buy_button_for_item() throws Exception {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();

        Assertions.assertTrue(content.contains("id=\"buy-ticket\"") || content.contains("id=\"buy-theme"));
    }

    @Given("the points shop contains a theme with properties {string} {int} {string}")
    public void the_points_shop_contains_a_theme_with_properties(String name, Integer price, String imagePath) {
        Theme theme = new Theme(name, price, imagePath, DEFAULT_THEME_FILE,null);
        if (themeService.getThemeByName(theme.getName()).isEmpty()) {
            themeService.saveTheme(theme);
        }
        Assertions.assertTrue(themeService.getThemeByName(theme.getName()).isPresent());
    }

    @When("I click on the “Themes” tab")
    public void i_click_on_the_themes_tab() {
        // Not testable
    }

    @Then("I can see a range of one-time purchasable colour themes with names {string} and {string}")
    public void i_can_see_a_range_of_one_time_purchasable_colour_themes_with_names(String name1, String name2) throws Exception {
        String html = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertTrue(html.contains(name1));
        Assertions.assertTrue(html.contains(name2));
    }

    @When("I purchase a one time purchasable item")
    public void i_purchase_a_one_time_purchasable_item() throws Exception {
        Long themeId = themeService.getAllThemes().getLast().getId();
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        post("/buy/theme/" + themeId + "/" + cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(status().isFound()).andReturn();
    }

    @Transactional
    @Then("I can no longer buy that item again")
    public void i_can_no_longer_buy_that_item_again() throws Exception {
        Long themeId = themeService.getAllThemes().getLast().getId();
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        post("/buy/theme/" + themeId + "/" + cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(status().isFound()).andReturn();

        cucumberTestContext.currentUser = userService.getUserById(cucumberTestContext.currentUser.getUid()).orElseThrow();

        long count = cucumberTestContext.currentUser.getThemes().stream()
                .filter(t -> t.getId().equals(themeId))
                .count();

        Assertions.assertEquals(1, count);
    }

    @Given("I have purchased a colour theme with name {string}")
    public void i_have_purchased_a_colour_theme_with_properties_name_price_image(String name) throws Exception {
        Theme theme = themeService.getThemeByName(name).orElse(null);
        Assertions.assertNotNull(theme);
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc
                .perform(post("/buy/theme/" + theme.getId() + "/" + cucumberTestContext.currentUser.getUid()).with(csrf())
                        .param("themeId", theme.getId().toString())
                        .param("userId", cucumberTestContext.currentUser.getUid().toString()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/shop/" + cucumberTestContext.currentUser.getUid()))
                .andReturn();
    }

    @Then("I can see the colour theme with image {string}")
    public void i_can_see_the_colour_theme_with_properties_name_price_image(String imgPath) throws Exception {
        String html = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertTrue(html.contains(imgPath));
    }

    @Then("I can see a button to equip the colour theme")
    public void i_can_see_a_button_to_equip_the_colour_theme() throws Exception {
        String html = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertTrue(html.contains("Equip"));
    }

    @Given("I have enough points for a ticket")
    public void canAffordTicket() {
        cucumberTestContext.currentUser.setPoints(BigDecimal.valueOf(500));
        userService.updateUser(cucumberTestContext.currentUser);
    }

    @When("I purchase a ticket")
    public void ticketPurchaseHappens() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        post("/buy/ticket/" + cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(flash().attributeExists("openTicketTab"))
                .andExpect(flash().attribute("openTicketTab", true))
                .andExpect(status().isFound()).andReturn();
    }

    @Then("I see that my ticket amount has been updated")
    public void ticketAmountHasBeenUpdated() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/shop/" + +cucumberTestContext.currentUser.getUid()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("shop"))
                .andExpect(status().isOk()).andReturn();

        Assertions.assertEquals(1L, cucumberTestContext.currentMvcResult.getModelAndView().getModel().get("tickets"));
        Assertions.assertTrue(cucumberTestContext.currentMvcResult.getResponse().getContentAsString().contains("My Tickets: 1"));
    }

    @When("I equip the theme {string}")
    public void iEquipTheTheme(String themeName) {
        Theme theme = themeService.getThemeByName(themeName).orElse(null);
        Assertions.assertNotNull(theme);
        cucumberTestContext.currentUser.setActiveTheme(theme);
    }


    @When("I GET the page {string}")
    public void i_get_the_page_with_template(String template) throws Exception {
        String expanded = template
                .replace("{uid}", String.valueOf(cucumberTestContext.currentUser.getUid()))
                .replace("{renovationId}", String.valueOf(cucumberTestContext.currentRenovation.getRenovationId()));
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                get(expanded).with(user(cucumberTestContext.currentUser.getEmail()).roles("USER")).with(csrf())
        ).andReturn();
    }

    @Then("the model contains the active theme")
    public void the_model_contains_the_active_theme() {
        Object activeThemeFile = cucumberTestContext.currentMvcResult.getModelAndView().getModel().get("activeTheme");
        assertThat(activeThemeFile).isEqualTo(DEFAULT_THEME_FILE);
    }
}
