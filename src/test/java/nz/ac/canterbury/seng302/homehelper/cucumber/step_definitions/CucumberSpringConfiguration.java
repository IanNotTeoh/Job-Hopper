package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.spring.CucumberContextConfiguration;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

@CucumberContextConfiguration
@AutoConfigureMockMvc
@SpringBootTest
public class CucumberSpringConfiguration {
    // This class is required to initialize Spring for Cucumber
    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private SessionValidator sessionValidator;
}
