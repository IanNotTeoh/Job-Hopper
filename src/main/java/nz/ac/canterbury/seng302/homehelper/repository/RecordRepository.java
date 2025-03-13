package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * RecordRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface RecordRepository extends CrudRepository<RenovationRecord, Long> {

    /**
     * Gets one specific RenovationRecord from persistence
     * @param id long to uniquely identify a RenovationRecord
     * @return the requested RenovationRecord currently saved in persistence
     */
    Optional<RenovationRecord> findById(long id);

    /**
     * Gets all RenovationRecords from persistence
     * @return all RenovationRecord currently saved in persistence
     */
    List<RenovationRecord> findAll();

    /**
     * Gets all RenovationRecords from persistence
     * @param name string to search on name (partial matching)
     * @return all RenovationRecord currently saved in persistence
     */
    @Query("SELECT f FROM RenovationRecord f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<RenovationRecord> findByNameContainingIgnoreCase(@Param("name") String name);
}