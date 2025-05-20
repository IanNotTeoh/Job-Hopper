package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
     * @param taskId Long task_id to uniquely identify a task
     * @return the requested Task currently saved in persistence
     */
    @Query("SELECT f FROM Task f WHERE f.taskId = :taskId")
    Optional<Task> findById(long taskId);

    /**
     * Gets all Tasks from persistence
     *
     * @return all Tasks currently saved in persistence
     */
    List<Task> findAll();

    /**
     * Gets all tasks by their associated renovation
     *
     * @param renovationId Long renovation_id to uniquely identify a renovation
     * @return all Tasks currently saved in persistence
     */
    @Query("SELECT f FROM Task f WHERE f.renovationRecord.renovationId = :renovationId")
    Optional<List<Task>> findAllTasksByRecord(@Param("renovationId") Long renovationId);

    /**
     * Gets a task for a renovation record
     *
     * @param taskId       Long task_id to uniquely identify a task
     * @return all Tasks currently saved in persistence
     */
    @Query("SELECT f FROM Task f WHERE f.taskId = :task_id")
    Optional<Task> findTaskByTaskAndRenovationIds(@Param("task_id") Long taskId);

    /**
     * Gets task by name and renovation id
     * @param taskName name of task
     * @param renovationId uniquely identifies renovation
     * @return task with associated name and renovation
     */
    @Query("SELECT f FROM Task f WHERE f.name = :taskName AND f.renovationRecord.id = :renovationId")
    Optional<Task> findTaskByTaskNameAndRenovationId(@Param("taskName") String taskName,
                                                     @Param("renovationId") Long renovationId);

    /**
     * Gets all tasks for a renovation to paginate
     *
     * @param pageable allows tasks from specific page to be obtained instead of entire matching search
     * @return all tasks that are like the renovation
     */
    @Query("SELECT f FROM Task f WHERE f.renovationRecord.renovationId = :renovationId")
    Page<Task> findAllTaskPagesByRecord(@Param("renovationId") Long renovationId,
                                        Pageable pageable);
}