package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * TaskRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface TaskRepository extends CrudRepository<Task, Long> {
    /**
     * Gets one specific Task from persistence
     *
     * @param id long to uniquely identify a Task
     * @return the requested Task currently saved in persistence
     */
    Optional<Task> findById(long id);

    /**
     * Gets all Tasks from persistence
     *
     * @return all Tasks currently saved in persistence
     */
    List<Task> findAll();

    @Query("SELECT f FROM Task f WHERE f.renovationRecord.renovationId = :renovation_id")
    Optional<List<Task>> findAllTasksByRecord(@Param("renovation_id") Long renovation_id);

    /**
     * Gets a task for a renovation record
     *
     * @param name          string to search on name
     * @param renovation_id Long renovation_id
     * @return all Tasks currently saved in persistence
     */
    @Query("SELECT f FROM Task f WHERE f.name = :name AND f.renovationRecord.renovationId = :renovation_id")
    Optional<Task> findTaskByNameAndUid(@Param("name") String name, @Param("renovation_id") Long renovation_id);
}