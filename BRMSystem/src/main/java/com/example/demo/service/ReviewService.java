package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

	private final ReviewRepository reviewRepository;
	private final BookService bookService;
	private final ReviewHelpfulService reviewHelpfulService;
	private final NotificationService notificationService; // ★ これが必須！

	/** 全レビュー一覧 */
	public List<Review> getAllReviews() {
		return reviewRepository.findAll();
	}

	/** Book・User を JOIN FETCH */
	public List<Review> findAllWithBookAndUser() {
		return reviewRepository.findAllWithBookAndUser();
	}

	/** 書籍ごとのレビュー一覧 */
	public List<Review> getReviewsByBookId(Long bookId) {
		return reviewRepository.findByBookId(bookId);
	}

	/** ユーザーごとのレビュー一覧 */
	public List<Review> getReviewsByUser(UserInfo user) {
		return reviewRepository.findByUser(user);
	}

	/** レビュー取得（null 許容） */
	public Review findById(Long id) {
		return reviewRepository.findById(id).orElse(null);
	}

	/** レビュー取得（存在しない場合は例外） */
	public Review getReviewById(Long id) {
		return reviewRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("指定されたレビューが存在しません: id=" + id));
	}

	/** レビュー保存 */
	public Review saveReview(Review review) {

		if (review.getCreatedAt() == null) {
			review.setCreatedAt(LocalDateTime.now());
		}

		if (review.getRating() == null) {
			review.setRating(1);
		}

		return reviewRepository.save(review);
	}

	// ============================================================
	// ★★★ レビュー削除（通知 → helpful → review → rating）★★★
	// ============================================================
	@Transactional
	public void deleteReview(Long id) {

		// 1. 通知を先に削除（外部キー制約の原因）
		notificationService.deleteByReviewId(id);

		// 2. helpful を削除
		reviewHelpfulService.deleteByReviewId(id);

		// 3. review 本体を削除
		Review review = getReviewById(id);
		Long bookId = review.getBook().getId();

		reviewRepository.deleteById(id);

		// 4. レーティング再計算
		bookService.updateBookRating(bookId);
	}

	/** 本人チェック付き削除 */
	@Transactional
	public void deleteReview(Long id, UserInfo currentUser) {

		Review review = getReviewById(id);

		if (!review.getUser().equals(currentUser)) {
			throw new AccessDeniedException("自分のレビューのみ削除できます");
		}

		// 1. 通知削除
		notificationService.deleteByReviewId(id);

		// 2. helpful 削除
		reviewHelpfulService.deleteByReviewId(id);

		Long bookId = review.getBook().getId();

		// 3. review 削除
		reviewRepository.deleteById(id);

		// 4. rating 更新
		bookService.updateBookRating(bookId);
	}

	/** 書籍IDに紐づくレビューを一括削除（Book 削除時用） */
	@Transactional
	public void deleteByBookId(Long bookId) {

		List<Review> reviews = reviewRepository.findByBookId(bookId);

		for (Review r : reviews) {
			notificationService.deleteByReviewId(r.getId());
			reviewHelpfulService.deleteByReviewId(r.getId());
		}

		reviewRepository.deleteByBookId(bookId);
	}
}
