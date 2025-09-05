package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationServiceTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationService renovationService;
    private UserProfile validUser;
    private RenovationRecord renovationRecord;
    @Autowired
    private JobService jobService;

    @BeforeEach
    void setup() {
        validUser = userRepository.save(new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!", BigDecimal.valueOf(50)));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));
    }

    @Test
    void testFetchRecordJob_RecordHasJob_JobIsFetched() throws Exception {
        jobService.createJob("Job 1", "This is Job 1", new ArrayList<>(), "22/03" +
                "/2090", renovationRecord);
        jobService.createJob("Job 2", "This is Job 2", new ArrayList<>(), "22/03" +
                "/2090", renovationRecord);
        List<Job> fetchedJob =
                jobService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertFalse(fetchedJob.isEmpty());
        Assertions.assertEquals("Job 1", fetchedJob.getFirst().getName());
        Assertions.assertEquals("This is Job 1", fetchedJob.getFirst().getDescription());
        Assertions.assertEquals("2090-03-22", fetchedJob.getFirst().getDueDate().toString());
        Assertions.assertEquals("2090-03-22", fetchedJob.getLast().getDueDate().toString());
        Assertions.assertEquals("Job 2", fetchedJob.getLast().getName());
        Assertions.assertEquals("This is Job 2", fetchedJob.getLast().getDescription());
    }

    @Test
    void testFetchRecordJob_RecordHasNoJob_NoJobIsFetched() {
        List<Job> fetchedJob =
                jobService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertTrue(fetchedJob.isEmpty());
    }

    @Test
    void createRoomList_AllRoomsAreNew_ListOfRoomsReturned() {
        List<Object> newRooms = new ArrayList<>();
        newRooms.add("Room 1");
        newRooms.add("Room 2");
        List<Room> createdRooms = renovationService.createRooms(newRooms, renovationRecord);
        Assertions.assertEquals("Room 1", createdRooms.getFirst().getName());
        Assertions.assertEquals("Room 2", createdRooms.getLast().getName());
    }

    @Test
    void createRoomList_SomeRoomsAreNew_ListOfRoomsReturned() {
        List<Object> newRooms = new ArrayList<>();
        newRooms.add("Room 1");
        newRooms.add(new Room("Not new Room", renovationRecord));
        List<Room> createdRooms = renovationService.createRooms(newRooms, renovationRecord);
        Assertions.assertEquals("Room 1", createdRooms.getFirst().getName());
        Assertions.assertEquals("Not new Room", createdRooms.getLast().getName());
    }

    @Test
    void getSelectedRooms_Room1Selected_ReturnedListOnlyContainsRoom1() {
        List<Object> newRooms = new ArrayList<>();
        newRooms.add("Room 1");
        newRooms.add("Room 2");
        addRoomsToRenovationRecord(newRooms);
        List<Long> selectedRoomIds = new ArrayList<>();
        selectedRoomIds.add(1L);
        List<Room> selectedRooms = renovationService.getSelectedRooms(renovationRecord.getRenovationId(), selectedRoomIds);
        Assertions.assertEquals("Room 1", selectedRooms.getFirst().getName());
    }

    private void addRoomsToRenovationRecord(List<Object> newRooms) {
        List<Room> createdRooms = renovationService.createRooms(newRooms, renovationRecord);
        renovationRecord.setRoomsList(createdRooms);
        renovationService.newRooms(createdRooms);
        renovationService.updateRenovationRecord(renovationRecord);
    }
}
