package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * RenovationRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */

@Repository
public interface RenovationRepository extends JpaRepository<RenovationRecord, Long> {

    /**
     * Gets one specific RenovationRecord from persistence
     *
     * @param id long to uniquely identify a RenovationRecord
     * @return the requested RenovationRecord currently saved in persistence
     */
    Optional<RenovationRecord> findById(long id);

    /**
     * Gets all RenovationRecords from persistence
     *
     * @return all RenovationRecord currently saved in persistence
     */
    List<RenovationRecord> findAll();

    @Query("SELECT f FROM RenovationRecord f WHERE f.userProfile.uid = :uid")
    Optional<List<RenovationRecord>> findAllRecordByUser(@Param("uid") Long uid);

    /**
     * Gets a renovation record for a user
     *
     * @param name string to search on name
     * @param uid  Long uid
     * @return all RenovationRecord currently saved in persistence
     */
    @Query("SELECT f FROM RenovationRecord f WHERE f.name = :name AND f.userProfile.uid = :uid")
    Optional<RenovationRecord> findRecordByNameAndUid(@Param("name") String name, @Param("uid") Long uid);

    /**
     * Deletes the specified renovation record belonging to the specified user from the database.
     *
     * @param id Long ID of the RenovationRecord that we are deleting
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM RenovationRecord f WHERE f.renovationId = :id")
    void deleteRecordByUid(@Param("id") Long id);

    /**
     * Gets all similar current user renovation records to input string
     *
     * @param searchTerm string to search on name or description
     * @param pageable   allows records from specific page to be obtained instead of entire matching search
     * @param userId     users id
     * @return all RenovationRecords that are the users and are like the search term
     */
    @Query("SELECT f FROM RenovationRecord f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND f.userProfile.uid = :userId AND f.renovationId = :recordId ORDER BY f.createdTimeStamp DESC")
    Page<RenovationRecord> searchRenovationsBySimilarName(@Param("searchTerm") String searchTerm, @Param("userId") Long userId, Pageable pageable);

    /**
     * Gets all similar current user + public renovation records to input string
     *
     * @param searchTerm string to search on name or description
     * @param pageable   allows records from specific page to be obtained instead of entire matching search
     * @return all of the users + public records that are like the search term
     */
    @Query("SELECT f FROM RenovationRecord f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY f.createdTimeStamp DESC")
    Page<RenovationRecord> searchRenovationsBySimilarName(@Param("searchTerm") String searchTerm,
                                                          Pageable pageable);

    /**
     * Gets all renovation records to paginate
     *
     * @param pageable allows records from specific page to be obtained instead of entire matching search
     * @return all RenovationRecords that are belong to user
     */
    @Query("SELECT f FROM RenovationRecord f WHERE f.userProfile.uid = :uid")
    Page<RenovationRecord> findAllRecordByUserId(@Param("uid") Long uid, Pageable pageable);

    @Query("SELECT f FROM RenovationRecord f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND f.userProfile.uid = :userId AND f.renovationId = :recordId OR f.isPublic = true ORDER BY f.createdTimeStamp DESC")
    Page<RenovationRecord> browseRenovationsBySimilarName(@Param("searchTerm") String searchTerm, @Param("userId") Long userId, Pageable pageable);

    /**
     * Checks to see if a renovation record is owned by the current user
     *
     * @param userId   users id
     * @param recordId renovation records id
     * @return true if the current user owns the renovation record
     */

    @Query("SELECT f FROM RenovationRecord f WHERE f.userProfile = :userId AND f.renovationId = :recordId")
    Boolean recordIsMine(long userId, long recordId);
}