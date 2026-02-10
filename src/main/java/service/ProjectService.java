package service;

import exception.ProjectNotFoundException;
import exception.TaskNotFoundException;
import model.Project;
import model.Task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ProjectService implements CrudService<Project,Long> {

    private List<Project> projects = new ArrayList<>();
    private Long currentId = 1L;

    @Override
    public Project create(Project project) {
        project.setId(currentId++);
        projects.add(project);
        return project;
    }

    @Override
    public Project update(Long id, Project updateProject) {
        Project existingProject = findById(id);

        existingProject.setName(updateProject.getName());
        existingProject.setDescription(updateProject.getDescription());

        return existingProject;
    }

    public void delete(Long id){
        Project project = findById(id);
        projects.remove(project);
    }

    public List<Project> findAll(){
        return projects;
    }

    //____________________search by id____________________

    public Project findById(Long id){
        Optional<Project> project = projects.stream().filter(p -> p.getId().equals(id)).findFirst();
        return project.orElseThrow(() -> new ProjectNotFoundException("Project not found with id:" + id));
    }

    public Project findByIdLinear(Long id){
        for(Project project : projects){
            if(project.getId().equals(id)){
                return project;
            }
        }
        throw new ProjectNotFoundException("Project not found !");
    }

    public Project findByIdBinary(Long id){
        List<Project> sorted = new ArrayList<>(projects);
        sorted.sort((p1,p2) -> p1.getId().compareTo(p2.getId()));

        int left = 0;
        int right = sorted.size()-1;

        while(left <= right){
            int mid = (left + right)/2;
            Long midId = sorted.get(mid).getId();
            if(midId.equals(id)){
                return sorted.get(mid);
            } else if(midId < id) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        throw new ProjectNotFoundException("Project not found !");
    }

    //_______________search project by name_______________

    public List<Project> searchByName(String name){
        return projects.stream().filter(p -> p.getName().toLowerCase()
                .contains(name.toLowerCase())).toList();
    }

    //___________search project by description____________

    public List<Project> searchByDescription(String keyword){
        return projects.stream().filter(p -> p.getDescription().toLowerCase()
                .contains(keyword.toLowerCase())).toList();
    }

    //____________________sort projects____________________

    public List<Project> sort(ProjectSortField field){
        List<Project> sorted = new ArrayList<>(projects);

        switch (field){
            case ID:
                sorted.sort((p1,p2)-> p1.getId().compareTo(p2.getId()));
                break;
            case NAME:
                sorted.sort((p1,p2)-> p1.getName().compareTo(p2.getName()));
                break;
            case DESCRIPTION:
                sorted.sort((p1,p2)-> p1.getDescription().compareTo(p2.getDescription()));
                break;
        }
        return sorted;
    }
}
