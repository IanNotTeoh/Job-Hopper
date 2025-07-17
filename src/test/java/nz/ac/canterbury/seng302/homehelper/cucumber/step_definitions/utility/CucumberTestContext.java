package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility;

import io.cucumber.spring.ScenarioScope;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class CucumberTestContext {
    public UserProfile currentUser;
    public RenovationRecord currentRenovation;
    public Job currentJob;

    public void clear() {
        currentUser = null;
        currentRenovation = null;
        currentJob = null;
    }
}
