package nz.ac.canterbury.seng302.homehelper.cucumber;

import io.cucumber.junit.platform.engine.Constants;
import io.cucumber.spring.CucumberContextConfiguration;
import nz.ac.canterbury.seng302.homehelper.HomeHelperApplication;
import nz.ac.canterbury.seng302.homehelper.service.LuckyWarrenService;
import nz.ac.canterbury.seng302.homehelper.service.ProfanityService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.platform.suite.api.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.TestPropertySource;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameters({
        @ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "nz.ac.canterbury.seng302.homehelper.cucumber"),
        @ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME, value = "pretty, html:target/cucumber-report/cucumber.html"),
        @ConfigurationParameter(key = Constants.PLUGIN_PUBLISH_QUIET_PROPERTY_NAME, value = "true")
})

@CucumberContextConfiguration
@SpringBootTest(classes = HomeHelperApplication.class)
@TestPropertySource("classpath:application-test.properties")
@AutoConfigureMockMvc
public class RunCucumberTest {
    @MockBean
    private SessionValidator sessionValidator;
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private ProfanityService profanityService;
    @SpyBean
    private LuckyWarrenService luckyWarrenService;
}