package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

	@GetMapping("/search")
	public String search(@RequestParam(required = false) String query, Model model) {
		model.addAttribute("tasks", taskService.searchTasks(query));
		model.addAttribute("query", query);
		return "index";
	}

	@PostMapping("/addTask")
	public String addTask(@ModelAttribute Task task) {
		taskService.addTask(task);
		return "redirect:/";
	}

	@GetMapping("/deleteTask/{id}")
	public String deleteTask(@PathVariable Long id) {
		taskService.deleteTask(id);
		return "redirect:/";
	}

	@PostMapping("/updateTask/{id}")
	public String updateTask(@PathVariable Long id, @RequestParam boolean completed) {
		taskService.updateStatus(id, completed);
		return "redirect:/";
	}

}
