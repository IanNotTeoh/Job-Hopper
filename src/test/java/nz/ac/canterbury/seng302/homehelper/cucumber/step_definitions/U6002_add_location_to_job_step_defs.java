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
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6002_add_location_to_job_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobService jobService;
    private MvcResult mvcResult;
    private MvcResult addJobPage;
    private MockMvc mockMvc;
    @Autowired
    private SessionValidator sessionValidator;

    @Autowired
    private CucumberTestContext cucumberTestContext;
    private String jobName;
    private String jobDescription;
    private String dueDate;
    private String city;
    private String suburb;

    @Before
    public void setupMockMvc() {
        userRepository.deleteAll();

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @When("I supply a valid suburb {string} and valid city {string}")
    public void iSupplyAValidSuburbAndValidCity(String suburb, String city) {
        this.city = city;
        this.suburb = suburb;
    }

    @When("I click create")
    public void iClickCreate() throws Exception {
        jobName = "test job name";
        jobDescription = "test job description";
        dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        cucumberTestContext.mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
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
        this.city = null;
        this.suburb = suburb;
    }

    @When("I supply an invalid suburb {string} and a valid city {string}")
    public void iSupplyAnInvalidSuburbSuburbAndAValidCityCity(String suburb, String city) {
        this.city = city;
        this.suburb = suburb;
    }

    @When("I supply a valid suburb {string} and an invalid city {string}")
    public void iSupplyAValidSuburbSuburbAndAnInvalidCityCity(String suburb, String city) {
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

    @Given("I create a renovation record with a location")
    public void i_create_a_renovation_record_with_a_location() {
        Location jobLocation = new Location();
        //TODO: WIP wait until T2 merged before finishing this
    }

    @When("I navigate to the add job form")
    public void i_navigate_to_the_add_job_form() throws Exception {
        addJobPage = mockMvc.perform(get("/renovation/{id}/job/new/{recordId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.currentRenovation.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob.html"))
                .andReturn();
    }

    @Then("the job contains the suburb and the city of the job’s renovation record by default.")
    public void the_job_contains_the_suburb_and_the_city_of_the_job_s_renovation_record_by_default() {
        ModelAndView modelAndView = addJobPage.getModelAndView();
        Assertions.assertNotNull(modelAndView); // safety check

        Map<String, Object> model = modelAndView.getModel();
        Location renovationLocation = cucumberTestContext.currentRenovation.getLocation();

        Assertions.assertEquals(model.get("suburb"), renovationLocation.getSuburb());
        Assertions.assertEquals(model.get("city"), renovationLocation.getCity());
    }
}
