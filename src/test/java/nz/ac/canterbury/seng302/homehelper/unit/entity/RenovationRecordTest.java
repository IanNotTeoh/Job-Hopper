//package nz.ac.canterbury.seng302.homehelper.unit.entity;
//
//import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//public class RenovationRecordTest {
//
//    private static RenovationRecord renovationRecord;
//
//    @BeforeEach
//    public void CreateRenovationRecord() {
//        renovationRecord = new RenovationRecord("GarageRenovation", "Turning garage into a man cave", 1);
//    }
//
//    @Test
//    public void ConstructorTest() {
//        assertEquals("GarageRenovation", renovationRecord.getName());
//        assertEquals("Turning garage into a man cave", renovationRecord.getDescription());
//        assertEquals(1, renovationRecord.getUserId());
//        assertEquals(0, renovationRecord.getNumOfRooms());
//    }
//
//    @Test
//    public void SetRoomsTest() {
//        List<String> rooms = new ArrayList<>(Arrays.asList("Garage", "Bedroom", "Kitchen"));
//        renovationRecord.setRoomsList(rooms);
//        assertEquals(rooms, renovationRecord.getRooms());
//    }
//}