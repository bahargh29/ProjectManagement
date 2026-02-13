package main;

import service.ProjectService;
import service.TaskService;

import ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        ProjectService projectService = new ProjectService();
        TaskService taskService = new TaskService(projectService);

        ConsoleMenu menu = new ConsoleMenu(projectService,taskService);
        menu.atart();
    }
}
