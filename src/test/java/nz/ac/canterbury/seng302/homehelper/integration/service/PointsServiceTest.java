package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PointsServiceTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;

    private UserProfile userProfile;

    @BeforeEach
    void setup() {
        userProfile = new UserProfile("Smith", "John", "john.smith@example.com", "Password123!", 50L);
    }

    @Test
    void testChangingUserPoints_valueIsPositive_pointsChangePositivelyAsExpected() {

    }

    @Test
    void testChangingUserPoints_valueIsNegative_pointsChangeNegativelyAsExpected() {

    }

    @Test
    void testChangingUserPoints_valueIsZero_pointsDontChange() {

    }

    @Test
    void testCompletionDistributingPoints_postingIsValidAndCompleted_workersReceivePoints() {

    }

    @Test
    void testCompletionDistributingPoints_postingIsNotCompleted_pointsNotDistributed() {

    }

    @Test
    void testCompletionDistributingPoints_postingIsNull_pointsNotDistributed() {

    }

    @Test
    void testCompletionDistributingPoints_postingHasNoWorkers_pointsSetToZero() {

    }
}
