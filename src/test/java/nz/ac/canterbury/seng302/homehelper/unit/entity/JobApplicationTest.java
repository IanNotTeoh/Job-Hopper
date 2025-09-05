package nz.ac.canterbury.seng302.homehelper.unit.entity;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;


class JobApplicationTest {
    @Test
    void testJobApplicationMessage() {
        UserProfile user = new UserProfile("Mr Renovation", "Record", "testrecords@gmail.com", "1234Test!", BigDecimal.valueOf(50));
        JobApplication application = new JobApplication(user, "please hire me");
        assertEquals("please hire me", application.getApplicationMessage());
        application.setApplicationMessage(
                "Please");
        assertEquals("Please", application.getApplicationMessage());
    }

    @Test
    void testJobApplication_noMessage() {
        UserProfile user = new UserProfile("Mr Renovation", "Record", "testrecords@gmail.com", "1234Test!", BigDecimal.valueOf(50));
        JobApplication application = new JobApplication(user);
        assertNull(application.getApplicationMessage());
    }

}
