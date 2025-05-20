package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final RenovationService renovationService;

    @Autowired
    public TaskService(TaskRepository taskRepository,RenovationService renovationService) {
        this.taskRepository = taskRepository;
        this.renovationService=renovationService;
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
        LocalDate dateWithoutTime =
                renovationService.returnFormattedLocalDate(dueDate);
        Task task = new Task(taskName, taskDescription, dateWithoutTime, renovationRecord);
        task.setRoomsList(taskRooms);
        return taskRepository.save(task);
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
     * Gets task by name and renovation id
     * @param name name of task
     * @param renovationId uniquely identifies renovation
     * @return task with associated name and renovation
     */
    public Optional<Task> getTaskByTaskNameAndRenovationId(String name, Long renovationId) {
        return taskRepository.findTaskByTaskNameAndRenovationId(name, renovationId);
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
     * Finds all the task belonging to the renovation id.
     *
     * @param renovationId the renovation id to search for
     * @return List of Tasks, empty list if none found.
     */
    public List<Task> getRenovationTask(Long renovationId) {
        return taskRepository.findAllTasksByRecord(renovationId).orElse(new ArrayList<>());
    }

    /**
     * Updates the task with a new icon class in the database
     *
     * @param taskId    unique identifier of the task
     * @param iconClass task gets updated with this new icon class to define which image will show
     *@throws EntityNotFoundException if no task with the given ID is found
     */
    public void updateIcon(Long taskId, String iconClass) throws EntityNotFoundException {
        Optional<Task> task = taskRepository.findTaskByTaskAndRenovationIds(taskId);
        if (task.isPresent()) {
            task.get().setIcon(iconClass);
            taskRepository.save(task.get());
        } else {
            throw new EntityNotFoundException ("Task not found");
        }
    }

    /**
     * Gets a list of tasks to paginate
     *
     * @param recordId unique identifier of the renovation record
     * @param pageNo   page number
     * @param pageSize the amount of records on each page
     * @return a list of similarly named records
     */
    public Page<Task> getAllTasksPaged(Long recordId, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return taskRepository.findAllTaskPagesByRecord(recordId, pageable);
    }
}