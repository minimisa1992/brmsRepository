package com.example.demo.entity;

import java.util.Collection;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Data;

@Entity
@Data
public class UserInfo implements UserDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ▼ 認証に使うログインID（user01 など）
	private String loginId;

	private String password;

	// ▼ 画面に表示するユーザーネーム（Takana など）
	private String username;

	private String role;

	@OneToOne(mappedBy = "user")
	private Profile profile;

	// ▼ Spring Security が認証に使うユーザー名（画面表示用の username を返す）
	@Override
	public String getUsername() {
		return username; // ← これが正解！
	}

	// ▼ 認証に使うログインIDは別メソッドで取得
	public String getLoginId() {
		return loginId;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(() -> role);
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}
