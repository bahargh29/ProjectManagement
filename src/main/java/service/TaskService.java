package service;

import exception.TaskNotFoundException;
import model.Project;
import model.Task;
import model.Status;
import model.Priority;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TaskService implements CrudService<Task,Long> {

    private ProjectService projectService;
    private Long currentID;

    public TaskService(ProjectService projectService){
        this.projectService = projectService;
    }

    public Task create(Task task){
        throw new UnsupportedOperationException("Use addTaskToProject instead.");
    }

    public Task addTaskToProject(Long projectId,Task task){
        Project project = projectService.findById(projectId);
        task.setId(currentID++);
        project.addTask(task);
        return task;
    }

    public Task update(Long id,Task updatedTask){
        Task existingTask = findById(id);

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setPriority(updatedTask.getPriority());
        existingTask.setDeadline(updatedTask.getDeadline());

        return existingTask;
    }

    @Override
    public void delete(Long id) {
        Task task = findById(id);
        projectService.findAll().forEach(project -> project.getTasks().remove(task));
    }

    public Task findById(Long id){
        return projectService.findAll().stream()
                .flatMap(project -> project.getTasks().stream())
                .filter(task -> Objects.equals(task.getId(),id)).findFirst()
                .orElseThrow(()-> new TaskNotFoundException("Task not found with id: " + id));
    }

    @Override
    public List<Task> findAll() {
        return projectService.findAll().stream()
                .flatMap(project -> project.getTasks().stream())
                .collect(Collectors.toList());
    }

    //_______________search task by status_______________

    public List<Task> searchByStatus(Status status){
        return findAll().stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    //______________search task by priority______________

    public List<Task> searchByPriority(Priority priority) {
        return findAll().stream()
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
    }
}
