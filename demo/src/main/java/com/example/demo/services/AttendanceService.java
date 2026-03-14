package com.example.demo.services;

import java.util.List;
import java.util.Optional;

import com.example.demo.models.Attendance;
import com.example.demo.models.Course;
import com.example.demo.models.User;
import com.example.demo.repositories.AttendanceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceService {
	private final AttendanceRepository attendanceRepository;

	public AttendanceService(AttendanceRepository attendanceRepository) {
		this.attendanceRepository = attendanceRepository;
	}

	public boolean isMember(User user, Course course) {
		return attendanceRepository.findByUserAndCourse(user, course).isPresent();
	}

	@Transactional
	public Attendance join(User user, Course course) {
		if (isMember(user, course)) {
			return findByUserAndCourse(user, course).get();
		}
		Attendance attendance = new Attendance(user, course);
		return attendanceRepository.save(attendance);
	}

	@Transactional
	public void leave(User user, Course course) {
		attendanceRepository.deleteByUserAndCourse(user, course);
	}

	public Optional<Attendance> findByUserAndCourse(User user, Course course) {
		return attendanceRepository.findByUserAndCourse(user, course);
	}

	public List<Attendance> findByUser(User user) {
		return attendanceRepository.findByUserOrderByJoinedDateDesc(user);
	}

	public List<Attendance> findByCourse(Course course) {
		return attendanceRepository.findByCourseOrderByJoinedDateDesc(course);
	}

	public long countByCourse(Course course) {
		return attendanceRepository.countByCourse(course);
	}
}
