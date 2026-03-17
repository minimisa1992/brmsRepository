package com.example.demo.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.service.NotificationService;
import com.example.demo.service.ReviewHelpfulService;
import com.example.demo.service.ReviewService;

@Controller
public class ReviewHelpfulController {

	@Autowired
	private ReviewHelpfulService reviewHelpfulService;

	@Autowired
	private ReviewService reviewService;

	@Autowired
	private NotificationService notificationService;

	// ============================================================
	// ★★★ helpful の ON/OFF トグル（Ajax）★★★
	// ============================================================
	@PostMapping("/review/helpful/{reviewId}")
	@ResponseBody
	public Map<String, Object> toggleHelpful(
			@PathVariable Long reviewId,
			Authentication authentication) {

		UserInfo currentUser = (UserInfo) authentication.getPrincipal();

		Review review = reviewService.findById(reviewId);

		boolean alreadyHelpful = reviewHelpfulService.existsByReviewIdAndUserId(
				reviewId,
				currentUser.getId());

		boolean isHelpful;

		if (alreadyHelpful) {
			// ★ すでに押している → 解除
			reviewHelpfulService.removeHelpful(currentUser, review);
			isHelpful = false;
		} else {
			// ★ 押していない → 追加
			reviewHelpfulService.addHelpful(currentUser, review);
			isHelpful = true;

			// ★ 通知（自分のレビューには送らない）
			Long reviewOwnerId = review.getUser().getId();
			if (!reviewOwnerId.equals(currentUser.getId())) {
				notificationService.createNotification(
						reviewOwnerId,
						currentUser.getId(),
						"like",
						reviewId);
			}
		}

		// ★ 最新 helpful 数
		int helpfulCount = reviewHelpfulService.countHelpful(review);

		// ★ Ajax に返す JSON
		Map<String, Object> response = new HashMap<>();
		response.put("helpfulCount", helpfulCount);
		response.put("isHelpful", isHelpful);

		return response;
	}
}