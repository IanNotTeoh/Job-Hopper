package nz.ac.canterbury.seng302.homehelper.unit.entity;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

public class RenovationRecordTest {

    private static RenovationRecord renovationRecord;
    private UserProfile mockUserProfile;

    @BeforeEach
    public void CreateRenovationRecord() {
        mockUserProfile = mock(UserProfile.class);
        renovationRecord = new RenovationRecord("GarageRenovation", "Turning garage into a man cave", mockUserProfile);
    }

    @Test
    public void ConstructorTest() {
        assertEquals("GarageRenovation", renovationRecord.getName());
        assertEquals("Turning garage into a man cave", renovationRecord.getDescription());
        assertEquals(mockUserProfile, renovationRecord.getUserProfile());
        assertEquals(0, renovationRecord.getNumOfRooms());
    }

    @Test
    public void SetRoomsTest() {
        List<Room> rooms = new ArrayList<>(Arrays.asList(new Room("Garage",renovationRecord),
                new Room("Bedroom",renovationRecord),
                new Room("Kitchen",renovationRecord)));
        renovationRecord.setRoomsList(rooms);
        assertEquals(rooms, renovationRecord.getRooms());
    }
}