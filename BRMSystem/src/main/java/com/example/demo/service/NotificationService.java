package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Notification;
import com.example.demo.entity.Review;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.NotificationRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserInfoRepository;

@Service
public class NotificationService {

	private final NotificationRepository notificationRepository;
	private final UserInfoRepository userInfoRepository;
	private final ReviewRepository reviewRepository;

	public NotificationService(NotificationRepository notificationRepository,
			UserInfoRepository userInfoRepository,
			ReviewRepository reviewRepository) {
		this.notificationRepository = notificationRepository;
		this.userInfoRepository = userInfoRepository;
		this.reviewRepository = reviewRepository;
	}

	/**
	 * 通知を作成する
	 */
	public void createNotification(Long userId, Long actorId, String type, Long reviewId) {

		// レビューを取得（書籍IDを取るために必要）
		Review review = reviewRepository.findById(reviewId).orElse(null);
		if (review == null) {
			return; // レビューが無ければ通知を作らない
		}

		Notification notification = new Notification();
		notification.setUserId(userId); // 通知を受け取る人
		notification.setActorId(actorId); // アクションした人
		notification.setType(type); // "comment" or "like"
		notification.setReviewId(reviewId);
		notification.setBookId(review.getBook().getId()); // ★ 書籍IDをセット
		notification.setReadFlag(false); // 未読で作成

		notificationRepository.save(notification);
	}

	/**
	 * 指定ユーザーの通知一覧（新着順）
	 * ★ actorName をセットする
	 */
	public List<Notification> getNotifications(Long userId) {

		List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

		for (Notification n : list) {

			// アクションしたユーザー名を取得
			UserInfo actor = userInfoRepository.findById(n.getActorId()).orElse(null);

			if (actor != null) {
				n.setActorName(actor.getUsername());
			}
		}

		return list;
	}

	/**
	 * 未読通知の件数（ヘッダーのアラート用）
	 */
	public int countUnread(Long userId) {
		return notificationRepository.countByUserIdAndReadFlag(userId, false);
	}

	/**
	 * 通知を既読にする
	 */
	public void markAsRead(Long notificationId) {
		Notification n = notificationRepository.findById(notificationId).orElse(null);
		if (n != null && !Boolean.TRUE.equals(n.getReadFlag())) {
			n.setReadFlag(true);
			notificationRepository.save(n);
		}
	}

	/**
	 * 全通知を既読にする
	 */
	public void markAllAsRead(Long userId) {
		List<Notification> list = notificationRepository.findByUserIdAndReadFlag(userId, false);

		for (Notification n : list) {
			n.setReadFlag(true);
		}

		notificationRepository.saveAll(list);
	}

	/**
	 * ★★★ レビュー削除時に関連通知を削除（今回追加）★★★
	 */
	@Transactional
	public void deleteByReviewId(Long reviewId) {
		notificationRepository.deleteByReviewId(reviewId);
	}
}
