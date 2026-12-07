package live.Switchly.api.Service;

import live.Switchly.api.exception.conflictException;
import live.Switchly.api.exception.NotFoundException;
import live.Switchly.api.model.Flag;
import live.Switchly.api.model.Project;
import live.Switchly.api.Repository.FlagRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class FlagService {

    private final live.Switchly.api.Service.ProjectService projectService;
    private final FlagRepository flagRepository;

    public FlagService(live.Switchly.api.Service.ProjectService projectService, FlagRepository flagRepository) {
        this.projectService = projectService;
        this.flagRepository = flagRepository;
    }

    public void delete(UUID id) {
        getById(id);
        flagRepository.deleteById(id);
    }

    public Flag create(UUID projectId, String key, String name, String description) {
        Project project = projectService.getById(projectId);  // 404 if it doesn't exist

        if (flagRepository.existsByProjectIdAndKey(projectId, key)) {
            throw new conflictException("A flag with key '" + key + "' already exists in this project");
        }

        Flag flag = new Flag(UUID.randomUUID(), project.getOrganizationId(), project.getId(), key, name, description ,false);
        return flagRepository.save(flag);
    }

    public Flag getById(UUID id) {
        return flagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Flag " + id + " not found"));
    }

    public List<Flag> getAllForProject(UUID projectId) {
        projectService.getById(projectId);  // 404 if it doesn't exist
        return flagRepository.findByProjectId(projectId);
    }

    public Flag setEnabled(UUID flagId, boolean enabled) {
        Flag flag = getById(flagId);
        flag.setEnabled(enabled);
        return flagRepository.save(flag);
    }
}