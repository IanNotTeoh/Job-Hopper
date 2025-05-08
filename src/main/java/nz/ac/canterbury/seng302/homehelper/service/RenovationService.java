package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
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

    @Autowired
    public RenovationService(RenovationRepository renovationRepository) {
        this.renovationRepository = renovationRepository;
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
        this.renovationRepository.deleteRecordByNameAndUid(recordId);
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

    /**
     * Gets a list of records named similarly to search string
     *
     * @param searchString the string used to find records with similar names
     * @return a list of similarly named records
     */
    public List<RenovationRecord> getSimilarRecordNames(String searchString) {
        return renovationRepository.searchRenovationsBySimilarName(searchString);
    }
}