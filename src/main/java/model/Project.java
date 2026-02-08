package model;

import java.util.ArrayList;
import java.util.List;

public class Project extends BaseEntity{

    private String name;
    private String description;
    private List<Task> tasks;

    public Project(Long id,String name,String description){
        super(id);
        this.name = name;
        this.description = description;
        this.tasks = new ArrayList<>();
    }

    public void setName(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public List<Task> getTasks() {
        return tasks;
    }
    public void addTask(Task task){
        this.tasks.add(task);
    }
    public void removeTask(Task task){
        this.tasks.remove(task);
    }

    public String toString(){
        return "Project{" + "id=" + id + ", name='" + name +  "\'"
                + "description='" + description + "\'" + ", taskCount=" + tasks.size() + "}";
    }
}
