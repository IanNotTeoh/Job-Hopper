package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60018_point_shop_personalisation_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private NotificationService notificationService;

    private String redirectUrl;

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
    @Then("I am taken to a points shop page.")
    public void i_am_taken_to_a_points_shop_page() throws UnsupportedEncodingException {
        MvcResult result = cucumberTestContext.currentMvcResult;
        String content = result.getResponse().getContentAsString();
        Assertions.assertTrue(content.contains("Points Shop"));
    }
}
