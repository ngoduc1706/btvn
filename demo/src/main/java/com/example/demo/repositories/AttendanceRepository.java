package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import com.example.demo.models.Attendance;
import com.example.demo.models.Course;
import com.example.demo.models.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
	
	Optional<Attendance> findByUserAndCourse(User user, Course course);
	
	List<Attendance> findByUserOrderByJoinedDateDesc(User user);
	
	List<Attendance> findByCourseOrderByJoinedDateDesc(Course course);
	
	long countByCourse(Course course);
	
	void deleteByUserAndCourse(User user, Course course);
}
