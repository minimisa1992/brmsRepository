package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Book;
import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

	// ★ Book の外部キーでレビューを検索
	List<Review> findByBookId(Long bookId);

	// ★ 書籍IDでレビューを一括削除（Book削除時に使用）
	void deleteByBookId(Long bookId);

	// ユーザーごとのレビュー取得
	List<Review> findByUser(UserInfo user);

	// 書籍に紐づくレビュー一覧を取得
	List<Review> findByBook(Book book);

	// ★ Book と User を JOIN FETCH して全レビュー取得
	@Query("SELECT r FROM Review r JOIN FETCH r.book b JOIN FETCH r.user u")
	List<Review> findAllWithBookAndUser();

	// ★ 管理者ダッシュボード用：最近のレビュー（5件）
	List<Review> findTop5ByOrderByCreatedAtDesc();

	// ★ 管理者ダッシュボード用：rating の合計
	@Query("SELECT SUM(r.rating) FROM Review r")
	Integer sumRatings();
}
