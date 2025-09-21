package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.ClickTileRequest;
import nz.ac.canterbury.seng302.homehelper.record.InvalidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
import java.util.UUID;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CarrotCacheControllerTest {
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
    @Autowired
    private CarrotGameRepository carrotGameRepository;


    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    public MvcResult wagerForUser(BigDecimal wagerAmount, Long userId) throws Exception {
        CarrotCacheWagerRequest wagerRequest = new CarrotCacheWagerRequest(wagerAmount, userId);
        return mockMvc.perform(post("/carrot-wager").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wagerRequest)))
                .andReturn();
    }

    @Test
    void TestUserValidation_UserNotLoggedIn_ReturnedUserErrorMessage() throws Exception {
        UserProfile user = userRepository.save(createUserProfile());
        String responseJson = wagerForUser(BigDecimal.ONE, user.getUid()).getResponse().getContentAsString();
        InvalidCarrotWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidCarrotWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(NOT_LOGGED_IN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.99", "1.001", "-1", "1.000"})
    void TestWagerValidation_WagerIsInvalidFormat_ReturnedInvalidWagerMessage(String wagerString) throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(1L);
        saveUser(user);
        String responseJson = wagerForUser(new BigDecimal(wagerString), user.getUid()).getResponse().getContentAsString();
        InvalidCarrotWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidCarrotWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(INVALID_WAGER_TYPE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"100"})
    void TestWagerValidation_WagerIsTooLarge_ReturnedWagerTooLargeMessage(String wagerString) throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(1L);
        saveUser(user);
        String responseJson = wagerForUser(new BigDecimal(wagerString), user.getUid()).getResponse().getContentAsString();
        InvalidCarrotWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, InvalidCarrotWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.errorMessage()).isEqualTo(WAGER_TOO_LARGE_ERROR);
    }

    @Test
    void TestWagerDeduction_ValidWager_WagerAmountDeductedFromPointBalance() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(1L);
        BigDecimal pointsBefore = user.getPoints();
        BigDecimal wagerAmount = new BigDecimal("49");
        saveUser(user);
        String responseJson = wagerForUser(wagerAmount, user.getUid()).getResponse().getContentAsString();
        ValidCarrotWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, ValidCarrotWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.userPointBalance().setScale(4, RoundingMode.UNNECESSARY)).isEqualByComparingTo(pointsBefore.subtract(wagerAmount));
    }

    @Test
    void TestTicketDeduction_ValidWager_TicketDeductedFromTicketBalance() throws Exception {
        UserProfile user = createUserProfile();
        user.setTicketBalance(1L);
        Long ticketBefore = user.getTicketBalance();
        saveUser(user);
        String responseJson = wagerForUser(BigDecimal.TEN, user.getUid()).getResponse().getContentAsString();
        ValidCarrotWagerResponse wagerErrorResponse =
                objectMapper.readValue(responseJson, ValidCarrotWagerResponse.class);
        Assertions.assertThat(wagerErrorResponse).isNotNull();
        Assertions.assertThat(wagerErrorResponse.userTicketBalance()).isEqualTo(ticketBefore - 1);
    }

    @Test
    void gameNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(post("/carrot-wager/{gameId}/click",id).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString((new ClickTileRequest(1))))).andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.errorMessage").value(
                                        "Game " +
                                        "not found"));
    }

    @Test
    void userNotLoggedIn_returns401() throws Exception {
        UserProfile user =createUserProfile();
        UserProfile owner = userRepository.save(user);
        CarrotGame game = carrotGameRepository.save(new CarrotGame(owner, BigDecimal.TEN, 10));
        mockMvc.perform(post("/carrot-wager/{gameId}/click", game.getId())
                        .with(csrf())
                        .with(user("someoneelse@site.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ClickTileRequest(1))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorMessage").value("Please login first"));
    }

    @Test
    void tileClickOutOfBound_returns400() throws Exception {
        UserProfile user = createUserProfile();
        saveUser(user);
        CarrotGame game = carrotGameRepository.save(new CarrotGame(user,
                BigDecimal.TEN, 10));
        mockMvc.perform(post("/carrot-wager/{gameId}/click", game.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString((new ClickTileRequest(100))))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value(
                        "Tile index must " +
                                "be between 1 and 25"));
    }




}

