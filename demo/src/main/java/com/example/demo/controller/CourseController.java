package com.example.demo.controller;

import com.example.demo.models.Course;
import com.example.demo.services.CourseService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CourseController {
	private final CourseService courseService;

	public CourseController(CourseService courseService) {
		this.courseService = courseService;
	}

	/** Yêu cầu 1: Lấy ds các khóa học (/courses) */
	@GetMapping("/courses")
	public String list(Model model) {
		model.addAttribute("activeTab", "courses");
		model.addAttribute("courses", courseService.findAll());
		return "courses";
	}

	@GetMapping("/course/create")
	public String createForm(Model model) {
		model.addAttribute("activeTab", "create");
		if (!model.containsAttribute("course")) {
			model.addAttribute("course", new Course());
		}
		return "create";
	}

	@PostMapping("/course/create")
	public String create(@ModelAttribute("course") Course course, RedirectAttributes redirectAttributes) {
		courseService.add(course);
		redirectAttributes.addFlashAttribute("message", "Course added.");
		return "redirect:/courses";
	}

	@GetMapping("/courses/edit/{id}")
	public String editForm(@PathVariable long id, Model model, RedirectAttributes redirectAttributes) {
		return courseService.findById(id)
				.map(c -> {
					model.addAttribute("activeTab", "courses");
					model.addAttribute("course", c);
					return "edit";
				})
				.orElseGet(() -> {
					redirectAttributes.addFlashAttribute("error", "Course not found.");
					return "redirect:/courses";
				});
	}

	@PostMapping("/courses/edit/{id}")
	public String edit(@PathVariable long id, @ModelAttribute("course") Course course, RedirectAttributes redirectAttributes) {
		if (courseService.update(id, course) != null) {
			redirectAttributes.addFlashAttribute("message", "Course updated.");
		} else {
			redirectAttributes.addFlashAttribute("error", "Course not found.");
		}
		return "redirect:/courses";
	}

	@PostMapping("/courses/delete/{id}")
	public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
		courseService.deleteById(id);
		redirectAttributes.addFlashAttribute("message", "Course deleted.");
		return "redirect:/home";
	}
}

