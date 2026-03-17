package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ReviewHelpful;

public interface ReviewHelpfulRepository extends JpaRepository<ReviewHelpful, Long> {

	// ★ helpful 済みか判定
	boolean existsByReviewIdAndUserId(Long reviewId, Long userId);

	// ★ helpful を削除（トグル OFF）
	void deleteByReviewIdAndUserId(Long reviewId, Long userId);

	// ★ helpful 数を取得
	int countByReviewId(Long reviewId);

	// ★ レビュー削除時に helpful を一括削除（今回追加）
	void deleteByReviewId(Long reviewId);
}
