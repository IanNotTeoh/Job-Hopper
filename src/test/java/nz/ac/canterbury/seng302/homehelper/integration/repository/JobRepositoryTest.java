package nz.ac.canterbury.seng302.homehelper.integration.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class JobRepositoryTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private RenovationRepository renovationRepository;
    private RenovationRecord renovationRecord1;
    private RenovationRecord renovationRecord2;
    @Autowired
    private UserRepository userRepository;
    private UserProfile validUser;

    @BeforeEach
    void setup() {
        validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!", BigDecimal.valueOf(50));
        validUser = userRepository.save(validUser);
        renovationRecord1 = new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser);
        renovationRecord2 = new RenovationRecord("Bathroom Renovation", "Replaced sink", validUser);
        renovationRepository.save(renovationRecord1);
        renovationRepository.save(renovationRecord2);
    }

    @Test
    public void saveAndFindTask_WithValidDateAndRenovationRecord_ReturnsCorrectTask() throws Exception {
        String input = "1/31/44";
        SimpleDateFormat sdf = new SimpleDateFormat("M/d/yy");
        LocalDate date = sdf.parse(input).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Job jobTest = new Job("HOla", "hola description", date, renovationRecord1);
        jobRepository.save(jobTest);

        Optional<Job> jobFound = jobRepository.findById(jobTest.getJobId());

        assertTrue(jobFound.isPresent());
        assertEquals("HOla", jobFound.get().getName());
        assertEquals("hola description", jobFound.get().getDescription());
        assertEquals(date, jobFound.get().getDueDate());
    }
}
