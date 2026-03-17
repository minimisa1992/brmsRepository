package com.example.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Book;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.BookRepository;
import com.example.demo.service.FavoriteService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class FavoriteController {

	private final FavoriteService favoriteService;
	private final BookRepository bookRepository;

	/** お気に入り追加 */
	@PostMapping("/favorite/add/{bookId}")
	public String addFavorite(
			@PathVariable Long bookId,
			@AuthenticationPrincipal UserInfo user) {

		Book book = bookRepository.findById(bookId).orElse(null);
		if (book != null) {

			// ★ すでにお気に入り済みなら "ALREADY" を返す
			if (favoriteService.isFavorite(user, book)) {
				return "ALREADY";
			}

			favoriteService.addFavorite(user, book);
			return "ADDED"; // ★ JS が判定できる文字列
		}

		return "ERROR";
	}

	/** お気に入り解除 */
	@PostMapping("/favorite/remove/{bookId}")
	public String removeFavorite(
			@PathVariable Long bookId,
			@AuthenticationPrincipal UserInfo user) {

		Book book = bookRepository.findById(bookId).orElse(null);
		if (book != null) {

			// ★ お気に入りでなければ "NOT_FAVORITE"
			if (!favoriteService.isFavorite(user, book)) {
				return "NOT_FAVORITE";
			}

			favoriteService.removeFavorite(user, book);
			return "REMOVED"; // ★ JS が判定できる文字列
		}

		return "ERROR";
	}
}