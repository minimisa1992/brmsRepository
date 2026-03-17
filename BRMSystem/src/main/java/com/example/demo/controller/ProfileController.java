package com.example.demo.controller;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.entity.Profile;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.ProfileRepository;
import com.example.demo.repository.UserInfoRepository;
import com.example.demo.service.FavoriteService;
import com.example.demo.service.ReviewService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProfileController {

	private final ReviewService reviewService;
	private final FavoriteService favoriteService;
	private final ProfileRepository profileRepository;
	private final UserInfoRepository userInfoRepository;

	// ▼ プロフィール画面
	@GetMapping("/profile")
	public String profile(Model model,
			@AuthenticationPrincipal UserInfo user) {

		// プロフィールが無ければ作成
		if (user.getProfile() == null) {
			Profile profile = new Profile();
			profile.setUser(user);
			profileRepository.save(profile);
			user.setProfile(profile);
		}

		model.addAttribute("user", user);
		model.addAttribute("reviews", reviewService.getReviewsByUser(user));
		model.addAttribute("favorites", favoriteService.getFavorites(user));

		return "profile";
	}

	// ▼ 編集画面表示
	@GetMapping("/profile/edit")
	public String editProfile(Model model,
			@AuthenticationPrincipal UserInfo user) {

		// プロフィールが無ければ作成
		if (user.getProfile() == null) {
			Profile profile = new Profile();
			profile.setUser(user);
			profileRepository.save(profile);
			user.setProfile(profile);
		}

		model.addAttribute("profile", user.getProfile());
		return "profile_edit";
	}

	// ▼ 編集内容の保存
	@PostMapping("/profile/edit")
	public String updateProfile(@ModelAttribute Profile profileForm,
			@AuthenticationPrincipal UserInfo user) {

		// ▼ Profile の更新
		Profile profile = user.getProfile();
		profile.setGender(profileForm.getGender());
		profile.setIntroduction(profileForm.getIntroduction());
		profile.setFavoriteBook(profileForm.getFavoriteBook());
		profile.setProfileImage(profileForm.getProfileImage());
		profileRepository.save(profile);

		// ▼ UserInfo（username）の更新
		if (profileForm.getUser() != null &&
				profileForm.getUser().getUsername() != null &&
				!profileForm.getUser().getUsername().isBlank()) {

			user.setUsername(profileForm.getUser().getUsername());
			userInfoRepository.save(user);
		}

		// ▼ Spring Security のセッションを更新（超重要）
		Authentication newAuth = new UsernamePasswordAuthenticationToken(
				user, user.getPassword(), user.getAuthorities());
		SecurityContextHolder.getContext().setAuthentication(newAuth);

		return "redirect:/profile";
	}
}
