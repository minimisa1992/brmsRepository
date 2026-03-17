package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Book;
import com.example.demo.entity.Favorite;
import com.example.demo.entity.UserInfo;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

	// ★ 1. ユーザーのお気に入り一覧を取得（プロフィールで使用）
	List<Favorite> findByUser(UserInfo user);

	// ★ 2. ユーザーが特定の本をお気に入り済みかチェック（追加時の重複防止）
	Optional<Favorite> findByUserAndBook(UserInfo user, Book book);

	// ★ 3. お気に入り解除用
	void deleteByUserAndBook(UserInfo user, Book book);

	// ★ 4. お気に入り削除
	void deleteByBook_Id(Long bookId);
}