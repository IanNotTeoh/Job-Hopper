package nz.ac.canterbury.seng302.homehelper.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.ValidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.LuckyWarrenService;
import org.assertj.core.api.Assertions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

@SpringBootTest
public class LuckyWarrenServiceIntegrationTest {

    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal USER_POINTS = BigDecimal.valueOf(50L);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @SpyBean
    private LuckyWarrenService luckyWarrenService;
    @MockBean
    private JavaMailSender mailSender;

    private List<Integer> selectedNumbers = List.of(1, 2, 3);

    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    private void saveUserWithValidPointsAndTickets(UserProfile user){
        user.setTicketBalance(1L);
        user.setPoints(BigDecimal.valueOf(100L));
        saveUser(user);
    }

    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    @Test
    void TestWagerDeduction_ValidWagerPlayRound_CorrectPointsAddedToPointBalance() throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        BigDecimal pointsBefore = user.getPoints();
        BigDecimal wagerAmount = new BigDecimal("49");

        LuckyWarrenWagerRequest wagerRequest = new LuckyWarrenWagerRequest(wagerAmount, user.getUid(), selectedNumbers);
        ValidLuckyWarrenWagerResponse validWagerResponse = luckyWarrenService.playRound(wagerRequest);
        Assertions.assertThat(validWagerResponse).isNotNull();

        BigDecimal actual = validWagerResponse.userPointBalance();
        BigDecimal expected = pointsBefore.subtract(wagerAmount);
        Assertions.assertThat(actual).isGreaterThanOrEqualTo(expected);
    }

    static Stream<Arguments> rangeOfValidSelectedNumbers() {
        return Stream.of(
                Arguments.of(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)),
                Arguments.of(List.of(4, 5, 6)),
                Arguments.of(List.of(23, 34, 1, 6, 3, 17)),
                Arguments.of(List.of(8, 3, 5, 7, 3, 12))
        );
    }

    @ParameterizedTest
    @MethodSource("rangeOfValidSelectedNumbers")
    void TestPlayRound_ValidInputs_SystemDrawsTenNumbers(List<Integer> userSelectedNumbers) throws Exception {
        UserProfile user = createUserProfile();
        saveUserWithValidPointsAndTickets(user);
        String wagerString = "50";
        selectedNumbers = userSelectedNumbers;
        LuckyWarrenWagerRequest wagerRequest = new LuckyWarrenWagerRequest(new BigDecimal(wagerString), user.getUid(), selectedNumbers);
        ValidLuckyWarrenWagerResponse validWagerResponse = luckyWarrenService.playRound(wagerRequest);

        Assertions.assertThat(validWagerResponse.drawnSystemNumbers().size()).isEqualTo(10);
    }
    // test set of integers
    // matched numbers test and size
    // test multiplier with mocks
    // winning tests
}
