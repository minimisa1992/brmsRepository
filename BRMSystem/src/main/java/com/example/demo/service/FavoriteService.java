package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Book;
import com.example.demo.entity.Favorite;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.FavoriteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FavoriteService {

	private final FavoriteRepository favoriteRepository;

	/**
	 * お気に入り追加
	 */
	@Transactional
	public boolean addFavorite(UserInfo user, Book book) {

		// すでにお気に入り済みかチェック
		Optional<Favorite> existed = favoriteRepository.findByUserAndBook(user, book);
		if (existed.isPresent()) {
			return false; // 追加しない（重複）
		}

		// 新規作成
		Favorite favorite = new Favorite();
		favorite.setUser(user);
		favorite.setBook(book);

		favoriteRepository.save(favorite);
		return true;
	}

	/**
	 * お気に入り解除
	 */
	@Transactional
	public void removeFavorite(UserInfo user, Book book) {
		favoriteRepository.deleteByUserAndBook(user, book);
	}

	/**
	 * ユーザーのお気に入り一覧取得
	 */
	public List<Favorite> getFavorites(UserInfo user) {
		return favoriteRepository.findByUser(user);
	}

	/**
	 * お気に入り済みかどうか判定
	 */
	public boolean isFavorite(UserInfo user, Book book) {
		return favoriteRepository.findByUserAndBook(user, book).isPresent();
	}

	/**
	 * ★ 本IDを指定してお気に入りを全削除（本削除前に必須）
	 */
	@Transactional
	public void deleteByBookId(Long bookId) {
		favoriteRepository.deleteByBook_Id(bookId);
	}
}