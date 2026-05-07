package com.task.jforce.controller;

import com.task.jforce.entity.Assignment;
import com.task.jforce.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/tasks")
    public String viewAllTasks(Model model) {
        model.addAttribute("tasks", assignmentService.getAllAssignments());
        return "task-list";
    }

    @GetMapping("/tasks/new")
    public String showAddTaskForm(Model model) {
        model.addAttribute("task", new Assignment());
        return "add-assignment";
    }

    @PostMapping("/tasks")
    public String saveTask(@Valid @ModelAttribute("task") Assignment assignment,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "add-assignment";
        }
        assignmentService.saveAssignment(assignment);
        redirectAttributes.addFlashAttribute("successMessage", "Task added successfully!");
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}")
    public String viewTaskDetails(@PathVariable("id") Long id, Model model) {
        return assignmentService.getAssignmentById(id)
                .map(task -> {
                    model.addAttribute("task", task);
                    return "view-assignment";
                })
                .orElse("redirect:/tasks");
    }

    @GetMapping("/tasks/edit/{id}")
    public String showEditTaskForm(@PathVariable("id") Long id, Model model) {
        return assignmentService.getAssignmentById(id)
                .map(task -> {
                    model.addAttribute("task", task);
                    return "edit-assignment";
                })
                .orElse("redirect:/tasks");
    }

    @PostMapping("/tasks/{id}")
    public String updateTask(@PathVariable("id") Long id,
                             @Valid @ModelAttribute("task") Assignment assignment,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            assignment.setId(id);
            return "edit-assignment";
        }
        
        Assignment existingTask = assignmentService.getAssignmentById(id).orElse(null);
        if (existingTask != null) {
            existingTask.setTitle(assignment.getTitle());
            existingTask.setDescription(assignment.getDescription());
            existingTask.setAssignee(assignment.getAssignee());
            existingTask.setDueDate(assignment.getDueDate());
            existingTask.setPriority(assignment.getPriority());
            assignmentService.saveAssignment(existingTask);
            redirectAttributes.addFlashAttribute("successMessage", "Task updated successfully!");
        }
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/delete/{id}")
    public String deleteTask(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        assignmentService.deleteAssignmentById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Task deleted successfully!");
        return "redirect:/tasks";
    }
}
