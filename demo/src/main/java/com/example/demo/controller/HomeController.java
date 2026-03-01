package com.example.demo.controller;

import com.example.demo.services.CourseService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
	private final CourseService courseService;

	public HomeController(CourseService courseService) {
		this.courseService = courseService;
	}

	@GetMapping("/")
	public String root() {
		return "redirect:/home";
	}

	@GetMapping("/home")
	public String home(Model model) {
		model.addAttribute("activeTab", "home");
		model.addAttribute("courses", courseService.upcoming());
		return "home";
	}
}

