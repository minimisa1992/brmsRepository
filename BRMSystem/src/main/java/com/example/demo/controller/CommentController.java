package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Comment;
import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.service.CommentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CommentController {

	private final CommentService commentService;
	private final ReviewRepository reviewRepository;

	// ============================================================
	// ★★★ コメント追加 ★★★
	// ============================================================
	@PostMapping("/comment/add")
	public String addComment(
			@RequestParam("reviewId") Long reviewId,
			@RequestParam("content") String content) {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		UserInfo user = (UserInfo) auth.getPrincipal();

		Review review = reviewRepository.findById(reviewId).orElse(null);
		if (review == null) {
			return "redirect:/booklist";
		}

		commentService.addComment(user, review, content);

		Long bookId = review.getBook().getId();
		return "redirect:/book/detail/" + bookId;
	}

	// ============================================================
	// ★★★ コメント削除 ★★★
	// ============================================================
	@PostMapping("/comment/delete/{id}")
	public String deleteComment(@PathVariable Long id) {

		Comment comment = commentService.findById(id);
		if (comment == null) {
			return "redirect:/booklist";
		}

		Long bookId = comment.getReview().getBook().getId();

		commentService.delete(id);

		return "redirect:/book/detail/" + bookId;
	}
}
