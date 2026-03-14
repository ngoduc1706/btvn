package com.example.demo.services;

import java.util.List;
import java.util.Optional;

import com.example.demo.models.Following;
import com.example.demo.models.User;
import com.example.demo.repositories.FollowingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowingService {
	private final FollowingRepository followingRepository;

	public FollowingService(FollowingRepository followingRepository) {
		this.followingRepository = followingRepository;
	}

	public boolean isFollowing(User follower, User followee) {
		if (follower.getId().equals(followee.getId())) {
			return false;
		}
		return followingRepository.findByFollowerAndFollowee(follower, followee).isPresent();
	}

	@Transactional
	public Following follow(User follower, User followee) {
		if (follower.getId().equals(followee.getId())) {
			return null;
		}
		if (isFollowing(follower, followee)) {
			return findByFollowerAndFollowee(follower, followee).get();
		}
		Following following = new Following(follower, followee);
		return followingRepository.save(following);
	}

	@Transactional
	public void unfollow(User follower, User followee) {
		followingRepository.deleteByFollowerAndFollowee(follower, followee);
	}

	public Optional<Following> findByFollowerAndFollowee(User follower, User followee) {
		return followingRepository.findByFollowerAndFollowee(follower, followee);
	}

	public List<Following> findByFollower(User follower) {
		return followingRepository.findByFollowerOrderByFollowedDateDesc(follower);
	}

	public List<Following> findByFollowee(User followee) {
		return followingRepository.findByFolloweeOrderByFollowedDateDesc(followee);
	}

	public long countByFollowee(User followee) {
		return followingRepository.countByFollowee(followee);
	}
}
