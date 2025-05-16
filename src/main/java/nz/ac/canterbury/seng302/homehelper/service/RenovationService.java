package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator.*;

/**
 * Service class for RenovationRecord, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRepository}, see the @link{Autowired} annotation below
 */
@Service
public class RenovationService {
    private static final Pattern[] DATE_PATTERNS = new Pattern[]{dateRegexWithDash, dateRegexWithSlash, dateRegexWithDot};
    private final RenovationRepository renovationRepository;
    private final RoomRepository roomRepository;
    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;

    @Autowired
    public RenovationService(RenovationRepository renovationRepository, RoomRepository roomRepository, TaskRepository taskRepository, TagRepository tagRepository) {
        this.renovationRepository = renovationRepository;
        this.roomRepository = roomRepository;
        this.taskRepository = taskRepository;
        this.tagRepository = tagRepository;
    }

    public RenovationRecord addRenovationRecord(RenovationRecord recordToBeSaved) {
        return renovationRepository.save(recordToBeSaved);
    }

    /**
     * Gets all user's RenovationRecords from persistence
     *
     * @param uid the user id of the user
     * @return all RenovationRecord by the user, empty list if no records are found
     */
    public List<RenovationRecord> getAllRenovationRecords(int uid) {
        Optional<List<RenovationRecord>> renovationRecords = this.renovationRepository.findAllRecordByUser((long) uid);
        return renovationRecords.orElse(new ArrayList<>());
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
     * @param renovationRecord The RenovationRecord to be saved in persistence.
     *
     * @return the RenovationRecord object that has been saved.
     */
    public RenovationRecord newRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        return renovationRepository.save(renovationRecord);
    }

