package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.ProfanityService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.StepUtils.parseCsv;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6005_add_tags_to_job_step_defs {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private ProfanityService profanityService;
    @Autowired
    private JobService jobService;
    private List<String> returnedTags;

    @Before
    public void setupMockMvc() {
        userRepository.deleteAll();
        when(profanityService.containsProfanity(Mockito.anyString())).thenReturn(false);
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedInCheckinItsOwnData(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }


    @Given("the job has the tags {string}")
    public void the_job_has_the_tags(String csvTags) {
        List<String> tagNames = parseCsv(csvTags);
        for (String tagName : tagNames) {
            Tag tag = jobService.getTagByName(tagName.toLowerCase());
            jobService.addTagToJob(tag, cucumberTestContext.currentJob);
        }
    }

    @When("I start typing {string} into the tag field")
    public void i_start_typing_into_the_tag_field(String tagSearchString) throws Exception {
        String jsonTagResponse = mockMvc.perform(get("/job/{id}/{jobId}/tags", cucumberTestContext.currentUser.getUid(), cucumberTestContext.currentJob.getJobId())
                        .param("q", tagSearchString))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn()
                .getResponse()
                .getContentAsString();
        this.returnedTags = objectMapper.readValue(jsonTagResponse, new TypeReference<List<String>>() {
        });
    }

    @When("I want to add the tag {string}")
    public void i_want_to_add_the_tag(String tagToAdd) throws Exception {
        cucumberTestContext.currentMvcResult = performAddTagRequest(tagToAdd);
        updateJobContext();
    }

    private void updateJobContext() {
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
    }

    @When("I see the autocomplete suggestions and click the suggestion {string}")
    public void i_click_the_autocomplete_suggestion(String tagAutoCompleteSuggestion) throws Exception {
        performAddTagRequest(tagAutoCompleteSuggestion);
        updateJobContext();
    }

    @When("I click on a little x next to the tag {string}")
    public void i_click_on_the_x_next_to_the_tag(String tagToDelete) throws Exception {
        String tagIdToDeleteFromJob = jobService.getTagByName(tagToDelete).getTagId().toString();
        mockMvc.perform(post("/job/delete-tag/{id}/{jobId}", cucumberTestContext.currentUser.getUid(), cucumberTestContext.currentJob.getJobId())
                        .param("tagId", tagIdToDeleteFromJob)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Tag association deleted successfully."));
        updateJobContext();
    }

    @Then("then there is auto completion showing the existing tags {string} that match my input.")
    public void the_auto_completion_shows_existing_tags_matching_my_input(String expectedTagResults) {
        List<String> expectedTagResultsList = parseCsv(expectedTagResults);
        Assertions.assertThat(returnedTags).containsExactlyInAnyOrderElementsOf(expectedTagResultsList);
    }

    @Then("I can see that the job has the tags {string}")
    public void i_can_see_that_the_job_has_the_tags(String csvTags) {
        List<String> tagNames = parseCsv(csvTags);
        System.out.println("SIZE OF TAG LIST" + cucumberTestContext.currentJob.getTags().size());
        List<String> jobTagNames = cucumberTestContext.currentJob.getTags().stream()
                .map(Tag::getName)
                .toList();
        Assertions.assertThat(jobTagNames).containsExactlyInAnyOrderElementsOf(tagNames);
    }

    private MvcResult performAddTagRequest(String tagToAdd) throws Exception {
        return mockMvc.perform(post("/job/add-tag/{id}/{jobId}", cucumberTestContext.currentUser.getUid(), cucumberTestContext.currentJob.getJobId())
                        .param("name", tagToAdd)
                        .with(csrf()))
                .andReturn();
    }

    @Then("the tag {string} is removed from the job")
    public void the_tag_is_removed_from_job(String tagName) {
        List<Tag> jobTags = cucumberTestContext.currentJob.getTags();
        Boolean tagIsPresent = jobTags.stream().anyMatch(tag -> tag.getName().equals(tagName));
        Assertions.assertThat(tagIsPresent).isFalse();
    }

    @Then("the tag {string} still exists in the database")
    public void the_tag_still_exist_in_database(String tagName) {
        Assertions.assertThat(jobService.getTagByName(tagName)).isNotNull();
    }
}