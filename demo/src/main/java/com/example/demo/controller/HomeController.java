package com.example.demo.controller;

import com.example.demo.models.User;
import com.example.demo.services.AttendanceService;
import com.example.demo.services.CourseService;
import com.example.demo.services.FollowingService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {
	private final CourseService courseService;
	private final AttendanceService attendanceService;
	private final FollowingService followingService;

	public HomeController(CourseService courseService, AttendanceService attendanceService, FollowingService followingService) {
		this.courseService = courseService;
		this.attendanceService = attendanceService;
		this.followingService = followingService;
	}

	@GetMapping("/")
	public String root() {
		return "redirect:/home";
	}

	@GetMapping("/home")
	public String home(Model model, HttpSession session) {
		model.addAttribute("activeTab", "home");
		model.addAttribute("courses", courseService.upcoming());
		
		// Lấy danh sách courses mà user đang going
		if (session.getAttribute("currentUser") != null) {
			User currentUser = (User) session.getAttribute("currentUser");
			var attendances = attendanceService.findByUser(currentUser);
			var myCoursesGoing = attendances.stream().map(a -> a.getCourse()).toList();
			model.addAttribute("myCoursesGoing", myCoursesGoing);
			
			// Lấy danh sách các giảng viên mà user đang follow
			var followings = followingService.findByFollower(currentUser);
			var myFollowings = followings.stream().map(f -> f.getFollowee()).toList();
			model.addAttribute("myFollowings", myFollowings);
		}
		
		return "home";
	}
}

