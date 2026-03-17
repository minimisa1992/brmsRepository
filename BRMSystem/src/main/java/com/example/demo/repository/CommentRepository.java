package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	// ★ reviewId でコメント一覧を取得（昇順）
	List<Comment> findByReviewIdOrderByCreatedAtAsc(Long reviewId);

	// ★ 書籍削除時に、関連するコメントを一括削除
	void deleteByReview_Book_Id(Long bookId);
}
