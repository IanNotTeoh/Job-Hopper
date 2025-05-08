package nz.ac.canterbury.seng302.homehelper.unit.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Import;

import java.text.ParseException;

import java.util.*;
import java.util.stream.Stream;


import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
@Import(RenovationService.class)
public class RenovationServiceTest {

    private static RenovationRecord renovationRecord;

    @Mock
    private TaskRepository taskRepository;

    private RenovationService renovationService;


    @BeforeEach
    public void setUp() {
        RoomRepository mockRoomRepo = mock(RoomRepository.class);
        RenovationRepository mockRenovationRepo = mock(RenovationRepository.class);
        TaskRepository mockTaskRepo = mock(TaskRepository.class);
        renovationService = new RenovationService(mockRenovationRepo, mockRoomRepo, mockTaskRepo); // ❌ this breaks the mock
        renovationRecord = new RenovationRecord("Test Renovation", "Testing rooms", null);
    }


    static Stream<Arguments> ValidRoomInput() {
        return Stream.of(
                Arguments.of(new ArrayList<>(Arrays.asList("Kitchen", "Lounge"))),
                Arguments.of(Arrays.asList(new Room("ROOM1", renovationRecord), new Room(
                        "ROOM2", renovationRecord))),
                Arguments.of(Arrays.asList(new Room("ROOM1", renovationRecord), new Room(
                        "ROOM2", renovationRecord), "Potato Room"))
        );
    }

    static Stream<Arguments> InvalidRoomInput() {
        return Stream.of(
                Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3))),
                Arguments.of(new ArrayList<>(Arrays.asList(renovationRecord, "hola")))
        );
    }

    @ParameterizedTest
    @MethodSource("ValidRoomInput")
    public void CreateRooms_ValidInput_NoErrors(List<Object> rooms) {
        assertDoesNotThrow(() -> renovationService.createRooms(rooms, renovationRecord));
    }

    @ParameterizedTest
    @MethodSource("InvalidRoomInput")
    public void CreateRooms_InvalidInput_ThrowsException(List<Object> rooms) {
        assertThrows(IllegalArgumentException.class, () -> renovationService.createRooms(rooms, renovationRecord));
    }

    @Test
    public void crateTask_WithDate_Error() {
        String taskName = "Destroy Room";
        String taskDescription = "Test Description";
        String dueDate = "  f"; // malformed input

        List<Room> rooms = Arrays.asList(
                new Room("ROOM1", renovationRecord),
                new Room("ROOM2", renovationRecord)
        );

        assertThrows(ParseException.class, () ->
                renovationService.createTask(taskName, taskDescription, rooms, dueDate, renovationRecord));
    }
}
