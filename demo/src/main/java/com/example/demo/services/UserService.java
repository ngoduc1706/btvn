package com.example.demo.services;

import java.util.Optional;

import com.example.demo.models.User;
import com.example.demo.repositories.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public Optional<User> login(String userName, String password) {
		if (!StringUtils.hasText(userName) || !StringUtils.hasText(password)) {
			return Optional.empty();
		}
		return userRepository.findByUserNameAndPassword(userName.trim(), password.trim());
	}

	public User register(User user) {
		if (userRepository.existsByUserName(user.getUserName())) {
			throw new IllegalArgumentException("Username already exists");
		}
		if (userRepository.existsByEmail(user.getEmail())) {
			throw new IllegalArgumentException("Email already exists");
		}
		return userRepository.save(user);
	}
}

