package com.example.demo.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "following", uniqueConstraints = {
	@UniqueConstraint(columnNames = {"follower_id", "followee_id"})
})
public class Following {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "follower_id", nullable = false)
	private User follower;

	@ManyToOne
	@JoinColumn(name = "followee_id", nullable = false)
	private User followee;

	@Column(name = "followed_date", nullable = false)
	private LocalDateTime followedDate;

	public Following() {}

	public Following(User follower, User followee) {
		this.follower = follower;
		this.followee = followee;
		this.followedDate = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getFollower() {
		return follower;
	}

	public void setFollower(User follower) {
		this.follower = follower;
	}

	public User getFollowee() {
		return followee;
	}

	public void setFollowee(User followee) {
		this.followee = followee;
	}

	public LocalDateTime getFollowedDate() {
		return followedDate;
	}

	public void setFollowedDate(LocalDateTime followedDate) {
		this.followedDate = followedDate;
	}
}
