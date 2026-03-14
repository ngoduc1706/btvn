package com.example.demo.controller;

import com.example.demo.models.User;
import com.example.demo.services.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/login")
	public String loginForm(Model model) {
		if (!model.containsAttribute("user")) {
			model.addAttribute("user", new User());
		}
		return "login";
	}

	@PostMapping("/login")
	public String login(@ModelAttribute("user") User formUser, Model model, HttpSession session) {
		return userService.login(formUser.getUserName(), formUser.getPassword())
				.map(user -> {
					session.setAttribute("currentUser", user);
					return "redirect:/home";
				})
				.orElseGet(() -> {
					model.addAttribute("error", "Sai tài khoản hoặc mật khẩu.");
					return "login";
				});
	}

	@GetMapping("/register")
	public String registerForm(Model model) {
		if (!model.containsAttribute("user")) {
			model.addAttribute("user", new User());
		}
		return "register";
	}

	@PostMapping("/register")
	public String register(@ModelAttribute("user") User user, Model model) {
		try {
			userService.register(user);
			model.addAttribute("message", "Đăng ký thành công, hãy đăng nhập.");
			return "login";
		} catch (IllegalArgumentException ex) {
			model.addAttribute("error", ex.getMessage());
			return "register";
		}
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/home";
	}
}

