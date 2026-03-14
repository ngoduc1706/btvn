package com.example.demo.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.demo.models.Course;
import com.example.demo.models.User;
import com.example.demo.repositories.CourseRepository;
import com.example.demo.repositories.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class CourseService {
	private final CourseRepository courseRepository;
	private final UserRepository userRepository;

	public CourseService(CourseRepository courseRepository, UserRepository userRepository) {
		this.courseRepository = courseRepository;
		this.userRepository = userRepository;
	}

	public List<Course> findAll() {
		return courseRepository.findAllByOrderByStartDateAscIdAsc();
	}

	public List<Course> findByLecturer(User lecturer) {
		return courseRepository.findByLecturerOrderByStartDateAscIdAsc(lecturer);
	}

	public Course add(Course input) {
		Course c = new Course();
		c.setLecturer(input.getLecturer());
		c.setLectureName(input.getLecturer().getUserName());
		c.setCategoryName(input.getCategoryName());
		c.setPlace(input.getPlace());
		c.setStartDate(input.getStartDate());
		return courseRepository.save(c);
	}

	public Optional<Course> findById(long id) {
		return courseRepository.findById(id);
	}

	public Optional<User> findLecturerById(long id) {
		return userRepository.findById(id);
	}

	public void deleteById(long id) {
		courseRepository.deleteById(id);
	}

	public Course update(long id, Course input) {
		Optional<Course> opt = courseRepository.findById(id);
		if (opt.isEmpty()) return null;
		Course c = opt.get();
		// Không đổi giảng viên khi chỉnh sửa, chỉ đổi thông tin khóa học
		c.setCategoryName(input.getCategoryName());
		c.setPlace(input.getPlace());
		c.setStartDate(input.getStartDate());
		// Giữ nguyên lecture_name (không thay đổi)
		return courseRepository.save(c);
	}

	public List<Course> upcoming() {
		LocalDateTime now = LocalDateTime.now();
		return courseRepository.findByStartDateAfterOrderByStartDateAscIdAsc(now);
	}
}
