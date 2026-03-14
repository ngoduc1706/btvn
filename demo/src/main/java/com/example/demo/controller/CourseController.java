package com.example.demo.controller;

import com.example.demo.models.Course;
import com.example.demo.models.User;
import com.example.demo.services.AttendanceService;
import com.example.demo.services.CourseService;
import com.example.demo.services.FollowingService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class CourseController {
	private final CourseService courseService;
	private final AttendanceService attendanceService;
	private final FollowingService followingService;

	public CourseController(CourseService courseService, AttendanceService attendanceService, FollowingService followingService) {
		this.courseService = courseService;
		this.attendanceService = attendanceService;
		this.followingService = followingService;
	}

	/** Yêu cầu 1: Lấy ds các khóa học (/courses) */
	@GetMapping("/courses")
	public String list(Model model, HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		model.addAttribute("activeTab", "courses");
		model.addAttribute("courses", courseService.findAll());
		return "courses";
	}

	/** Yêu cầu 5: Lấy danh sách khóa học của tôi (My Upcoming Courses) */
	@GetMapping("/my-courses")
	public String myCourses(Model model, HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		User currentUser = (User) session.getAttribute("currentUser");
		model.addAttribute("activeTab", "myCourses");
		model.addAttribute("courses", courseService.findByLecturer(currentUser));
		return "my-courses";
	}

	@GetMapping("/course/create")
	public String createForm(Model model, HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		model.addAttribute("activeTab", "create");
		if (!model.containsAttribute("course")) {
			model.addAttribute("course", new Course());
		}
		return "create";
	}

	@PostMapping("/course/create")
	public String create(@ModelAttribute("course") Course course,
	                     RedirectAttributes redirectAttributes,
	                     HttpSession session) {
		User currentUser = (User) session.getAttribute("currentUser");
		if (currentUser == null) {
			return "redirect:/login";
		}
		// Gán giảng viên là user đang đăng nhập -> lecture_id = users.id
		course.setLecturer(currentUser);
		courseService.add(course);
		redirectAttributes.addFlashAttribute("message", "Course added.");
		return "redirect:/courses";
	}

	@GetMapping("/courses/edit/{id}")
	public String editForm(@PathVariable long id, Model model,
	                       RedirectAttributes redirectAttributes,
	                       HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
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
	public String edit(@PathVariable long id,
	                   @ModelAttribute("course") Course course,
	                   RedirectAttributes redirectAttributes,
	                   HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		if (courseService.update(id, course) != null) {
			redirectAttributes.addFlashAttribute("message", "Course updated.");
		} else {
			redirectAttributes.addFlashAttribute("error", "Course not found.");
		}
		return "redirect:/courses";
	}

	@PostMapping("/courses/delete/{id}")
	public String delete(@PathVariable long id,
	                     RedirectAttributes redirectAttributes,
	                     HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		courseService.deleteById(id);
		redirectAttributes.addFlashAttribute("message", "Course deleted.");
		return "redirect:/home";
	}

	/** Yêu cầu 6: Join khóa học */
	@PostMapping("/courses/join/{id}")
	public String join(@PathVariable long id,
	                   RedirectAttributes redirectAttributes,
	                   HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		try {
			User currentUser = (User) session.getAttribute("currentUser");
			var courseOpt = courseService.findById(id);
			if (courseOpt.isPresent()) {
				attendanceService.join(currentUser, courseOpt.get());
				redirectAttributes.addFlashAttribute("message", "Joined course successfully.");
			} else {
				redirectAttributes.addFlashAttribute("error", "Course not found.");
			}
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error joining course: " + e.getMessage());
		}
		return "redirect:/home";
	}

	/** Yêu cầu 6: Leave khóa học */
	@PostMapping("/courses/leave/{id}")
	public String leave(@PathVariable long id,
	                    RedirectAttributes redirectAttributes,
	                    HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		try {
			User currentUser = (User) session.getAttribute("currentUser");
			var courseOpt = courseService.findById(id);
			if (courseOpt.isPresent()) {
				attendanceService.leave(currentUser, courseOpt.get());
				redirectAttributes.addFlashAttribute("message", "Left course successfully.");
			} else {
				redirectAttributes.addFlashAttribute("error", "Course not found.");
			}
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error leaving course: " + e.getMessage());
		}
		return "redirect:/home";
	}

	/** Lấy danh sách khóa học mà user đang tham gia */
	@GetMapping("/my-courses-going")
	public String myCoursesGoing(Model model, HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		User currentUser = (User) session.getAttribute("currentUser");
		var attendances = attendanceService.findByUser(currentUser);
		var courses = attendances.stream().map(a -> a.getCourse()).toList();
		model.addAttribute("activeTab", "coursesGoing");
		model.addAttribute("courses", courses);
		return "my-courses-going";
	}

	/** Yêu cầu 8: Follow giảng viên */
	@PostMapping("/lecturers/follow/{id}")
	public String follow(@PathVariable long id,
	                     RedirectAttributes redirectAttributes,
	                     HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		try {
			User currentUser = (User) session.getAttribute("currentUser");
			var lecturerOpt = courseService.findLecturerById(id);
			if (lecturerOpt.isPresent()) {
				followingService.follow(currentUser, lecturerOpt.get());
				redirectAttributes.addFlashAttribute("message", "Followed lecturer successfully.");
			} else {
				redirectAttributes.addFlashAttribute("error", "Lecturer not found.");
			}
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error following lecturer: " + e.getMessage());
		}
		return "redirect:/home";
	}

	/** Yêu cầu 8: Unfollow giảng viên */
	@PostMapping("/lecturers/unfollow/{id}")
	public String unfollow(@PathVariable long id,
	                       RedirectAttributes redirectAttributes,
	                       HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		try {
			User currentUser = (User) session.getAttribute("currentUser");
			var lecturerOpt = courseService.findLecturerById(id);
			if (lecturerOpt.isPresent()) {
				followingService.unfollow(currentUser, lecturerOpt.get());
				redirectAttributes.addFlashAttribute("message", "Unfollowed lecturer successfully.");
			} else {
				redirectAttributes.addFlashAttribute("error", "Lecturer not found.");
			}
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error unfollowing lecturer: " + e.getMessage());
		}
		return "redirect:/home";
	}

	/** Xem danh sách các giảng viên mà user đang follow */
	@GetMapping("/my-followings")
	public String myFollowings(Model model, HttpSession session) {
		if (session.getAttribute("currentUser") == null) {
			return "redirect:/login";
		}
		User currentUser = (User) session.getAttribute("currentUser");
		var followings = followingService.findByFollower(currentUser);
		var lecturers = followings.stream().map(f -> f.getFollowee()).toList();
		model.addAttribute("activeTab", "myFollowings");
		model.addAttribute("lecturers", lecturers);
		return "my-followings";
	}
}