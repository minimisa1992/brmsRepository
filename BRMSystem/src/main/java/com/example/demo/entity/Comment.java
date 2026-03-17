package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

import com.example.demo.util.TimeAgoUtils;

import lombok.Data;

@Entity
@Data
public class Comment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "review_id", nullable = false)
	private Review review;

	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	private UserInfo user;

	@Column(nullable = false)
	private String content;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	// ★ 経過時間（Review と同じ仕組み）
	@Transient
	public String getTimeAgo() {
		return TimeAgoUtils.toTimeAgo(createdAt);
	}
}