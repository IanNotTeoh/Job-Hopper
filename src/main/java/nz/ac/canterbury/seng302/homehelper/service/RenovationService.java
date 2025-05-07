package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
     * Deletes a specified renovation record by a name for a user.
     *
     * @param recordId long ID of the renovation record to be deleted.
     */
    public void deleteRenovationRecord(long recordId) {
        roomRepository.deleteRoomsByRenovationId(recordId);
        renovationRepository.deleteRecordByUid(recordId);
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

    /**
     * Updates the name and description of the renovation record (not task or date)
     * @param renovationRecord the record being updated
     *                                                                                                 TODO: Make test for this
     */
    public void updateRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRepository.save(renovationRecord);
    }

    /**
     * Creates room entities form input list and they are associated with
     * the RenovationRecord
     * <p>
     * This method is designed to handle input where each item in the provided list can either be:
     * <ul>
     *     <li>A String, representing a new room name that we receive from the
     *     UI — a new  Room will be
     *     created for each string.</li>
     *     <li>An existing Room instance — which will be associated with the
     *     given  RenovationRecord.</li>
     * </ul>
     * The {@code renovationRecord}'s internal room list is cleared and replaced with the processed rooms.
     * If the input list contains any element that is neither a String nor a  Room, an
     * IllegalArgumentException is thrown.
     * </p>
     *
     * @param rooms             a list containing either String room names or  Room instances
     * @param renovationRecord  the renovation record to which the rooms should be associated
     * @return a list of Room objects, either newly created or associated
     * that is used to assign it to the renovation
     * @throws IllegalArgumentException if an element in the list is neither
     * a String nor a Room
     */
    public List<Room> createRooms(List<Object> rooms,
                                  RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setRoomsList(new ArrayList<>());
        List<Room> roomList = new ArrayList<>();
        if (rooms != null) {
            for (Object room : rooms) {
                if (room instanceof String roomName) {
                    Room newRoom = new Room(roomName,renovationRecord);
                    roomList.add(newRoom);
                } else if (room instanceof Room existingRoom) {
                    roomList.add(existingRoom);
                } else {
                    throw new IllegalArgumentException("Invalid room type");
                }
            }
        }
        return roomList;

    }

    /**
     * Saves each room in the list of rooms to room repository
     *

     */
    public void newRooms(List<Room> rooms) {
        for (Room room : rooms) {
            roomRepository.save(room);
        }
    }

    /**
     * Filters the room indices, so no duplicate rooms are added when room task is repopulated after error
     * @param taskRoomIndicesList list of selected rooms of a task
     * @return unique indices of task rooms
     */
    public  List<String> getUniqueTaskRoomIndices(List<String> taskRoomIndicesList) {
        if (taskRoomIndicesList != null) {
            return taskRoomIndicesList.stream()
                    .distinct()
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}