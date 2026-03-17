package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.entity.Book;
import com.example.demo.entity.Comment;
import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.service.BookService;
import com.example.demo.service.CommentService;
import com.example.demo.service.FavoriteService;
import com.example.demo.service.ReviewHelpfulService;
import com.example.demo.service.ReviewService;

@Controller
public class BookDetailController {

	@Autowired
	private BookService bookService;

	@Autowired
	private ReviewService reviewService;

	@Autowired
	private ReviewHelpfulService reviewHelpfulService;

	@Autowired
	private FavoriteService favoriteService;

	@Autowired
	private CommentService commentService;

	/** ★ 書籍詳細ページ */
	@GetMapping("/book/detail/{bookId}")
	public String bookDetail(@PathVariable Long bookId,
			Model model,
			Authentication authentication) {

		// 本取得
		Book book = bookService.findById(bookId);
		if (book == null) {
			model.addAttribute("errorMessage", "指定された書籍が存在しません");
			return "booklist";
		}
		model.addAttribute("book", book);

		// ログインユーザー
		UserInfo currentUser = null;
		if (authentication != null) {
			currentUser = (UserInfo) authentication.getPrincipal();
		}

		// お気に入り
		boolean isFavorite = currentUser != null && favoriteService.isFavorite(currentUser, book);
		model.addAttribute("isFavorite", isFavorite);

		// レビュー一覧
		List<Review> reviews = reviewService.getReviewsByBookId(bookId);

		// helpful 情報付与
		for (Review r : reviews) {
			r.setHelpfulCount(reviewHelpfulService.countByReviewId(r.getId()));

			boolean isHelpful = currentUser != null &&
					reviewHelpfulService.existsByReviewIdAndUserId(r.getId(), currentUser.getId());

			r.setHelpful(isHelpful);
		}
		model.addAttribute("reviews", reviews);

		// 平均評価
		double avgRating = reviews.stream()
				.mapToInt(Review::getRating)
				.average()
				.orElse(0.0);
		model.addAttribute("avgRating", avgRating);

		// レビュー件数
		model.addAttribute("reviewCount", reviews.size());

		// モーダル用
		model.addAttribute("review", new Review());

		// コメント一覧
		Map<Long, List<Comment>> commentMap = new HashMap<>();
		for (Review r : reviews) {
			List<Comment> comments = commentService.findByReviewIdOrderByCreatedAtAsc(r.getId());
			commentMap.put(r.getId(), comments);
		}
		model.addAttribute("commentMap", commentMap);

		return "bookdetail";
	}

	/** ★ 書籍削除（本人 or 管理者） */
	@PostMapping("/book/detail/delete/{bookId}")
	public String deleteBook(@PathVariable Long bookId,
			Authentication authentication) {

		UserInfo currentUser = (authentication != null)
				? (UserInfo) authentication.getPrincipal()
				: null;

		Book book = bookService.findById(bookId);
		if (book == null) {
			throw new AccessDeniedException("指定された書籍が存在しません");
		}

		// 権限チェック
		boolean isOwner = currentUser != null &&
				book.getUser() != null &&
				book.getUser().getId().equals(currentUser.getId());

		boolean isAdmin = currentUser != null &&
				"ROLE_ADMIN".equals(currentUser.getRole());

		if (!isOwner && !isAdmin) {
			throw new AccessDeniedException("削除権限がありません");
		}

		// 関連データ削除
		favoriteService.deleteByBookId(bookId);
		reviewService.deleteByBookId(bookId);
		commentService.deleteByBookId(bookId);

		// 本体削除
		bookService.delete(bookId);

		return "redirect:/booklist";
	}
}
