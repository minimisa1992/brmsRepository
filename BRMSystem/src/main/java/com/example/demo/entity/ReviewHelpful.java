package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "review_helpful") // DBのテーブル名に合わせる
@Data
public class ReviewHelpful {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "review_id", nullable = false)
	private Long reviewId;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;
}