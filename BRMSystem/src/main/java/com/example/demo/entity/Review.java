package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import com.example.demo.util.TimeAgoUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.ToString;

@Entity
@Data
@ToString(exclude = { "book", "user", "comments" })
public class Review {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// レビュー本文
	@Column(nullable = false, columnDefinition = "TEXT")
	private String content;

	// 評価（1〜5）
	@Column(nullable = false)
	@Min(1)
	@Max(5)
	private Integer rating;

	// 書籍との関連
	@ManyToOne
	@JoinColumn(name = "book_id", nullable = false)
	@JsonIgnore
	private Book book;

	// 投稿者との関連
	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	@JsonIgnore
	private UserInfo user;

	// コメント一覧
	@OneToMany(mappedBy = "review", cascade = jakarta.persistence.CascadeType.REMOVE, orphanRemoval = true)
	@JsonIgnore
	private List<Comment> comments;

	// 投稿日時
	@Column(nullable = false)
	private LocalDateTime createdAt;

	// ★ 自動セット（Book と同じ）
	@PrePersist
	public void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	// ================================
	// 表示用フィールド（DBに保存しない）
	// ================================
	@Transient
	private long helpfulCount;

	@Transient
	private boolean isHelpful;

	// コメント数
	@Transient
	public int getCommentCount() {
		return comments != null ? comments.size() : 0;
	}

	// 経過時間（例：「約2年前」）
	@Transient
	public String getTimeAgo() {
		return TimeAgoUtils.toTimeAgo(createdAt);
	}
}
