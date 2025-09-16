package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility;

import io.cucumber.spring.ScenarioScope;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

@Component
@ScenarioScope
public class CucumberTestContext {
    public UserProfile currentUser;
    public RenovationRecord currentRenovation;
    public Job currentJob;
    public MvcResult currentMvcResult;
    public MvcResult previousMvcResult;
    public JobPosting postedJob;
    public JobPosting jobPostingByOtherUser;
    public UserProfile otherUser;
    public JobPosting oneOfManyOtherJobPosting;
    @Autowired
    public MockMvc mockMvc;
    public int testEmailCounter = 0;
    public Long ownerId;
    public Long applicantId;
    public BigDecimal currentWager;
}
