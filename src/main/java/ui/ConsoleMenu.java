package ui;

import model.*;
import service.ProjectService;
import service.ProjectSortField;
import service.TaskService;
import service.TaskSortField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private final ProjectService projectService;
    private final TaskService taskService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(ProjectService projectService,TaskService taskService){
        this.projectService = projectService;
        this.taskService = taskService;
    }

    public void atart(){
        while (true){
            System.out.println("\n===== PROJECT MANAGEMENT =====");
            System.out.println("1.Create Project");
            System.out.println("2.View All Projects");
            System.out.println("3.Search Project");
            System.out.println("4.Sort Projects");
            System.out.println("0.(Exit)");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice){
                case 1 :
                    createProject();
                    break;
                case 2 :
                    viewProjects();
                    break;
                case 3 :
                    searchProject();
                    break;
                case 4 :
                    sortProject();
                    break;
                case 0 :
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice !");
            }
        }
    }

    //_______________project section_______________

    private void createProject(){
        System.out.println("Project Name: ");
        String name = scanner.nextLine();
        System.out.println("Description: ");
        String desc = scanner.nextLine();

        Project project = new Project(name,desc);
        projectService.create(project);
        System.out.println("Project created successfully.");
    }

    private void viewProjects(){
        List<Project> projects = projectService.findAll();
        if(projects.isEmpty()){
            System.out.println("No projects found.");
            return;
        }
        projects.forEach(p -> System.out.println(p.getId() + " - " + p.getName()));
        System.out.println("Enter Project ID to manage (0 to back) : ");

        Long id = Long.parseLong(scanner.nextLine());

        if(id != 0){
            manageProject(id);
        }
    }

    private void searchProject(){
        System.out.println("1.Search by name");
        System.out.println("2.Search by description");
        int choice = Integer.parseInt(scanner.nextLine());

        System.out.println("enter keyword: ");
        String keyword = scanner.nextLine();

        List<Project> result =
                switch (choice){
                    case 1 ->
                        projectService.searchByName(keyword);
                    case 2 ->
                        projectService.searchByDescription(keyword);
                    default ->
                        List.of();
                };
        result.forEach(p -> System.out.println(p.getId() + " - " + p.getName()));
    }

    private void sortProject(){
        System.out.println("1.Sort by ID");
        System.out.println("2.sort by Name");
        System.out.println("3.sort by Description");

        int choice = Integer.parseInt(scanner.nextLine());
        ProjectSortField field;
        List<Project> sorted = projectService.findAll();
        switch (choice){
            case 1 :
                field = ProjectSortField.ID;
                sorted = projectService.sort(field);
                break;
            case 2:
                field = ProjectSortField.NAME;
                sorted = projectService.sort(field);
                break;
            case 3:
                field = ProjectSortField.DESCRIPTION;
                sorted = projectService.sort(field);
                break;
            default:
                List.of();
        }
        sorted.forEach(p -> System.out.println(p.getId() + " - " + p.getName()));
    }

    //_______________project details_______________

    private void manageProject(Long projectId){
        while (true){
            Project project = projectService.findById(projectId);

            System.out.println("\n===== PROJECT DETAILS =====");
            System.out.println("Name: " + project.getName());
            System.out.println("Description: " + project.getDescription());
            System.out.println("---------- TASKS ----------");

            project.getTasks().forEach(task -> System.out.println(task.getId()
                    + " | " + task.getTitle()
                    + " | " + task.getStatus()
                    + " | " + task.getPriority()
                    + " | " + task.getDeadline()));

            System.out.println("\n1. Add Task");
            System.out.println("2. Update Task");
            System.out.println("3. Delete Task");
            System.out.println("4. Search Task");
            System.out.println("5. Sort Tasks");
            System.out.println("6. Filter Tasks");
            System.out.println("7. Show details of a task");
            System.out.println("0. (Back)");

            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice){
                case 1 ->
                    addTask(projectId);
                case 2 ->
                    updateTask(projectId);
                case 3 ->
                    deleteTask();
                case 4 ->
                    searchTask(projectId);
                case 5 ->
                    sortTasks(projectId);
                case 6 ->
                    filterTasks(projectId);
                case 7 ->
                    detailsTask(projectId);
                case 0 ->
                {
                    return;
                }
                default -> System.out.println("Invalid choice !");
            }
        }
    }

    //_______________task section_______________

    private void addTask(Long projevtId){
        System.out.println("Title: ");
        String title = scanner.nextLine();
        System.out.println("Description: ");
        String desc = scanner.nextLine();
        System.out.println("DeadLine(yyyy-mm-dd): ");
        LocalDate deadLine = LocalDate.parse(scanner.nextLine());
        System.out.println("Select Status: ");
        Status status = Status.valueOf(scanner.nextLine().toUpperCase());
        System.out.println("Select priority: ");
        Priority priority =Priority.valueOf(scanner.nextLine().toUpperCase());

        Task task = new Task(title,desc,status,priority,deadLine);
        taskService.addTaskToProject(projevtId,task);

        System.out.println("Task added successfully");
    }

    private void updateTask(Long projectId){
        System.out.println("Task ID: ");
        Long id = Long.parseLong(scanner.nextLine());
        System.out.println("New Title: ");
        String title = scanner.nextLine();
        System.out.println("New Description: ");
        String desc = scanner.nextLine();
        System.out.println(" New DeadLine(yyyy-mm-dd): ");
        LocalDate deadLine = LocalDate.parse(scanner.nextLine());
        System.out.println("Select New Status: ");
        Status status = Status.valueOf(scanner.nextLine().toUpperCase());
        System.out.println("Select New priority: ");
        Priority priority =Priority.valueOf(scanner.nextLine().toUpperCase());

        Task updated = new Task(title,desc,status,priority,deadLine);
        taskService.update(id,updated);
    }

    private void deleteTask(){
        System.out.println("Task ID: ");
        Long id = Long.parseLong(scanner.nextLine());
        taskService.delete(id);
        System.out.println("Task deleted.");
    }

    private void searchTask(Long projectId){
        System.out.println("1. search by status");
        System.out.println("2. search by priority");
        System.out.println("3. search by title");

        int choice = Integer.parseInt(scanner.nextLine());
        List<Task> result = new ArrayList<>();
        switch (choice){
            case 1 -> {
                System.out.println("Enter status: ");
                Status status = Status.valueOf(scanner.nextLine().toUpperCase());
                result = taskService.searchByStatus(status);
            }
            case 2 -> {
                System.out.println("Enter priority: ");
                Priority priority = Priority.valueOf(scanner.nextLine().toUpperCase());
                result = taskService.searchByPriority(priority);
            }
            case 3 -> {
                System.out.println("Enter title: ");
                String title = scanner.nextLine();
                taskService.searchByTitle(title);
            }
            default -> System.out.println("Invalid choice");
        }
        result.forEach(task -> System.out.println(task.getId() + " | " + task.getTitle()));
    }
    private void sortTasks(Long projectId){
        System.out.println("1.Sort by Title");
        System.out.println("2.Sort by Deadline");
        System.out.println("3.Sort by Priority");
        System.out.println("4.Sort by Status");
        System.out.println("5.Bubble sort by Priority");
        System.out.println("6.Selection sort by Deadline");

        int choice = Integer.parseInt(scanner.nextLine());
        List<Task> sorted = new ArrayList<>(projectService.findById(projectId).getTasks());
        switch (choice){
            case 1 ->
                    sorted = taskService.sortTasks(projectId, TaskSortField.TITLE);
            case 2 ->
                    sorted = taskService.sortTasks(projectId,TaskSortField.DEADLINE);
            case 3 ->
                    sorted = taskService.sortTasks(projectId,TaskSortField.PRIORITY);
            case 4 ->
                    sorted = taskService.sortTasks(projectId,TaskSortField.STATUS);
            case 5 ->
                    sorted = taskService.bubbleSortByPriority(projectId);
            case 6 ->
                    sorted = taskService.selectionSortByDeadline(projectId);
            default ->
                    sorted = List.of();
        }
         sorted.forEach(task -> System.out.println(task.getId() + " | " + task.getTitle()));
    }

    private void filterTasks(Long projectId){
        System.out.println("1.Filter by Status");
        System.out.println("2.Filter by Priority");

        int choice = Integer.parseInt(scanner.nextLine());
        List<Task> filtered =  new ArrayList<>(projectService.findById(projectId).getTasks());
        switch (choice){
            case 1 -> {
                System.out.println("Enter Status: ");
                filtered = taskService.filterByStatus(projectId,Status.valueOf(scanner.nextLine().toUpperCase()));
            }
            case 2 -> {
                System.out.println("Enter Priority: ");
                filtered = taskService.filterByPriority(projectId,Priority.valueOf(scanner.nextLine().toUpperCase()));
            }
            default ->
                filtered = List.of();
        }
        filtered.forEach(task -> System.out.println(task.getId() + " | " + task.getTitle()));
    }

    private void detailsTask(Long projectId){
        System.out.println("Enter ID of task to show: ");
        Long id = Long.parseLong(scanner.nextLine());
        Task task = taskService.findById(id);
        System.out.println("===== TASK DETAILS =====");
        System.out.println("ID: " + task.getId());
        System.out.println("Title: " + task.getTitle());
        System.out.println("Status: " + task.getStatus());
        System.out.println("Priority: " + task.getPriority());
        System.out.println("Deadline: " + task.getDeadline());
        System.out.println("Description: " + task.getDescription());
    }
}
