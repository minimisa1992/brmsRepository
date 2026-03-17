package com.example.demo.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.constant.MessageConst;
import com.example.demo.form.SignupForm;
import com.example.demo.service.SignupService;
import com.example.demo.util.AppUtil;

import lombok.RequiredArgsConstructor;

/**
 * ユーザー登録画面 Controller
 */
@Controller
@RequiredArgsConstructor
public class SignupController {

	// ユーザー登録画面 service
	private final SignupService service;

	// メッセージソース
	private final MessageSource messageSoucer;

	/**
	 * 初期表示
	 */
	@GetMapping("/signup")
	public String view(SignupForm form) {
		return "signup";
	}

	/**
	 * ユーザー登録処理
	 */
	@PostMapping("/signup")
	public String signup(Model model, SignupForm form) {

		// ロールをセット
		form.setRole("ROLE_USER");

		// ★ メッセージを複数持てるようにする
		List<String> messages = new ArrayList<>();

		// ★ ログインID重複チェック
		if (service.existsLoginId(form.getLoginId())) {
			messages.add(AppUtil.getMessage(messageSoucer, "signup.existedLoginId"));
		}

		// ★ ユーザーネーム重複チェック
		if (service.existsUsername(form.getUsername())) {
			messages.add(AppUtil.getMessage(messageSoucer, "signup.existedUsername"));
		}

		// ★ どちらか1つでも重複していたら画面に戻す
		if (!messages.isEmpty()) {
			model.addAttribute("messages", messages);
			return "signup";
		}

		// ★ 登録処理（戻り値は使わない）
		service.resistUserInfo(form);

		// ★ 登録成功メッセージ
		var successMsg = AppUtil.getMessage(messageSoucer, MessageConst.SIGNUP_RESIST_SUCCEED);
		model.addAttribute("messages", List.of(successMsg));

		return "signup";
	}
}