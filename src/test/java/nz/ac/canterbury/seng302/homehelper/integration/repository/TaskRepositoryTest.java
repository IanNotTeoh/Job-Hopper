package nz.ac.canterbury.seng302.homehelper.integration.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class TaskRepositoryTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private RenovationRepository renovationRepository;
    private RenovationRecord renovationRecord1;
    private RenovationRecord renovationRecord2;
    @Autowired
    private UserRepository userRepository;
    private UserProfile validUser;

    @BeforeEach
    void setup() {
        validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!");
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
        Date date = sdf.parse(input);

        Task taskTest = new Task("HOla", "hola description", date, renovationRecord1);
        taskRepository.save(taskTest);

        Optional<Task> taskFound = taskRepository.findById(taskTest.getTaskId());

        assertTrue(taskFound.isPresent());
        assertEquals("HOla", taskFound.get().getName());
        assertEquals("hola description", taskFound.get().getDescription());
        assertEquals(date, taskFound.get().getDueDate());
    }


}
