package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RecordRepository;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for RenovationRecord, defined by the @link{Service} annotation.
 * This class links automatically with @link{RecordRepository}, see the @link{Autowired} annotation below
 */
@Service
public class RenovationService {
    private final RecordRepository recordRepository;

    @Autowired
    public RenovationService(RecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    /**
     * Gets all RenovationRecords from persistence
     *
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
     *
     * @param id long to uniquely identify a RenovationRecord
     * @return the requested RenovationRecord currently saved in persistence
     */
    public Optional<RenovationRecord> getOneRenovationRecord(long id) {
        return recordRepository.findById(id);
    }

    /**
     * Adds a given RenovationRecord to persistence
     */
    public void newRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        recordRepository.save(renovationRecord);
    }
}