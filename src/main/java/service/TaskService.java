package service;

import exception.InvalidDeadlineException;
import exception.TaskNotFoundException;
import model.Project;
import model.Task;
import model.Status;
import model.Priority;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TaskService implements CrudService<Task,Long> {

    private ProjectService projectService;
    private Long currentID = 1L;

    public TaskService(ProjectService projectService){
        this.projectService = projectService;
    }

    @Override
    public Task create(Task task){
        throw new UnsupportedOperationException("Use addTaskToProject instead.");
    }

    public Task addTaskToProject(Long projectId,Task task){
        if(task.getDeadline().isBefore(LocalDate.now())){
            throw new InvalidDeadlineException("Deadline cannot be in the past!");
        }
        Project project = projectService.findById(projectId);
        task.setId(currentID++);
        project.addTask(task);
        return task;
    }

    @Override
    public Task update(Long id,Task updatedTask){
        if(updatedTask.getDeadline().isBefore(LocalDate.now())){
            throw new InvalidDeadlineException("Deadline cannot be in the past!");
        }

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

    @Override
    public List<Task> findAll() {
        return projectService.findAll().stream()
                .flatMap(project -> project.getTasks().stream())
                .collect(Collectors.toList());
    }

    //________________search task by id________________
    @Override
    public Task findById(Long id){
        return projectService.findAll().stream()
                .flatMap(project -> project.getTasks().stream())
                .filter(task -> Objects.equals(task.getId(),id)).findFirst()
                .orElseThrow(()-> new TaskNotFoundException("Task not found with id: " + id));
    }

    public Task findByIdLinear(Long id,Long projectId){
        Project project = projectService.findById(projectId);

        for (Task task : project.getTasks()){
            if(task.getId().equals(id)){
                return task;
            }
        }
        throw new TaskNotFoundException("Task not found !");
    }

    public Task findByIdBinary(Long id, Long projectId){
        Project project = projectService.findById(projectId);
        List<Task> tasks = new ArrayList<>(project.getTasks());
        tasks.sort(Comparator.comparing(Task::getId));

        int left = 0;
        int right = tasks.size()-1;

        while(left <= right){
            int mid = (left + right)/2;
            Long midId = tasks.get(mid).getId();
            if(midId.equals(id)){
                return tasks.get(mid);
            } else if(midId < id) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        throw new TaskNotFoundException("Task not found !");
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

    //_______________search task by title_______________

    public List<Task> searchByTitle(String title) {
        return findAll().stream()
                .filter(task -> task.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    //____________________sort tasks____________________

    public List<Task> sortTasks(Long projectId, TaskSortField field){
        Project project = projectService.findById(projectId);
        List<Task> tasks = new ArrayList<>(project.getTasks());

        switch (field) {
            case TITLE:
                tasks.sort(Comparator.comparing(Task::getTitle));
                break;
            case DEADLINE:
                tasks.sort(Comparator.comparing(Task::getDeadline));
                break;
            case PRIORITY:
                tasks.sort(Comparator.comparing(Task::getPriority));
                break;
            case STATUS:
                tasks.sort(Comparator.comparing(Task::getStatus));
                break;
        }
        return tasks;
    }

    public List<Task> bubbleSortByPriority(Long projectId){
        Project project = projectService.findById(projectId);
        List<Task> tasks = new ArrayList<>(project.getTasks());

        int n = tasks.size();

        for(int i = 0; i < n-1; i++){
            for(int j = 0; j < n-i-1; j++){
                if(tasks.get(j).getPriority().ordinal() > tasks.get(j+1).getPriority().ordinal()){
                    Task temp = tasks.get(j);
                    tasks.set(j,tasks.get(j+1));
                    tasks.set(j+1,temp);
                }
            }
        }
        return tasks;
    }

    public List<Task> selectionSortByDeadline(Long projectId){
        Project project = projectService.findById(projectId);
        List<Task> tasks = new ArrayList<>(project.getTasks());

        for(int i=0; i < tasks.size()-1; i++){
            int minIndex = i;
            for(int j = i+1; j < tasks.size(); j++){
                if(tasks.get(j).getDeadline().isBefore(tasks.get(minIndex).getDeadline())){
                    minIndex = j;
                }
            }
            Task temp = tasks.get(i);
            tasks.set(i,tasks.get(minIndex));
            tasks.set(minIndex,temp);
        }
        return tasks;
    }

    //_______________filter tasks by status_______________

    public List<Task> filterByStatus(Long projectId,Status status){
        Project project = projectService.findById(projectId);

        return project.getTasks().stream().filter(task -> task.getStatus() == status).toList();
    }

    //______________filter tasks by priority______________

    public List<Task> filterByPriority(Long projectId,Priority priority){
        Project project = projectService.findById(projectId);

        return project.getTasks().stream().filter(task -> task.getPriority() == priority).toList();
    }
}
