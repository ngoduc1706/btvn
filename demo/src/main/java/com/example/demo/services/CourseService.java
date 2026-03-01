package com.example.demo.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.demo.models.Course;
import com.example.demo.repositories.CourseRepository;

import org.springframework.stereotype.Service;

@Service
public class CourseService {
	private final CourseRepository courseRepository;

	public CourseService(CourseRepository courseRepository) {
		this.courseRepository = courseRepository;
	}

	public List<Course> findAll() {
		return courseRepository.findAllByOrderByStartDateAscIdAsc();
	}

	public Course add(Course input) {
		Course c = new Course();
		c.setLecturerName(input.getLecturerName());
		c.setCategoryName(input.getCategoryName());
		c.setPlace(input.getPlace());
		c.setStartDate(input.getStartDate());
		return courseRepository.save(c);
	}

	public Optional<Course> findById(long id) {
		return courseRepository.findById(id);
	}

	public void deleteById(long id) {
		courseRepository.deleteById(id);
	}

	public Course update(long id, Course input) {
		Optional<Course> opt = courseRepository.findById(id);
		if (opt.isEmpty()) return null;
		Course c = opt.get();
		c.setLecturerName(input.getLecturerName());
		c.setCategoryName(input.getCategoryName());
		c.setPlace(input.getPlace());
		c.setStartDate(input.getStartDate());
		return courseRepository.save(c);
	}

	public List<Course> upcoming() {
		LocalDateTime now = LocalDateTime.now();
		return courseRepository.findByStartDateAfterOrderByStartDateAscIdAsc(now);
	}
}
