package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TaskController {

	private final TaskService taskService;

	@Autowired
	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("tasks", taskService.getAllTasks());
		return "index";
	}

	@PreAuthorize("hasAnyRole('MODERATOR', 'ANALYST')")
	@GetMapping("/search")
	public String search(@RequestParam(required = false) String query, Model model) {
		model.addAttribute("tasks", taskService.searchTasks(query));
		model.addAttribute("query", query);
		return "index";
	}

	@PreAuthorize("hasAnyRole('MODERATOR', 'ANALYST')")
	@GetMapping("/history/{id}")
	public String history(@PathVariable Long id, Model model) {
		model.addAttribute("task", taskService.getTask(id));
		model.addAttribute("history", taskService.getHistory(id));
		return "history";
	}

	@PreAuthorize("hasAnyRole('USER', 'MODERATOR')")
	@PostMapping("/addTask")
	public String addTask(@ModelAttribute Task task) {
		taskService.addTask(task);
		return "redirect:/";
	}

	@PreAuthorize("hasRole('MODERATOR')")
	@PostMapping("/deleteTask/{id}")
	public String deleteTask(@PathVariable Long id) {
		taskService.deleteTask(id);
		return "redirect:/";
	}

	@PreAuthorize("hasRole('MODERATOR')")
	@PostMapping("/updateTask/{id}")
	public String updateTask(@PathVariable Long id, @RequestParam boolean completed) {
		taskService.updateStatus(id, completed);
		return "redirect:/";
	}

	@PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'ANALYST')")
	@GetMapping("/api")
	@ResponseBody
	public ResponseEntity<List<Task>> getAllTasks() {
		return ResponseEntity.ok(taskService.getAllTasks());
	}

}
