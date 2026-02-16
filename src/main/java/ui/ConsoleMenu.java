package ui;

import exception.InvalidDeadlineException;
import exception.ProjectNotFoundException;
import exception.TaskNotFoundException;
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

    public void start(){
        while (true){
            int choice = -1;
            while (choice == -1){
                try{
                    System.out.println("\n===== PROJECT MANAGEMENT =====");
                    System.out.println("1.Create Project");
                    System.out.println("2.View All Projects");
                    System.out.println("3.Search Project");
                    System.out.println("4.Sort Projects");
                    System.out.println("0.(Exit)");
                    choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
                } catch(NumberFormatException e){
                    System.out.println("Invalid choice! Try again.");
                }

            }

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
        String name;
        while(true) {
            System.out.println("Project Name: ");
            name = scanner.nextLine();
            if (!name.trim().isEmpty()) {
                break;
            }else {
                System.out.println("Name cannot be empty");
            }
        }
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

        Long id = null;
        while (id == null){
            try{
                System.out.println("Enter Project ID to manage (0 to back) : ");
                id = Long.parseLong(scanner.nextLine().replaceAll("\\s" , ""));
            } catch(Exception e){
                System.out.println("Invalid id! Try again.");
            }
        }

        if(id != 0){
            manageProject(id);
        }
    }

    private void searchProject(){

        int choice = -1;
        while (choice == -1){
            try{
                System.out.println("1.Search by name");
                System.out.println("2.Search by description");
                choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
            } catch(NumberFormatException e){
                System.out.println("Invalid choice! Try again.");
            }
        }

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
        if(!result.isEmpty()) {
            result.forEach(p -> System.out.println(p.getId() + " - " + p.getName()));
        } else {
            System.out.println("Not found any projects !");
        }
    }

    private void sortProject(){

        int choice = -1;
        while (choice == -1){
            try{
                System.out.println("1.Sort by ID");
                System.out.println("2.sort by Name");
                System.out.println("3.sort by Description");
                choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
            } catch(NumberFormatException e){
                System.out.println("Invalid choice! Try again.");
            }
        }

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
            Project project;
            try {
                project = projectService.findById(projectId);
            }catch (ProjectNotFoundException e){
                System.out.println(e.getMessage());
                return;
            }
            System.out.println("\n===== PROJECT DETAILS =====");
            System.out.println("Name: " + project.getName());
            System.out.println("Description: " + project.getDescription());
            System.out.println("---------- TASKS ----------");

            project.getTasks().forEach(task -> System.out.println(task.getId()
                    + " | " + task.getTitle()
                    + " | " + task.getStatus()
                    + " | " + task.getPriority()
                    + " | " + task.getDeadline()));

            while (true) {
                int choice = -1;
                while (choice == -1) {
                    try {
                        System.out.println("\n1. Add Task");
                        System.out.println("2. Update Task");
                        System.out.println("3. Delete Task");
                        System.out.println("4. Search Task");
                        System.out.println("5. Sort Tasks");
                        System.out.println("6. Filter Tasks");
                        System.out.println("7. Show details of a task");
                        System.out.println("0. (Back)");
                        choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid choice! Try again.");
                    }
                }
                switch (choice) {
                    case 1 -> addTask(projectId);
                    case 2 -> updateTask(projectId);
                    case 3 -> deleteTask();
                    case 4 -> searchTask(projectId);
                    case 5 -> sortTasks(projectId);
                    case 6 -> filterTasks(projectId);
                    case 7 -> detailsTask(projectId);
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice !");
                }
            }
        }
    }

    //_______________task section_______________

    private void addTask(Long projectId){
        String title;
        while (true) {
            System.out.println("Title: ");
            title = scanner.nextLine();
            if(!title.trim().isEmpty()){
                break;
            }else {
                System.out.println("Title cannot be empty.");
            }
        }
        System.out.println("Description: ");
        String desc = scanner.nextLine();
        LocalDate deadLine = null;
        while (deadLine == null){
            try{
                System.out.println("DeadLine(yyyy-mm-dd): ");
                deadLine = LocalDate.parse(scanner.nextLine());
            } catch(Exception e){
                System.out.println("Invalid date format! Try again.");
            }
        }
        Status status = null;
        while (status == null){
            try{
                System.out.println("Select Status(TODO, IN_PROGRESS , DONE): ");
                status = Status.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
            } catch (Exception e){
                System.out.println("Invalid status! try again.");
            }
        }

        Priority priority = null;
        while (priority == null){
            try{
                System.out.println("Select priority(LOW , MEDIUM , HIGH): ");
                priority =Priority.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
            } catch (Exception e){
                System.out.println("Invalid priority! try again.");
            }
        }
        Task task = new Task(title, desc, status, priority, deadLine);
        try {
            taskService.addTaskToProject(projectId, task);
            System.out.println("Task added successfully");
        }catch (InvalidDeadlineException e){
            System.out.println(e.getMessage());
        }
    }

    private void updateTask(Long projectId){
        Long id = null;
        while (id == null){
            try {
                System.out.println("Task ID: ");
                id = Long.parseLong(scanner.nextLine().replaceAll("\\s", ""));
                taskService.findById(id);
            }catch (TaskNotFoundException e){
                System.out.println(e.getMessage());
            }catch (Exception e){
                System.out.println("Invalid ID! Try again.");
            }
        }
        String title;
        while (true) {
            System.out.println("New Title: ");
            title = scanner.nextLine();
            if(!title.trim().isEmpty()){
                break;
            }else{
                System.out.println("Title cannot be empty.");
            }
        }

        System.out.println("New Description: ");
        String desc = scanner.nextLine();

        LocalDate deadLine = null;
        while (deadLine == null){
            try{
                System.out.println("New DeadLine(yyyy-mm-dd): ");
                deadLine = LocalDate.parse(scanner.nextLine());
            } catch(Exception e){
                System.out.println("Invalid date format! Try again.");
            }
        }
        Status status = null;
        while (status == null){
            try{
                System.out.println("Select new Status(TODO, IN_PROGRESS , DONE): ");
                status = Status.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
            } catch (Exception e){
                System.out.println("Invalid status! try again.");
            }
        }
        Priority priority = null;
        while (priority == null){
            try{
                System.out.println("Select new priority(LOW , MEDIUM , HIGH): ");
                priority =Priority.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
            } catch (Exception e){
                System.out.println("Invalid priority! try again.");
            }
        }

        Task updated = new Task(title,desc,status,priority,deadLine);
        try {
            taskService.update(id,updated);
        }catch (InvalidDeadlineException e){
            System.out.println(e.getMessage());
        }

    }

    private void deleteTask(){
        Long id;
        try{
            System.out.println("Task ID: ");
            id = Long.parseLong(scanner.nextLine().replaceAll("\\s" , ""));
        }catch (Exception e){
            System.out.println(e.getMessage());
            return;
        }
        try {
            taskService.delete(id);
            System.out.println("Task deleted.");
        }catch (TaskNotFoundException e){
            System.out.println(e.getMessage());
        }
    }

    private void searchTask(Long projectId){
        int choice = -1;
        while (choice == -1){
            try{
                System.out.println("1. search by status");
                System.out.println("2. search by priority");
                System.out.println("3. search by title");

                choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
            } catch(NumberFormatException e){
                System.out.println("Invalid choice! Try again.");
            }
        }
        List<Task> result = new ArrayList<>();
        switch (choice){
            case 1 -> {
                Status status = null;
                while (status == null){
                    try{
                        System.out.println("Enter Status(TODO, IN_PROGRESS , DONE): ");
                        status = Status.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
                    } catch (Exception e){
                        System.out.println("Invalid status! try again.");
                    }
                }
                result = taskService.searchByStatus(status);
            }
            case 2 -> {
                Priority priority = null;
                while (priority == null){
                    try{
                        System.out.println("Enter priority(LOW , MEDIUM , HIGH): ");
                        priority =Priority.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
                    } catch (Exception e){
                        System.out.println("Invalid priority! try again.");
                    }
                }
                result = taskService.searchByPriority(priority);
            }
            case 3 -> {
                String title;
                while (true) {
                    System.out.println("Enter title: ");
                    title = scanner.nextLine();
                    if (!title.trim().isEmpty()){
                        break;
                    }else {
                        System.out.println("Title cannot be empty.");
                    }
                }
                taskService.searchByTitle(title);
            }
            default -> System.out.println("Invalid choice");
        }
        result.forEach(task -> System.out.println(task.getId() + " | " + task.getTitle()));
    }
    private void sortTasks(Long projectId){
        int choice = -1;
        while (choice == -1){
            try{
                System.out.println("1.Sort by Title");
                System.out.println("2.Sort by Deadline");
                System.out.println("3.Sort by Priority");
                System.out.println("4.Sort by Status");
                System.out.println("5.Bubble sort by Priority");
                System.out.println("6.Selection sort by Deadline");

                choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
            } catch(NumberFormatException e){
                System.out.println("Invalid choice! Try again.");
            }
        }

        List<Task> sorted;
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
        int choice = -1;
        while (choice == -1){
            try{
                System.out.println("1.Filter by Status");
                System.out.println("2.Filter by Priority");

                choice = Integer.parseInt(scanner.nextLine().replaceAll("\\s" , ""));
            } catch(NumberFormatException e){
                System.out.println("Invalid choice! Try again.");
            }
        }

        List<Task> filtered ;
        switch (choice){
            case 1 -> {
                Status status = null;
                while (status == null){
                    try{
                        System.out.println("Enter Status(TODO, IN_PROGRESS , DONE): ");
                        status = Status.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
                    } catch (Exception e){
                        System.out.println("Invalid status! try again.");
                    }
                }
                filtered = taskService.filterByStatus(projectId,status);
            }
            case 2 -> {
                Priority priority = null;
                while (priority == null){
                    try{
                        System.out.println("Enter priority(LOW , MEDIUM , HIGH): ");
                        priority =Priority.valueOf(scanner.nextLine().toUpperCase().replaceAll("\\s" , ""));
                    } catch (Exception e){
                        System.out.println("Invalid priority! try again.");
                    }
                }
                filtered = taskService.filterByPriority(projectId,priority);
            }
            default ->
                filtered = List.of();
        }
        filtered.forEach(task -> System.out.println(task.getId() + " | " + task.getTitle()));
    }

    private void detailsTask(Long projectId){
        Task task;
        try {
            System.out.println("Enter ID of task to show: ");
            Long id = Long.parseLong(scanner.nextLine().replaceAll("\\s", ""));
            task = taskService.findById(id);
        }catch (TaskNotFoundException e){
            System.out.println(e.getMessage());
            return;
        }catch (Exception e){
            System.out.println("Invalid TD!");
            return;
        }
            System.out.println("===== TASK DETAILS =====");
            System.out.println("ID: " + task.getId());
            System.out.println("Title: " + task.getTitle());
            System.out.println("Status: " + task.getStatus());
            System.out.println("Priority: " + task.getPriority());
            System.out.println("Deadline: " + task.getDeadline());
            System.out.println("Description: " + task.getDescription());

    }
}
