package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * TagRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface TagRepository extends CrudRepository<Tag, Long> {
    /**
     * Gets one specific Tag from persistence
     *
     * @param tagId Long tag_Id to uniquely identify a tag
     * @return the requested Tag currently saved in persistence
     */
    @Query("SELECT f FROM Tag f WHERE f.tagId = :tagId")
    Optional<Tag> findById(long tagId);

    /**
     * Gets one specific Tag from persistence
     *
     * @param tagName A string that uniquely identifies the tag
     * @return the requested Tag currently saved in persistence
     */
    @Query("SELECT f FROM Tag f WHERE f.name = :tagName")
    Optional<Tag> findByName(String tagName);

    /**
     * Gets all Tags from persistence
     *
     * @return all Tags currently saved in persistence
     */
    List<Tag> findAll();

    /**
     * Gets all tags by their associated job
     *
     * @param jobId Long jobId to uniquely identify a job
     * @return all Tags currently saved in persistence
     */
    @Query("SELECT f FROM Tag f JOIN f.job r WHERE r.jobId = :jobId")
    Optional<List<Tag>> findAllTagsByJob(@Param("jobId") Long jobId);

    /**
     * Gets a tag for a job
     *
     * @param tagId Long tag_id to uniquely identify a tag
     * @param jobId Long jobId to uniquely identify a job
     * @return all Tags currently saved in persistence
     */
    @Query("SELECT f FROM Tag f JOIN f.job r WHERE f.tagId = :tag_id AND r.jobId = :jobId")
    Optional<Tag> findTagByTagAndJobIds(@Param("tag_id") Long tagId, @Param("jobId") Long jobId);


    /**
     * Finds tags whose names contain the specified query string (case-insensitive).
     *
     * @param q the partial tag name to search for
     * @return a list of matching tags
     */
    @Query("SELECT f FROM Tag f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Tag> findTagsByQuery(@Param("query") String q, Pageable pageable);


    /**
     * Deletes job association to a tag
     *
     * @param jobId uniquely identifies a job
     */
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM tags WHERE jobId = :jobId AND tag_id = :tagId", nativeQuery = true)
    int deleteTagAssociationsByJobId(@Param("jobId") Long jobId, @Param("tagId") Long tagId);

    Long job(Job job);
}