    /**
     * Updates the name and description of the renovation record (not task or date)
     *
     * @param renovationRecord the record being updated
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
     * @param rooms            a list containing either String room names or  Room instances
     * @param renovationRecord the renovation record to which the rooms should be associated
     * @return a list of Room objects, either newly created or associated
     * that is used to assign it to the renovation
     * @throws IllegalArgumentException if an element in the list is neither
     *                                  a String nor a Room
     */
    public List<Room> createRooms(List<Object> rooms,
                                  RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setRoomsList(new ArrayList<>());
        List<Room> roomList = new ArrayList<>();
        if (rooms != null) {
            for (Object room : rooms) {
                if (room instanceof String roomName) {
                    Room newRoom = new Room(roomName, renovationRecord);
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
     */
    public void newRooms(List<Room> rooms) {
        for (Room room : rooms) {
            roomRepository.save(room);
        }
    }

    /**
     * Attempts to match various little endian date formats such as DD.MM.YYYY, DD/MM/YYYY, DD-MM-YYYY
     * as well as converting double-digit years and treating them as four digits. Eg 2/2/25 == 2/2/2025
     * the leap year edge case is checked for by LocalDate.of(year, month, day)
     * Any errors in the format will result in a null being returned to be handled by the validate function
     *
     * @param dateInput raw string input of date string
     * @return valid LocalDate or null if not.
     */
    public LocalDate returnFormattedLocalDate(String dateInput) {
        for (Pattern datePattern : DATE_PATTERNS) {
            if (datePattern.matcher(dateInput).matches()) {
                Matcher matcher = datePattern.matcher(dateInput);
                if (matcher.matches()) {
                    try {
                        int day = Integer.parseInt(matcher.group(1));
                        int month = Integer.parseInt(matcher.group(2));
                        int year = Integer.parseInt(matcher.group(3));
                        if (year <= 0 || year >= 100 && year < 1000) {
                            return null;
                        }
                        if (year < 100 && year > 0) {
                            year += 2000;
                        }
                        return LocalDate.of(year, month, day);
                    } catch (DateTimeException | IllegalArgumentException exception) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Creates a Task  with the provided details and associated rooms.
     *
     * <p>If a non-empty due date string is provided, it is parsed into a {@link Date} object using the format "dd/MM/yyyy".</p>
     *
     * @param taskName         The name of the task to be created.
     * @param taskDescription  A short description of the task.
     * @param taskRooms        A list of {@link Room} entities that this task is associated with.
     * @param dueDate          A string representing the due date in "dd/MM/yyyy" format; if empty or blank, no date is set.
     * @param renovationRecord The {@link RenovationRecord} that this task is linked to.
     * @throws ParseException If the dueDate string is provided but cannot be parsed into a valid date.
     */

    public Task createTask(String taskName, String taskDescription, List<Room> taskRooms, String dueDate, RenovationRecord renovationRecord) throws ParseException {
        LocalDate dateWithoutTime = returnFormattedLocalDate(dueDate);
        Task task = new Task(taskName, taskDescription, dateWithoutTime, renovationRecord);
        task.setRoomsList(taskRooms);
        return taskRepository.save(task);
    }

    /**
     * Finds all the task belonging to the renovation id.
     *
     * @param renovationId the renovation id to search for
     * @return List of Tasks, empty list if none found.
     */
    public List<Task> getRenovationTask(Long renovationId) {
        return taskRepository.findAllTasksByRecord(renovationId).orElse(new ArrayList<>());
    }

    /**
     * Finds the task that has the specified task ID.
     *
     * @param taskId the ID of the task that is to be searched.
     * @return the corresponding task, or null if it does not exist.
     */
    public Optional<Task> getOneTask(Long taskId) {
        return taskRepository.findById(taskId);
    }

    /**
     * Updates the information of the task in the repository
     *
     * @param task the task being updated
     */
    public void updateTask(Task task) throws IllegalArgumentException {
        taskRepository.save(task);
    }

    /**
     * Gets all rooms for a given renovation.
     *
     * @param renovationId the ID of the renovation
     * @return an Optional containing the list of rooms, or empty if none found
     */
    public Optional<List<Room>> getRoomsByRenovationId(Long renovationId) {
        return roomRepository.findAllRoomsByRenovationId(renovationId);
    }

    /**
     * Filters the rooms for a renovation by a list of room IDs.
     *
     * @param renovationId the ID of the renovation
     * @param taskRoomIds  the list of room IDs to include
     * @return a list of rooms whose IDs match the given taskRoomIds
     */
    public List<Room> getSelectedRooms(Long renovationId, List<Long> taskRoomIds) {
        List<Room> filteredRooms = new ArrayList<>();
        List<Room> allRooms = getRoomsByRenovationId(renovationId).get();
        if (taskRoomIds != null) {
            for (Room room : allRooms) {
                Long roomId = room.getId();
                if (taskRoomIds.contains(roomId)) {
                    filteredRooms.add(room);
                }
            }
        }
        return filteredRooms;
    }

    /**
     * Finds the IDs for each room associated to a task in a list, and returns them. This is used for the purpose of
     * being able to display the rooms in the way mandated by the add/edit task forms.
     *
     * @param renovationId the ID of the renovation
     * @param taskRooms    the list of rooms associated with the task
     * @return a list of Long IDs of the rooms
     */
    public List<Long> getRoomIds(Long renovationId, List<Room> taskRooms) {
        List<Long> roomIds = new ArrayList<>();
        List<Room> allRooms = getRoomsByRenovationId(renovationId).get();
        if (taskRooms != null) {
            for (Room room : allRooms) {
                if (taskRooms.contains(room)) {
                    roomIds.add(room.getId());
                }
            }
        }
        return roomIds;
    }

    /**
     * Gets a list of records named similarly to search string
     *
     * @param searchString the string used to find records with similar names
     * @param pageNo       page number
     * @param pageSize     the amount of records on each page
     * @return a list of similarly named records
     */
    public Page<RenovationRecord> getSimilarRecordNames(String searchString, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return renovationRepository.searchRenovationsBySimilarName(searchString, pageable);
    }

    public Tag getTag(int tagId) {
        Optional<Tag> tag = tagRepository.findById(tagId);
        return tag.orElse(null);
    }

    public void createTag(String name, RenovationRecord renovationRecord){
        tagRepository.save(new Tag(name, renovationRecord));
    }

    public void updateTag(Tag tag){
        tagRepository.save(tag);
    }
}