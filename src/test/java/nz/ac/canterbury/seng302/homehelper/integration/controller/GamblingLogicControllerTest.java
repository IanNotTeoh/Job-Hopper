package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.controller.GamblingLogicController;
import nz.ac.canterbury.seng302.homehelper.record.SpinErrorResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinRequest;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Random;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.NOT_LOGGED_IN;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class GamblingLogicControllerTest {
    Random random = new Random();
    @Autowired
    private GamblingLogicController gamblingLogicController;
    @MockBean
    private JavaMailSender mailSender;
    @Autowired
    private ObjectMapper objectMapper;
    private MockMvc mockMvc;
    @MockBean
    private SessionValidator sessionValidator;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(gamblingLogicController).build();
    }

    @Test
    void TestSpin_UserNotLoggedIn_ErrorReturned() throws Exception {
        SpinRequest spinRequest = new SpinRequest(BigDecimal.valueOf(50L), random.nextLong(50L, 100L));
        MvcResult mvcResult = mockMvc.perform(post("/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(spinRequest)))
                .andReturn();

        String responseJson = mvcResult.getResponse().getContentAsString();
        SpinErrorResponse spinErrorResponse =
                objectMapper.readValue(responseJson, SpinErrorResponse.class);
        Assertions.assertThat(spinErrorResponse).isNotNull();
        Assertions.assertThat(spinErrorResponse.errorMessage()).isEqualTo(NOT_LOGGED_IN);
    }
}
