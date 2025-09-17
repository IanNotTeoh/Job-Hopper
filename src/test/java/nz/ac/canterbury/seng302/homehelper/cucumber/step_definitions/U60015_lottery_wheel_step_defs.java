package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.SpinErrorResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinRequest;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.JackpotTransactionService;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60015_lottery_wheel_step_defs {
    private static final String JACKPOT_GLOBAL_KEY = "GLOBAL_JACKPOT";
    private static final BigDecimal JACKPOT_STARTING_VALUE = BigDecimal.valueOf(10000L);
    private static final int JACKPOT_INDEX = 0;
    private static final int ZERO_X_INDEX = 1;
    private static final int TWO_X_INDEX = 4;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SpinService spinService;
    @Autowired
    private DailyTicketService dailyTicketService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JackpotRepository jackpotRepository;
    @Autowired
    private JackpotTransactionService jackpotTransactionService;
    @Autowired
    private JobPostingService jobPostingService;
    @MockBean
    private SecureRandom mockedSecureRandom;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    @Autowired
    private NotificationsRepository notificationsRepository;
    private UserProfile testUser;
    private boolean awarded;
    private Long previousTickets;


    @Before("@lottery-wheel")
    public void setupMockMvc() {
        List<JobPosting> postings = jobPostingRepository.findAll();
        for (JobPosting posting : postings) {
            posting.setJobApplications(new ArrayList<>());
            jobPostingRepository.save(posting);
        }
        jobApplicationRepository.deleteAll();
        jobPostingRepository.deleteAll();

        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseGet(() -> jackpotRepository.saveAndFlush(new Jackpot(JACKPOT_STARTING_VALUE)));
        jackpot.setAmount(JACKPOT_STARTING_VALUE);
        jackpotRepository.save(jackpot);
    }

    @After("@lottery-wheel")
    public void cleanUpJobEntities() {
        notificationsRepository.deleteAll();
        List<JobPosting> postings = jobPostingRepository.findAll();
        for (JobPosting posting : postings) {
            posting.setJobApplications(new ArrayList<>());
            jobPostingRepository.save(posting);
        }
        jobApplicationRepository.deleteAll();
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
    }


    @Given("it is a new calendar day")
    public void it_is_a_new_calendar_day() {
        testUser = userRepository.save(
                new UserProfile("Test", "User", "test@example.com", "Password123!", BigDecimal.valueOf(0L))
        );
        testUser.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        testUser.setLevel(1);
        userRepository.save(testUser);
    }

    @When("I log in for the first time that day")
    public void iLogInForTheFirstTimeThatDay() {
        awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(testUser);
    }

    @Then("I automatically receive {long} free tickets")
    public void i_automatically_receive_free_tickets(Long numTickets) {
        UserProfile updatedUser = userRepository.findById(testUser.getUid()).orElseThrow();
        Assertions.assertThat(awarded).isTrue();
        Assertions.assertThat(updatedUser.getTicketBalance()).isEqualTo(numTickets);
        Assertions.assertThat(updatedUser.getLastDailyTicketDate()).isEqualTo(LocalDate.now());
    }

    @Given("I have {long} points")
    public void i_have_x_points(Long points) {
        cucumberTestContext.currentUser.setPoints(BigDecimal.valueOf(points));
        cucumberTestContext.currentUser = userRepository.save(cucumberTestContext.currentUser);
    }

    @Given("I wagered {string} points")
    public void i_wagered_x_points(String points) {
        // takes in a string to mimic JS post req to Big Decimal conversion
        this.cucumberTestContext.currentWager = new BigDecimal(points);
    }

    @When("I rolled a 0x")
    public void i_rolled_a_0x() throws Exception {
        this.mockedSecureRandom = Mockito.mock(SecureRandom.class);
        when(mockedSecureRandom.nextInt(10000)).thenReturn(ZERO_X_INDEX);
        when(mockedSecureRandom.nextInt(1, 30)).thenReturn(ZERO_X_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);

        SpinRequest spinRequest = new SpinRequest(this.cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid());
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(spinRequest)))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I press spin")
    public void i_press_spin() throws Exception {
        SpinRequest spinRequest = new SpinRequest(this.cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid());
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(spinRequest)))
                .andReturn();
    }

    @When("I rolled a 2x")
    public void i_rolled_a_2x() throws Exception {
        this.mockedSecureRandom = Mockito.mock(SecureRandom.class);
        when(mockedSecureRandom.nextInt(10000)).thenReturn(TWO_X_INDEX);
        when(mockedSecureRandom.nextInt(1, 30)).thenReturn(TWO_X_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);

        SpinRequest spinRequest = new SpinRequest(this.cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid());
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(spinRequest)))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I rolled a jackpot")
    public void i_rolled_a_jackpot() throws Exception {
        this.mockedSecureRandom = Mockito.mock(SecureRandom.class);
        when(mockedSecureRandom.nextInt(10000)).thenReturn(JACKPOT_INDEX);
        when(mockedSecureRandom.nextInt(1, 30)).thenReturn(JACKPOT_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);

        SpinRequest spinRequest = new SpinRequest(this.cucumberTestContext.currentWager, cucumberTestContext.currentUser.getUid());
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(spinRequest)))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("the spin result is displayed as {string}")
    public void the_spin_result_is_displayed(String spinResultMessage) throws UnsupportedEncodingException, JsonProcessingException {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        SpinOutcomeResponse spinOutcomeResponse =
                objectMapper.readValue(responseJson, SpinOutcomeResponse.class);
        Assertions.assertThat(spinOutcomeResponse).isNotNull();
        Assertions.assertThat(spinOutcomeResponse.result()).isEqualTo(spinResultMessage);
    }

    @Then("my point balance is updated to {double}")
    public void my_point_balance_is_updated_to(Double updatedPoints) throws JsonProcessingException, UnsupportedEncodingException {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        SpinOutcomeResponse spinOutcomeResponse =
                objectMapper.readValue(responseJson, SpinOutcomeResponse.class);
        Assertions.assertThat(spinOutcomeResponse).isNotNull();
        Assertions.assertThat(spinOutcomeResponse.userPoints()).isEqualTo(BigDecimal.valueOf(updatedPoints).setScale(2, RoundingMode.UNNECESSARY));

        UserProfile user = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertThat(user).isNotNull();
        Assertions.assertThat(user.getPoints()).isEqualTo(BigDecimal.valueOf(updatedPoints).setScale(4, RoundingMode.UNNECESSARY));
    }

    @Then("{long} points are added to the jackpot pool")
    public void x_points_are_added_to_the_jackpot_pool(long lostPoints) {
        Assertions.assertThat(jackpotTransactionService.getCurrentJackpotAmount()).isEqualByComparingTo(BigDecimal.valueOf(lostPoints).add(JACKPOT_STARTING_VALUE));
    }

    @Given("the jackpot pool is currently {long} points")
    public void the_jackpot_is_currently_x_points(long jackpotPoints) {
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseGet(() -> jackpotRepository.saveAndFlush(new Jackpot(JACKPOT_STARTING_VALUE)));
        jackpot.setAmount(BigDecimal.valueOf(jackpotPoints));
        jackpotRepository.save(jackpot);
    }

    @Then("the jackpot pool resets to zero")
    public void jackpot_resets_to_zero() {
        Assertions.assertThat(jackpotTransactionService.getCurrentJackpotAmount()).isEqualTo(BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY));
    }

    @When("I navigate to the Rabbit Hole page")
    public void i_navigate_to_the_rabbit_hole_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        MockMvcRequestBuilders.get("/rabbit-hole/rabbit-roulette")
                                .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("the current jackpot prize pool amount is displayed")
    public void the_current_jackpot_prize_pool_amount_is_displayed() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        DecimalFormat decimalFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.US);
        decimalFormat.setMinimumFractionDigits(2);
        decimalFormat.setMaximumFractionDigits(2);
        Assertions.assertThat(modelAndView).isNotNull();
        Assertions.assertThat(modelAndView.getModel()).containsEntry("jackpotPoolAmount", decimalFormat.format(jackpotTransactionService.getCurrentJackpotAmount()));
    }

    @Given("I have {long} tickets")
    public void i_have_x_tickets(long ticketNumber) {
        UserProfile currentUser = cucumberTestContext.currentUser;
        currentUser.setTicketBalance(ticketNumber);
        cucumberTestContext.currentUser = userRepository.save(currentUser);
    }

    @Then("I see a spin error message in Json {string}")
    public void i_see_a_spin_error_message_in_json(String expectedMessage) throws UnsupportedEncodingException, JsonProcessingException {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        SpinErrorResponse spinErrorResponse =
                objectMapper.readValue(responseJson, SpinErrorResponse.class);
        Assertions.assertThat(spinErrorResponse).isNotNull();
        Assertions.assertThat(spinErrorResponse.errorMessage()).isEqualTo(expectedMessage);
    }

    @Then("one ticket is deducted from my account and my current balance is {long} tickets")
    public void one_ticket_deducted_from_my_account(long expectedBalance) throws JsonProcessingException, UnsupportedEncodingException {
        String responseJson = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        SpinOutcomeResponse spinOutcomeResponse =
                objectMapper.readValue(responseJson, SpinOutcomeResponse.class);
        Assertions.assertThat(spinOutcomeResponse).isNotNull();
        Assertions.assertThat(spinOutcomeResponse.userTicketBalance()).isEqualTo(expectedBalance);

        UserProfile user = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertThat(user).isNotNull();
        Assertions.assertThat(user.getTicketBalance()).isEqualTo(expectedBalance);
    }

    @And("I have been accepted")
    public void i_have_been_accepted() {
        cucumberTestContext.jobPostingByOtherUser.setJobWorkers(List.of(cucumberTestContext.currentUser));
        jobPostingService.updateJobPosting(cucumberTestContext.jobPostingByOtherUser);
    }

    @When("The job is marked as completed")
    public void the_job_is_marked_as_completed() throws Exception {
        previousTickets = cucumberTestContext.currentUser.getTicketBalance();
        when(sessionValidator.isUserLoggedIn(cucumberTestContext.otherUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(cucumberTestContext.otherUser.getUid(), cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId())).thenReturn(true);
        cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.post("/job/complete/" + cucumberTestContext.otherUser.getUid() +
                                "/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.otherUser.getUid() + "/job/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId()))
                .andReturn();
    }

    @Then("I receive a ticket")
    public void i_receive_a_ticket() {
        Assertions.assertThat(previousTickets).isZero();
        UserProfile currentUser = userRepository.findById(cucumberTestContext.currentUser.getUid()).orElse(null);
        Assertions.assertThat(currentUser).isNotNull();
        Assertions.assertThat(currentUser.getTicketBalance()).isEqualTo(1L);
    }

    @Then("I see that my current points balance is {long}")
    public void i_see_my_current_points_displayed(long expectedPoints) {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertThat(modelAndView).isNotNull();
        Assertions.assertThat(modelAndView.getModel()).containsEntry("pointBalance", BigDecimal.valueOf(expectedPoints).setScale(2, RoundingMode.UNNECESSARY));
    }

    @Then("I see that my current ticket balance is {long}")
    public void i_see_my_current_tickets_displayed(long expectedTicketBalance) {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertThat(modelAndView).isNotNull();
        Assertions.assertThat(modelAndView.getModel()).containsEntry("ticketBalance", expectedTicketBalance);
    }
}
