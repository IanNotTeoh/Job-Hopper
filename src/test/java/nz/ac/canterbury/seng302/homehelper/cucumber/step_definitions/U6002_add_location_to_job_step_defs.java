package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6002_add_location_to_job_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobService jobService;
    @Autowired
    private RenovationService renovationService;
    private MvcResult addJobPage;
    @Autowired
    private SessionValidator sessionValidator;

    @Autowired
    private CucumberTestContext cucumberTestContext;
    private String jobName;
    private String jobDescription;
    private String dueDate;
    private String city;
    private String suburb;

    @Before("@job-location")
    public void setupMockMvc() {
        userRepository.deleteAll();

        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @When("I supply a valid suburb {string} and valid city {string}")
    public void iSupplyAValidSuburbAndValidCity(String suburb, String city) {
        supplySuburbAndCity(suburb, city);
    }

    @When("I click create")
    public void iClickCreate() throws Exception {
        jobName = "test job name";
        jobDescription = "test job description";
        dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
                        .with(csrf())
                        .param("jobName", jobName)
                        .param("jobDescription", jobDescription)
                        .param("jobDate", dueDate)
                        .param("city", city)
                        .param("suburb", suburb))
                .andReturn();
    }

    @When("I supply a valid suburb {string} but no city")
    public void iSupplyAValidSuburbSuburbButNoCity(String suburb) {
        supplySuburbAndCity(suburb, null);
    }

    @When("I supply an invalid suburb {string} and a valid city {string}")
    public void iSupplyAnInvalidSuburbAndAValidCity(String suburb, String city) {
        supplySuburbAndCity(suburb, city);
    }

    @When("I supply a valid suburb {string} and an invalid city {string}")
    public void iSupplyAValidSuburbAndAnInvalidCity(String suburb, String city) {
        supplySuburbAndCity(suburb, city);
    }

    private void supplySuburbAndCity(String suburb, String city) {
        this.city = city;
        this.suburb = suburb;
    }

    @Then("the suburb \\(if provided) and city is saved on the job")
    public void theSuburbIfProvidedAndCityIsSavedOnTheJob() {
        Job savedJob = jobService.getJobByJobNameAndRenovationId(jobName, cucumberTestContext.currentRenovation.getRenovationId()).orElse(null);
        Assertions.assertNotNull(savedJob);
        Location jobLocation = savedJob.getLocation();
        Assertions.assertNotNull(jobLocation);
        Assertions.assertEquals(jobLocation.getCity(), this.city);
        Assertions.assertEquals(jobLocation.getSuburb(), this.suburb);
    }

    @Given("I add valid location with suburb {string} and city {string}")
    public void i_add_valid_location_with_suburb_and_city(String suburb, String city) {
        Location newLocation = new Location("testAddress", suburb, city,
                "testPostCode", "testCountry");
        cucumberTestContext.currentRenovation.setLocation(newLocation);
        renovationService.updateRenovationRecord(cucumberTestContext.currentRenovation);
    }

    @When("I navigate to the add job form")
    public void i_navigate_to_the_add_job_form() throws Exception {
        addJobPage = cucumberTestContext.mockMvc.perform(get("/renovation/{id}/job/new/{recordId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.currentRenovation.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andReturn();
    }

    @Then("the job contains the suburb {string} and the city {string} of the job’s renovation record by default.")
    public void the_job_contains_the_and_the_of_the_job_s_renovation_record_by_default(String suburb, String city) {
        ModelAndView modelAndView = addJobPage.getModelAndView();
        Assertions.assertNotNull(modelAndView); // safety check

        Map<String, Object> model = modelAndView.getModel();

        Assertions.assertEquals(model.get("suburb"), suburb);
        Assertions.assertEquals(model.get("city"), city);
    }
}
