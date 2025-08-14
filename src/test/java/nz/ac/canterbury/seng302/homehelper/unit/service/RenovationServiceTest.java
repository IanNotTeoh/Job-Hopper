package nz.ac.canterbury.seng302.homehelper.unit.service;

import jakarta.persistence.EntityManager;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
@Import(RenovationService.class)
class RenovationServiceTest {
    private static RenovationRecord renovationRecord;

    private RenovationService renovationService;
    private JobService jobService;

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

    @BeforeEach
    void setUp() {
        RoomRepository mockRoomRepo = mock(RoomRepository.class);
        RenovationRepository mockRenovationRepo = mock(RenovationRepository.class);
        renovationService = new RenovationService(mockRenovationRepo, mockRoomRepo, mock(JobRepository.class), mock(EntityManager.class), mock(JobPostingRepository.class));
        renovationRecord = new RenovationRecord("Test Renovation", "Testing rooms", null);
    }

    @ParameterizedTest
    @MethodSource("ValidRoomInput")
    void CreateRooms_ValidInput_NoErrors(List<Object> rooms) {
        assertDoesNotThrow(() -> renovationService.createRooms(rooms, renovationRecord));
    }

    @ParameterizedTest
    @MethodSource("InvalidRoomInput")
    void CreateRooms_InvalidInput_ThrowsException(List<Object> rooms) {
        assertThrows(IllegalArgumentException.class, () -> renovationService.createRooms(rooms, renovationRecord));
    }
}