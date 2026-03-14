package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import com.example.demo.models.Following;
import com.example.demo.models.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowingRepository extends JpaRepository<Following, Long> {
	
	Optional<Following> findByFollowerAndFollowee(User follower, User followee);
	
	List<Following> findByFollowerOrderByFollowedDateDesc(User follower);
	
	List<Following> findByFolloweeOrderByFollowedDateDesc(User followee);
	
	long countByFollowee(User followee);
	
	void deleteByFollowerAndFollowee(User follower, User followee);
}
