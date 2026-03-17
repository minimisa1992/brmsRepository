package com.example.demo.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Book;
import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.CommentRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.service.BookService;
import com.example.demo.service.ReviewHelpfulService;
import com.example.demo.service.ReviewService;

@Controller
@RequestMapping("/booklist/reviewlist")
public class ReviewController {

	private final ReviewService reviewService;
	private final BookService bookService;
	private final ReviewHelpfulService reviewHelpfulService;
	private final ReviewRepository reviewRepository;
	private final CommentRepository commentRepository;

	public ReviewController(
			ReviewService reviewService,
			BookService bookService,
			ReviewHelpfulService reviewHelpfulService,
			ReviewRepository reviewRepository,
			CommentRepository commentRepository) {

		this.reviewService = reviewService;
		this.bookService = bookService;
		this.reviewHelpfulService = reviewHelpfulService;
		this.reviewRepository = reviewRepository;
		this.commentRepository = commentRepository;
	}

	// ============================================================
	// ★★★ レビュー詳細ページ → book/detail にリダイレクト ★★★
	// ============================================================
	@GetMapping("/review/{id}")
	public String reviewDetail(@PathVariable Long id,
			Model model,
			Authentication authentication) {

		Review review = reviewService.getReviewById(id);
		if (review == null) {
			model.addAttribute("errorMessage", "指定されたレビューが存在しません");
			return "booklist";
		}

		// helpful 数
		review.setHelpfulCount(reviewHelpfulService.countHelpful(review));

		// ログインユーザーが helpful 済みか
		boolean isHelpful = false;
		if (authentication != null) {
			UserInfo user = (UserInfo) authentication.getPrincipal();
			isHelpful = reviewHelpfulService.isHelpful(user, review);
		}
		review.setHelpful(isHelpful);

		// コメント一覧
		model.addAttribute("comments",
				commentRepository.findByReviewIdOrderByCreatedAtAsc(review.getId()));

		// ★ 正しい URL に修正
		return "redirect:/book/detail/" + review.getBook().getId();
	}

	// ============================================================
	// ★★★ レビュー投稿フォーム ★★★
	// ============================================================
	@GetMapping("/add/{bookId}")
	public String addForm(@PathVariable Long bookId, Model model) {
		Book book = bookService.findById(bookId);
		if (book == null) {
			model.addAttribute("errorMessage", "指定された書籍が存在しません");
			return "booklist";
		}
		model.addAttribute("review", new Review());
		model.addAttribute("book", book);
		return "reviewform";
	}

	// ============================================================
	// ★★★ 投稿処理 ★★★
	// ============================================================
	@PostMapping("/add/{bookId}")
	public String add(@PathVariable Long bookId,
			@ModelAttribute Review review,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {

		if (authentication == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "ログインが必要です");
			return "redirect:/login";
		}

		Book book = bookService.findById(bookId);
		if (book == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "指定された書籍が存在しません");
			return "redirect:/booklist";
		}

		UserInfo currentUser = (UserInfo) authentication.getPrincipal();

		review.setBook(book);
		review.setUser(currentUser);

		reviewService.saveReview(review);

		// ★ 正しい URL に修正
		return "redirect:/book/detail/" + bookId;
	}

	// ============================================================
	// ★★★ 編集フォーム ★★★
	// ============================================================
	@GetMapping("/edit/{id}")
	public String editForm(@PathVariable Long id,
			Authentication authentication,
			Model model) {

		Review review = reviewService.getReviewById(id);
		if (review == null) {
			model.addAttribute("errorMessage", "指定されたレビューが存在しません");
			return "booklist";
		}

		UserInfo currentUser = (UserInfo) authentication.getPrincipal();
		boolean isOwner = review.getUser().getId().equals(currentUser.getId());
		boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());

		if (!(isOwner || isAdmin)) {
			throw new AccessDeniedException("自分のレビューのみ編集できます（管理者は全件可能）");
		}

		model.addAttribute("review", review);
		return "reviewform";
	}

	// ============================================================
	// ★★★ 編集処理（画面遷移版） ★★★
	// ============================================================
	@PostMapping("/edit/{id}")
	public String edit(@PathVariable Long id,
			@ModelAttribute Review updatedReview,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {

		Review review = reviewService.getReviewById(id);
		if (review == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "指定されたレビューが存在しません");
			return "redirect:/booklist";
		}

		UserInfo currentUser = (UserInfo) authentication.getPrincipal();
		boolean isOwner = review.getUser().getId().equals(currentUser.getId());
		boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());

		if (!(isOwner || isAdmin)) {
			redirectAttributes.addFlashAttribute("errorMessage", "自分のレビューのみ編集できます（管理者は全件可能）");
			return "redirect:/book/detail/" + review.getBook().getId();
		}

		Book originalBook = review.getBook();

		review.setContent(updatedReview.getContent());
		review.setRating(updatedReview.getRating());
		review.setBook(originalBook);

		reviewService.saveReview(review);

		// ★ 正しい URL に修正
		return "redirect:/book/detail/" + review.getBook().getId();
	}

	// ============================================================
	// ★★★ 編集処理（モーダル版） ★★★
	// ============================================================
	@PostMapping("/update")
	public String updateReview(@ModelAttribute Review updatedReview,
			@AuthenticationPrincipal UserInfo currentUser,
			RedirectAttributes redirectAttributes) {

		Review review = reviewService.getReviewById(updatedReview.getId());
		if (review == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "指定されたレビューが存在しません");
			return "redirect:/booklist";
		}

		boolean isOwner = review.getUser().getId().equals(currentUser.getId());
		boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());

		if (!(isOwner || isAdmin)) {
			throw new AccessDeniedException("自分のレビューのみ編集できます（管理者は全件可能）");
		}

		Book originalBook = review.getBook();

		review.setContent(updatedReview.getContent());
		review.setRating(updatedReview.getRating());
		review.setBook(originalBook);

		reviewService.saveReview(review);

		// ★ 正しい URL に修正
		return "redirect:/book/detail/" + review.getBook().getId();
	}

	// ============================================================
	// ★★★ 削除処理 ★★★
	// ============================================================
	@PostMapping("/delete/{id}")
	public String delete(@PathVariable Long id,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {

		Review review = reviewService.getReviewById(id);
		if (review == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "指定されたレビューが存在しません");
			return "redirect:/booklist";
		}

		UserInfo currentUser = (UserInfo) authentication.getPrincipal();
		boolean isOwner = review.getUser().getId().equals(currentUser.getId());
		boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());

		if (!(isOwner || isAdmin)) {
			redirectAttributes.addFlashAttribute("errorMessage", "自分のレビューのみ削除できます（管理者は全件可能）");
			return "redirect:/book/detail/" + review.getBook().getId();
		}

		reviewService.deleteReview(id);

		// ★ 正しい URL に修正
		return "redirect:/book/detail/" + review.getBook().getId();
	}
}
