package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Updates the task with a new icon class in the database
     *
     * @param taskId    unique identifier of the task
     * @param recordId  unique identifier of the renovation record
     * @param iconClass task gets updated with this new icon class to define which image will show
     */
    public void updateIcon(Long taskId, Long recordId, String iconClass) throws EntityNotFoundException {
        Optional<Task> task = taskRepository.findTaskByTaskAndRenovationIds(taskId, recordId);
        if (task.isPresent()) {
            task.get().setIcon(iconClass);
            taskRepository.save(task.get());
        } else {
            throw new EntityNotFoundException ("Task not found");
        }
    }
}
