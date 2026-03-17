package com.example.demo.form;

import lombok.Data;

/**
 * ユーザー登録画面
 * 
 *@author minim
 */
@Data
public class SignupForm {

	private String loginId; // ログインID
	private String password; // パスワード
	private String email; // メールアドレス

	// ★ 追加：ユーザー名（DB の username に対応）
	private String username;

	// ★ 追加：権限（Dozer がコピーできるように）
	private String role;
}