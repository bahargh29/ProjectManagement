package model;

import java.time.LocalDate;

public class Task extends BaseEntity{

    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private LocalDate deadline;

    public Task(long id,String title,String description,
                Status status,Priority priority,LocalDate deadline){
        super(id);
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.deadline = deadline;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public Status getStatus() {
        return status;
    }
    public void setStatus(Status status) {
        this.status = status;
    }
    public Priority getPriority() {
        return priority;
    }
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    public LocalDate getDeadline() {
        return deadline;
    }
    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
    
    public String toString(){
        return "Task{" + "id=" + id + ", title='" + title + "\'" + ", status="+status
                + ", priority=" + priority + ", deadline=" + deadline + "}";
    }
}
