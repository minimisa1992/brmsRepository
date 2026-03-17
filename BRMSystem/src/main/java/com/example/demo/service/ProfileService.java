package com.example.demo.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.ReviewRepository;

@Service
public class ProfileService {

	private final ReviewRepository reviewRepository;

	public ProfileService(ReviewRepository reviewRepository) {
		this.reviewRepository = reviewRepository;
	}

	/**
	 * ログイン中のユーザー情報を取得
	 */
	public UserInfo getLoginUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return (UserInfo) auth.getPrincipal();
	}

	/**
	 * ログインユーザーが投稿したレビュー一覧を取得
	 */
	public List<Review> getUserReviews(UserInfo user) {
		return reviewRepository.findByUser(user);
	}
}
