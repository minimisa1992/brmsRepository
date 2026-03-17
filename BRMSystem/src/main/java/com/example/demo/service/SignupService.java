package com.example.demo.service;

import java.util.Optional;

import org.dozer.Mapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entity.UserInfo;
import com.example.demo.form.SignupForm;
import com.example.demo.repository.UserInfoRepository;

import lombok.RequiredArgsConstructor;

/**
 * ユーザー登録画面 service
 */
@Service
@RequiredArgsConstructor
public class SignupService {

	private final UserInfoRepository repository;
	private final Mapper mapper;
	private final PasswordEncoder passwordEncoder;

	/**
	 * ログインIDの存在チェック
	 */
	public boolean existsLoginId(String loginId) {
		return repository.findByLoginId(loginId).isPresent();
	}

	/**
	 * ユーザーネームの存在チェック
	 */
	public boolean existsUsername(String username) {
		return repository.findByUsername(username).isPresent();
	}

	/**
	 * ユーザー登録処理
	 */
	public Optional<UserInfo> resistUserInfo(SignupForm form) {

		// 既に同じログインIDが存在する場合は登録しない
		var userInfoExistedOpt = repository.findByLoginId(form.getLoginId());
		if (userInfoExistedOpt.isPresent()) {
			return Optional.empty();
		}

		// Form → Entity へ変換
		var userInfo = mapper.map(form, UserInfo.class);

		// パスワードをハッシュ化
		var encodedPassword = passwordEncoder.encode(form.getPassword());
		userInfo.setPassword(encodedPassword);

		// 新規登録ユーザーは必ず ROLE_USER を付与
		userInfo.setRole("ROLE_USER");

		// 保存して返す
		return Optional.of(repository.save(userInfo));
	}
}