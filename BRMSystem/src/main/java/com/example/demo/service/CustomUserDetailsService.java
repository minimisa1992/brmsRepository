package com.example.demo.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.repository.UserInfoRepository;

/**
 * Spring Security 用のユーザー情報取得サービス
 * ログイン時に loginId をキーにユーザーを検索し、UserInfo を返す
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserInfoRepository userInfoRepository;

	public CustomUserDetailsService(UserInfoRepository userInfoRepository) {
		this.userInfoRepository = userInfoRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
		return userInfoRepository.findByLoginId(loginId)
				.orElseThrow(() -> new UsernameNotFoundException("ユーザーが存在しません: " + loginId));
	}
}
