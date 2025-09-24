package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.InvalidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.ValidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Stream;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class LuckyWarrenControllerIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal USER_POINTS = BigDecimal.valueOf(50L);
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private JavaMailSender mailSender;
    private List<Integer> selectedNumbers = List.of(1, 2, 3);

    static Stream<Arguments> rangeOfValidSelectedNumbers() {
        return Stream.of(
                Arguments.of(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)),
                Arguments.of(List.of(4, 5, 6)),
                Arguments.of(List.of(23, 34, 1, 6, 3, 17)),
                Arguments.of(List.of(32, 3, 1)),
                Arguments.of(List.of(8, 29, 10)),
                Arguments.of(List.of(5, 20)),
                Arguments.of(List.of(6, 9, 17, 40, 2))
        );
    }

    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    private void saveUserWithValidPointsAndTickets(UserProfile user) {
        user.setTicketBalance(1L);
        user.setPoints(BigDecimal.valueOf(100L));
        saveUser(user);
    }

    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    public MvcResult wagerForUser(BigDecimal wagerAmount, Long userId, List<Integer> selectedNumbers) throws Exception {
        LuckyWarrenWagerRequest wagerRequest = new LuckyWarrenWagerRequest(wagerAmount, userId, selectedNumbers);
        return mockMvc.perform(post("/warren-wager").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    @Test
    void TestUserValidation_UserNotLoggedIn_ReturnedUserErrorMessage() throws Exception {
        UserProfile user = userRepository.save(createUserProfile());
        String responseJson = wagerForUser(BigDecimal.ONE, user.getUid(), selectedNumbers).getResponse().getContentAsString();
        InvalidLuckyWarrenWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(NOT_LOGGED_IN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.99", "1.001", "-1", "1.000"})
    void TestWagerValidation_WagerIsInvalidFormat_ReturnedInvalidWagerMessage(String wagerString) throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        String responseJson = wagerForUser(new BigDecimal(wagerString), user.getUid(), selectedNumbers).getResponse().getContentAsString();
        InvalidLuckyWarrenWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(INVALID_WAGER_TYPE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"100"})
    void TestWagerValidation_WagerIsTooLarge_ReturnedWagerTooLargeMessage(String wagerString) throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(1L);
        saveUser(user);
        String responseJson = wagerForUser(new BigDecimal(wagerString), user.getUid(), selectedNumbers).getResponse().getContentAsString();
        InvalidLuckyWarrenWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(WAGER_TOO_LARGE_ERROR);
    }

    @Test
    void TestTicketDeduction_ValidWager_TicketDeductedFromTicketBalance() throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        Long ticketBefore = user.getTicketBalance();
        String responseJson = wagerForUser(BigDecimal.TEN, user.getUid(), selectedNumbers).getResponse().getContentAsString();
        ValidLuckyWarrenWagerResponse validWagerResponse =
                objectMapper.readValue(responseJson, ValidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(validWagerResponse).isNotNull();
        Assertions.assertThat(validWagerResponse.userTicketBalance()).isEqualTo(ticketBefore - 1);
    }

    @Test
    void TestSelectedNumbersValidation_NoSelectedNumbers_ReturnedNoSelectedNumbersMessage() throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        String wagerString = "50";
        selectedNumbers = List.of();
        String responseJson = wagerForUser(new BigDecimal(wagerString), user.getUid(), selectedNumbers).getResponse().getContentAsString();
        InvalidLuckyWarrenWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(INSUFFICIENT_WARREN_SELECTION);
    }

    @Test
    void TestSelectedNumbersValidation_MaxSelectedNumbers_ReturnedMaxSelectedNumbersMessage() throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        String wagerString = "50";
        selectedNumbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        String responseJson = wagerForUser(new BigDecimal(wagerString), user.getUid(), selectedNumbers).getResponse().getContentAsString();
        InvalidLuckyWarrenWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(MAX_WARREN_SELECTION_REACHED);
    }

    @ParameterizedTest
    @MethodSource("rangeOfValidSelectedNumbers")
    void TestWagerDeduction_ValidWagerPlayRound_CorrectResponseValues(List<Integer> userSelectedNumbers) throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        BigDecimal pointsBefore = user.getPoints();
        BigDecimal wagerAmount = new BigDecimal("49");

        String responseJson = wagerForUser(wagerAmount, user.getUid(), userSelectedNumbers).getResponse().getContentAsString();
        ValidLuckyWarrenWagerResponse validWagerResponse =
                objectMapper.readValue(responseJson, ValidLuckyWarrenWagerResponse.class);
        Assertions.assertThat(validWagerResponse).isNotNull();

        UserProfile userAfter = userRepository.findById(user.getUid()).orElseThrow();
        BigDecimal pointsAfter = userAfter.getPoints();

        assertEquals(0, validWagerResponse.userPointBalance()
                .compareTo(pointsAfter.setScale(0, RoundingMode.FLOOR)));

        // points change
        BigDecimal difference = pointsAfter.subtract(pointsBefore).setScale(0, RoundingMode.FLOOR);
        BigDecimal responseDifference = validWagerResponse.userPointBalance()
                .subtract(pointsBefore).setScale(0, RoundingMode.FLOOR);
        assertEquals(0, difference.compareTo(responseDifference));

        // ticket decrement
        Assertions.assertThat(validWagerResponse.userTicketBalance()).isEqualTo(0L);
        Assertions.assertThat(userAfter.getTicketBalance()).isEqualTo(0L);
    }
}