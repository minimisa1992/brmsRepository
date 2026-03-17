package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Comment;
import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.CommentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService {

	private final CommentRepository commentRepository;
	private final NotificationService notificationService;

	// ============================================================
	// ★★★ コメント追加（通知つき） ★★★
	// ============================================================
	@Transactional
	public void addComment(UserInfo user, Review review, String content) {

		Comment comment = new Comment();
		comment.setUser(user);
		comment.setReview(review);
		comment.setContent(content);
		comment.setCreatedAt(LocalDateTime.now());

		// ★ DB に確実に保存
		commentRepository.saveAndFlush(comment);

		// ★ 通知（自分のレビューには送らない）
		Long reviewOwnerId = review.getUser().getId();
		Long actorId = user.getId();

		if (!reviewOwnerId.equals(actorId)) {
			notificationService.createNotification(
					reviewOwnerId,
					actorId,
					"comment",
					review.getId());
		}
	}

	// ============================================================
	// ★★★ コメント一覧取得（レビューIDごと） ★★★
	// ============================================================
	public List<Comment> findByReviewIdOrderByCreatedAtAsc(Long reviewId) {
		return commentRepository.findByReviewIdOrderByCreatedAtAsc(reviewId);
	}

	// ============================================================
	// ★★★ コメント1件取得（削除用） ★★★
	// ============================================================
	public Comment findById(Long id) {
		return commentRepository.findById(id).orElse(null);
	}

	// ============================================================
	// ★★★ コメント削除 ★★★
	// ============================================================
	@Transactional
	public void delete(Long id) {
		commentRepository.deleteById(id);
	}

	// ============================================================
	// ★★★ 書籍IDに紐づくコメントを一括削除（Book削除時に使用） ★★★
	// ============================================================
	@Transactional
	public void deleteByBookId(Long bookId) {
		commentRepository.deleteByReview_Book_Id(bookId);
	}
}
