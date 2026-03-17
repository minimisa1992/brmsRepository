package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

	// 指定ユーザーの通知一覧（新着順）
	List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

	// 未読件数（ヘッダーのアラート用）
	int countByUserIdAndReadFlag(Long userId, boolean readFlag);

	// 未読通知一覧（「すべて既読にする」用）
	List<Notification> findByUserIdAndReadFlag(Long userId, boolean readFlag);

	// ★★★ レビュー削除時に関連通知を削除（今回追加）★★★
	void deleteByReviewId(Long reviewId);
}