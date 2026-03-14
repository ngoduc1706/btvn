package com.example.demo.repositories;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.models.Course;
import com.example.demo.models.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

	List<Course> findAllByOrderByStartDateAscIdAsc();

	List<Course> findByStartDateAfterOrderByStartDateAscIdAsc(LocalDateTime dateTime);

	List<Course> findByLecturerOrderByStartDateAscIdAsc(User lecturer);
}
