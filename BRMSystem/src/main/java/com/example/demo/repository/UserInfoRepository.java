package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.UserInfo;

/**
 * ユーザー情報テーブル Repository
 *
 * JpaRepository を継承することで基本的な CRUD 操作が自動生成される。
 * 第1引数: 対象の Entity クラス
 * 第2引数: 主キーの型（UserInfo の id は Long 型）
 */
@Repository
public interface UserInfoRepository extends JpaRepository<UserInfo, Long> {

	/**
	 * ログインIDでユーザーを検索
	 * 認証処理で使用される
	 */
	Optional<UserInfo> findByLoginId(String loginId);

	/**
	 * ユーザーネームで検索（サインアップ重複チェックなどで使用）
	 */
	Optional<UserInfo> findByUsername(String username);

	/**
	 * 権限で検索（ROLE_USER / ROLE_ADMIN）
	 */
	Optional<UserInfo> findByRole(String role);
}