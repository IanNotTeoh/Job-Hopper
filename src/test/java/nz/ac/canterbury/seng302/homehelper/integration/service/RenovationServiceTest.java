package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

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
    private TaskService taskService;

    @BeforeEach
    void setup() {
        validUser = userRepository.save(new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!"));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));
    }

    @Test
    void testFetchRecordTask_RecordHasTask_TaskIsFetched() throws Exception {
        taskService.createTask("Task 1", "This is task 1", new ArrayList<>(), "22/03" +
                "/2090", renovationRecord);
        taskService.createTask("Task 2", "This is task 2", new ArrayList<>(), "22/03" +
                "/2090", renovationRecord);
        List<Task> fetchedTask =
                taskService.getRenovationTask(renovationRecord.getRenovationId());
        Assertions.assertFalse(fetchedTask.isEmpty());
        Assertions.assertEquals("Task 1", fetchedTask.getFirst().getName());
        Assertions.assertEquals("This is task 1", fetchedTask.getFirst().getDescription());
        Assertions.assertEquals("2090-03-22", fetchedTask.getFirst().getDueDate().toString());
        Assertions.assertEquals("2090-03-22", fetchedTask.getLast().getDueDate().toString());
        Assertions.assertEquals("Task 2", fetchedTask.getLast().getName());
        Assertions.assertEquals("This is task 2", fetchedTask.getLast().getDescription());
    }

    @Test
    void testFetchRecordTask_RecordHasNoTask_NoTaskIsFetched() {
        List<Task> fetchedTask =
                taskService.getRenovationTask(renovationRecord.getRenovationId());
        Assertions.assertTrue(fetchedTask.isEmpty());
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
