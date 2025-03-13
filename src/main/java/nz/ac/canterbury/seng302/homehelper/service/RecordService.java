package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for RenovationRecord, defined by the @link{Service} annotation.
 * This class links automatically with @link{RecordRepository}, see the @link{Autowired} annotation below
 */
@Service
public class RecordService {
    private final RecordRepository recordRepository;

    @Autowired
    public RecordService(RecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }


    /**
     * Gets all RenovationRecords from persistence
     * @param name string to search on name (partial matching)
     * @return all RenovationRecord currently saved in persistence
     */
    public List<RenovationRecord> getRenovationRecords(String name) {
        if (name == null || name.trim().isEmpty()) {
            return recordRepository.findAll();
        }
        return recordRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Gets one specific RenovationRecord from persistence
     * @param id long to uniquely identify a RenovationRecord
     * @return the requested RenovationRecord currently saved in persistence
     */
    public Optional<RenovationRecord> getOneRenovationRecord(long id) {
        return recordRepository.findById(id);
    }

    /**
     * Adds a RenovationRecord to persistence
     * @param renovationRecord object to persist
     * @return the saved renovationRecord object
     */
    public RenovationRecord newRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException{

        // Save the new renovation record in persistent database
        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        RenovationRecord savedRecord = recordRepository.save(renovationRecord);
        return savedRecord;
    }

    /**
     * Removes a RenovationRecord from persistence
     * @param id renovation record identifier to use to delete
     */
    public void deleteRenovationRecord(Long id) throws IllegalArgumentException {
        if (!recordRepository.existsById(id)) {
            throw new IllegalArgumentException("Renovation record with ID " + id + " not found.");
        }
        recordRepository.deleteById(id);
    }
}