package com.example.myproject.Service;

import com.example.myproject.Model.User;
import com.example.myproject.Model.Workflow;
import com.example.myproject.Repostiory.*;
import com.example.myproject.dto.WorkflowUpdateDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepo;
    private final WorkflowRunRepository workflowRunRepo;
    private final TaskRunRepository taskRunRepo;
    private final TaskRepository taskRepo;
    private final TaskDependencyRepository dependencyRepo;
    private final UserRepository userRepository; // ✅ final added

    public WorkflowService(WorkflowRepository workflowRepo,
                           WorkflowRunRepository workflowRunRepo,
                           TaskRunRepository taskRunRepo,
                           TaskRepository taskRepo,
                           TaskDependencyRepository dependencyRepo,
                           UserRepository userRepository) { // ✅ added
        this.workflowRepo = workflowRepo;
        this.workflowRunRepo = workflowRunRepo;
        this.taskRunRepo = taskRunRepo;
        this.taskRepo = taskRepo;
        this.dependencyRepo = dependencyRepo;
        this.userRepository = userRepository; // ✅ added
    }

    public Workflow createWorkflow(Workflow workflow, String username) { // ✅ username added
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        workflow.setCreatedAt(LocalDate.now());
        workflow.setStatus(Workflow.Status.DRAFT);
        workflow.setUser(user); // ✅ link to user
        return workflowRepo.save(workflow);
    }

    public List<Workflow> getAllWorkflows(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if ("ADMIN".equals(user.getRole())) {
            return workflowRepo.findAll(); // admin sees all
        }
        return workflowRepo.findByUser(user); // user sees only their own
    }

    public Workflow getByIdWorkflows(Long Id) {
        return workflowRepo.findById(Id).orElseThrow();
    }

    @Transactional
    public void deleteWorkflows(Long id) {
        workflowRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Workflow not found"));
        taskRunRepo.deleteByWorkflowId(id);
        workflowRunRepo.deleteByWorkflowIdNative(id);
        dependencyRepo.deleteByWorkflowIdNative(id);
        taskRepo.deleteByWorkflowIdNative(id);
        workflowRepo.deleteById(id);
    }

    public Workflow updateWorkflows(Long Id, WorkflowUpdateDTO dto) {
        Workflow workflow = workflowRepo.findById(Id).orElseThrow();
        if (dto.getName() != null) workflow.setName(dto.getName());
        if (dto.getDescription() != null) workflow.setDescription(dto.getDescription());
        if (dto.getStatus() != null) workflow.setStatus(dto.getStatus());
        return workflowRepo.save(workflow);
    }
}