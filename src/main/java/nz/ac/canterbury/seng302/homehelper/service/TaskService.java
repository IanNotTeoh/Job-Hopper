package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    public void updateIcon(Long taskId, Long recordId, String iconClass) {
        Optional<Task> task = taskRepository.findTaskByTaskAndRenovationIds(taskId, recordId);
        if (task.isPresent()) {
            task.get().setIcon(iconClass);
            taskRepository.save(task.get());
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
    public Page<Task> getAllRenovationRecordsPaged(Long recordId, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return taskRepository.findAllTaskPagesByRecord(recordId, pageable);
    }
}