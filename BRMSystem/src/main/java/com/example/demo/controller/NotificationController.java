package com.example.demo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.Notification;
import com.example.demo.entity.UserInfo;
import com.example.demo.service.NotificationService;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	/** 通知一覧 */
	@GetMapping("")
	public String list(@AuthenticationPrincipal UserInfo user, Model model) {

		// ★ UserInfo ではなく user の id を渡す
		List<Notification> notifications = notificationService.getNotifications(user.getId());

		model.addAttribute("notifications", notifications);
		return "notificationlist";
	}

	/** 通知を既読にする */
	@PostMapping("/read/{id}")
	public String markAsRead(@PathVariable Long id) {
		notificationService.markAsRead(id);
		return "redirect:/notifications";
	}
}