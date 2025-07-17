package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.EntityManager;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private final TagRepository tagRepository;
    private final JobRepository jobRepository;
    private final EntityManager entityManager;
    Logger logger = LoggerFactory.getLogger(RenovationService.class);


    @Autowired
    public RenovationService(RenovationRepository renovationRepository, RoomRepository roomRepository, TagRepository tagRepository, JobRepository jobRepository, EntityManager entityManager) {
        this.renovationRepository = renovationRepository;
        this.roomRepository = roomRepository;
        this.tagRepository = tagRepository;
        this.jobRepository = jobRepository;
        this.entityManager = entityManager;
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
     * EntityManager.flush is used to make sure each transaction before it is persisted
     * then .clear() is the built-in handler for orphan removal
     * <p>
     * tbh this is not exactly "transactional" which means there is no recovery if the
     * query fails halfway....but oh well
     *
     * @param recordId long ID of the renovation record to be deleted.
     */
    @Transactional
    public void deleteRenovationRecord(long recordId) {
        RenovationRecord renovationRecord = renovationRepository.findById(recordId).orElse(null);
        if (renovationRecord == null) return;

        for (Job job : renovationRecord.getJobs()) {
            job.getRooms().clear();
            jobRepository.save(job);
        }
        entityManager.flush();
        renovationRecord.getJobs().clear();
        renovationRecord.getRooms().clear();
        entityManager.flush();
        renovationRepository.deleteRecordByUid(recordId);
    }

    /**
     * Made by ChaGPT, safely removes the rooms from jobs if they need to be deleted
     *
     * @param renovationRecord the record being edited
     * @param incomingRooms    the list of string/room object
     */
    @Transactional
    public void updateRoomsSafely(RenovationRecord renovationRecord, List<Object> incomingRooms) {
        List<Room> newRoomList = createRooms(incomingRooms, renovationRecord);

        List<Room> toRemove = new ArrayList<>();
        for (Room existing : renovationRecord.getRooms()) {
            if (newRoomList.stream().noneMatch(r -> Objects.equals(r.getId(), existing.getId()))) {
                // Job is not in the new list — disconnect it from jobs
                for (Job job : renovationRecord.getJobs()) {
                    job.getRooms().removeIf(r -> Objects.equals(r.getId(), existing.getId()));
                }
                toRemove.add(existing);
            }
        }

        // Remove deleted rooms from renovation
        renovationRecord.getRooms().removeAll(toRemove);

        // Add or keep existing
        for (Room newRoom : newRoomList) {
            if (!renovationRecord.getRooms().contains(newRoom)) {
                renovationRecord.getRooms().add(newRoom);
            }
        }
        updateRenovationRecord(renovationRecord);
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
     *
     * @param renovationRecord The RenovationRecord to be saved in persistence.
     * @return the RenovationRecord object that has been saved.
     */
    public RenovationRecord newRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        return renovationRepository.save(renovationRecord);
    }

    /**
     * Updates the name and description of the renovation record (not job or date)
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
        for (Pattern pattern : DATE_PATTERNS) {
            Matcher matcher = pattern.matcher(dateInput);
            if (!matcher.matches()) continue;

            return parseDateFromMatcher(matcher);
        }
        return null;
    }

    /**
     * Returns a locale date object for the given the Matcher for that date
     *
     * @param matcher The Matcher to extract the date format from
     * @return {@link LocalDate} object
     */
    private LocalDate parseDateFromMatcher(Matcher matcher) {
        try {
            int day = Integer.parseInt(matcher.group(1));
            int month = Integer.parseInt(matcher.group(2));
            int year = Integer.parseInt(matcher.group(3));

            if (!isValidYear(year)) return null;
            if (year < 100) year += 2000;

            return LocalDate.of(year, month, day);
        } catch (DateTimeException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Returns true if the year is a valid year
     *
     * @param year integer year to validate
     * @return true if the year is >= 1000
     */
    private boolean isValidYear(int year) {
        return !(year <= 0 || (year >= 100 && year < 1000));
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
     * @param jobRoomIds   the list of room IDs to include
     * @return a list of rooms whose IDs match the given jobRoomIds
     */
    public List<Room> getSelectedRooms(Long renovationId, List<Long> jobRoomIds) {
        List<Room> filteredRooms = new ArrayList<>();
        List<Room> allRooms = getRoomsByRenovationId(renovationId).orElse(null);
        if (jobRoomIds != null && allRooms != null) {
            for (Room room : allRooms) {
                Long roomId = room.getId();
                if (jobRoomIds.contains(roomId)) {
                    filteredRooms.add(room);
                }
            }
        }
        return filteredRooms;
    }

    /**
     * Finds the IDs for each room associated to a job in a list, and returns them. This is used for the purpose of
     * being able to display the rooms in the way mandated by the add/edit job forms.
     *
     * @param renovationId the ID of the renovation
     * @param jobRooms     the list of rooms associated with the job
     * @return a list of Long IDs of the rooms
     */
    public List<Long> getRoomIds(Long renovationId, List<Room> jobRooms) {
        List<Long> roomIds = new ArrayList<>();
        List<Room> allRooms = getRoomsByRenovationId(renovationId).orElse(null);
        if (jobRooms != null && allRooms != null) {
            for (Room room : allRooms) {
                if (jobRooms.contains(room)) {
                    roomIds.add(room.getId());
                }
            }
        }
        return roomIds;
    }

    /**
     * Gets a list of users records named similarly to search string
     *
     * @param searchString the string used to find records with similar names
     * @param pageNo       page number
     * @param pageSize     the amount of records on each page
     * @param userId       id of the user we are display the records of
     * @return a list of similarly named records
     */
    public Page<RenovationRecord> getSimilarRecordNames(String searchString, int pageNo, int pageSize, long userId) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return renovationRepository.searchUserRenovationsBySimilarName(searchString, userId, pageable);
    }

    /**
     * Gets a tag by id
     *
     * @param tagId uniquely identifies a tag
     * @return the tag if id is valid
     */
    public Tag getTag(int tagId) {
        Optional<Tag> tag = tagRepository.findById(tagId);
        return tag.orElse(null);
    }

    /**
     * Gets a tag by it name
     *
     * @param tagName uniquely identifies a tag name
     * @return the tag it exists
     */
    public Tag getTagByName(String tagName) {
        Optional<Tag> tag = tagRepository.findByName(tagName);
        return tag.orElse(null);
    }


    /**
     * Creates a tag object and saves it to the tag repository
     *
     * @param name name of the tag
     */
    public Tag createTag(String name) {
        return new Tag(name.toLowerCase(), new ArrayList<>());
    }

    /**
     * Saves/Updates a tag in the repository
     *
     * @param tag the tag being updated
     */
    public void saveTag(Tag tag) {
        tagRepository.save(tag);
    }

    /**
     * gets all the tags that contain string q
     * returns a list of strings with the name of tags
     *
     * @param q the string we want to match to tag name
     **/
    public List<String> getTagFromQuery(String q) {
        Pageable limitFive = PageRequest.of(0, 5);
        List<Tag> response = tagRepository.findTagsByQuery(q, limitFive);
        return response.stream().map(Tag::getName).distinct().toList();
    }

    /**
     * Gets a list of records to paginate
     *
     * @param userId   the user id of the signed-in user
     * @param pageNo   page number
     * @param pageSize the amount of records on each page
     * @return a list of similarly named records
     */
    public Page<RenovationRecord> getAllRenovationRecordsPaged(Long userId, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return renovationRepository.findAllRecordByUserId(userId, pageable);
    }

    /**
     * Deletes a renovation record's tag association
     *
     * @param renovationId uniquely identifies a renovation
     * @param tagId        uniquely identifies a tag
     * @throws IllegalStateException if no tag association was deleted or
     * @throws RuntimeException      if an unexpected error occurs during deletion.
     */
    public void deleteTagRecordAssociation(Long renovationId, Long tagId) {
        try {
            int wasDeleted = tagRepository.deleteTagAssociationsByRenovationId(renovationId, tagId);
            if (wasDeleted == 0) {
                throw new IllegalStateException("No tag was found for " +
                        "deletion");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error deleting tag", e);
        }
    }
}