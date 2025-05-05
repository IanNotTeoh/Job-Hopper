package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for RenovationRecord, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRepository}, see the @link{Autowired} annotation below
 */
@Service
public class RenovationService {
    private final RenovationRepository renovationRepository;
    private final RoomRepository roomRepository;

    @Autowired
    public RenovationService(RenovationRepository renovationRepository, RoomRepository roomRepository) {
        this.renovationRepository = renovationRepository;
        this.roomRepository = roomRepository;

    }

    /**
     * Gets all user's RenovationRecords from persistence
     *
     * @param uid the user id of the user
     * @return all RenovationRecord by the user, empty list if no records are found
     */
    public List<RenovationRecord> getAllRenovationRecords(int uid) {
        Optional<List<RenovationRecord>> renovationRecords = this.renovationRepository.findAllRecordByUser((long) uid);
        return renovationRecords.orElse(new ArrayList<RenovationRecord>());
    }

    /**
     * Fetch renovation record by a name for a user
     *
     * @param name renovation record name
     * @param uid  uid
     * @return the renovation record, if none found, returns null
     */
    public RenovationRecord getRenovationRecord(String name, int uid) {
        Optional<RenovationRecord> renovationRecord = this.renovationRepository.findRecordByNameAndUid(name, (long) uid);
        return renovationRecord.orElse(null);
    }

    /**
     * Gets one specific RenovationRecord from persistence
     *
     * @param id int to uniquely identify a RenovationRecord
     * @return the requested RenovationRecord currently saved in persistence
     */
    public Optional<RenovationRecord> getOneRenovationRecord(int id) {
        return renovationRepository.findById(id);
    }

    /**
     * Adds a given RenovationRecord to persistence
     */
    public void newRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setCreatedTimestamp(LocalDateTime.now().toLocalDate());
        renovationRepository.save(renovationRecord);
    }

    public void updateRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRepository.save(renovationRecord);
    }

//    public ArrayList<Room> roomStringsToObjects(List<String> rooms) {
//        ArrayList<Room> roomList = new ArrayList<>();
//        if (!rooms.isEmpty()){
//            for (String room : rooms) {
//                roomList.add(new Room(room));
//            }
//        }
//        return roomList;
//    }
//
//    public ArrayList<String> getRenovationRooms(int id) {
//        RenovationRecord record = renovationRepository.findById(id).orElse(null);
//        if (record != null) {
//            List<Room> room = record.getRooms();
//            ArrayList<String> roomStrings = new ArrayList<>();
//            for (Room r : room) {
//                roomStrings.add(r.getName());
//
//            }
//            return roomStrings;
//        }
//        return null;
//
//
//    }

    public List<Room> createRooms(List<Object> rooms,
                                  RenovationRecord renovationRecord) {
        renovationRecord.setRoomsList(new ArrayList<>());
        List<Room> roomList = new ArrayList<>();
        if (rooms != null) {
        for (Object room : rooms) {
            if (room instanceof String roomName) {
                Room newRoom = new Room(roomName);
                newRoom.setRenovationRecord(renovationRecord);
                roomList.add(newRoom);
            } else if (room instanceof Room existingRoom){
                existingRoom.setRenovationRecord(renovationRecord);
                roomList.add(existingRoom);
            }
        }}
        return roomList;

    }
    public void newRooms(List<Room> rooms ) {
        for (Room room : rooms) {
            roomRepository.save(room);
        }
    }
}