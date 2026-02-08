package service;

import exception.ProjectNotFoundException;
import model.Project;

import java.util.ArrayList;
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

    public Project findById(Long id){
        Optional<Project> project = projects.stream().filter(p -> p.getId().equals(id)).findFirst();
        return project.orElseThrow(() -> new ProjectNotFoundException("Project not found with id:" + id));
    }

    public List<Project> findAll(){
        return projects;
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
}
