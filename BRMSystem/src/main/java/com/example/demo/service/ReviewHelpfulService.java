package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Review;
import com.example.demo.entity.ReviewHelpful;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.ReviewHelpfulRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional // ★★★ これが必須 ★★★
public class ReviewHelpfulService {

	private final ReviewHelpfulRepository reviewHelpfulRepository;

	// ============================================================
	// ★★★ 既存：reviewId と userId で helpful を追加（互換用）★★★
	// ============================================================
	public int addHelpful(Long reviewId, Long userId) {

		if (reviewHelpfulRepository.existsByReviewIdAndUserId(reviewId, userId)) {
			return reviewHelpfulRepository.countByReviewId(reviewId);
		}

		ReviewHelpful helpful = new ReviewHelpful();
		helpful.setReviewId(reviewId);
		helpful.setUserId(userId);
		reviewHelpfulRepository.save(helpful);

		return reviewHelpfulRepository.countByReviewId(reviewId);
	}

	// ============================================================
	// ★★★ トグル用：UserInfo と Review を使うメソッド ★★★
	// ============================================================

	public boolean isHelpful(UserInfo user, Review review) {
		return reviewHelpfulRepository.existsByReviewIdAndUserId(
				review.getId(),
				user.getId());
	}

	public void addHelpful(UserInfo user, Review review) {
		ReviewHelpful helpful = new ReviewHelpful();
		helpful.setReviewId(review.getId());
		helpful.setUserId(user.getId());
		reviewHelpfulRepository.save(helpful);
	}

	public void removeHelpful(UserInfo user, Review review) {
		reviewHelpfulRepository.deleteByReviewIdAndUserId(
				review.getId(),
				user.getId());
	}

	public int countHelpful(Review review) {
		return reviewHelpfulRepository.countByReviewId(review.getId());
	}

	// ============================================================
	// ★★★ 既存：reviewId で helpful 数を取得（互換用）★★★
	// ============================================================
	public int countByReviewId(Long reviewId) {
		return reviewHelpfulRepository.countByReviewId(reviewId);
	}

	public boolean existsByReviewIdAndUserId(Long reviewId, Long userId) {
		return reviewHelpfulRepository.existsByReviewIdAndUserId(reviewId, userId);
	}

	// ============================================================
	// ★★★ 新規追加：レビュー削除時に helpful を一括削除 ★★★
	// ============================================================
	public void deleteByReviewId(Long reviewId) {
		reviewHelpfulRepository.deleteByReviewId(reviewId);
	}
}
