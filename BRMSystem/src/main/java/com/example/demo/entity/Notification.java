package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import lombok.Data;

@Entity
@Table(name = "notification")
@Data
public class Notification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 通知を受け取るユーザーID
	@Column(name = "user_id", nullable = false)
	private Long userId;

	// アクションしたユーザーID（コメントした人 / 役に立ったを押した人）
	@Column(name = "actor_id", nullable = false)
	private Long actorId;

	// 通知タイプ（"comment" / "like"）
	@Column(name = "type", nullable = false, length = 100)
	private String type;

	// 対象のレビューID
	@Column(name = "review_id", nullable = false)
	private Long reviewId;

	// ★ 対象の書籍ID（通知 → bookdetail に飛ぶために必須）
	@Column(name = "book_id", nullable = false)
	private Long bookId;

	// 既読フラグ（0/1）
	@Column(name = "read_flag")
	private Boolean readFlag;

	// 作成日時（DB側で自動設定）
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// ================================
	// ★ 表示用フィールド（DBに保存しない）
	// ================================

	// アクションしたユーザー名
	@Transient
	private String actorName;
}