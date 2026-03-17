package com.example.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.UserInfo;
import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.NotificationService;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

	private final AdminDashboardService dashboardService;
	private final NotificationService notificationService;

	public AdminDashboardController(AdminDashboardService dashboardService,
			NotificationService notificationService) {
		this.dashboardService = dashboardService;
		this.notificationService = notificationService;
	}

	/** 管理者ダッシュボード表示 */
	@GetMapping("/dashboard")
	public String dashboard(@AuthenticationPrincipal UserInfo user, Model model) {

		// 未読件数
		model.addAttribute("unreadCount", notificationService.countUnread(user.getId()));

		// 統計情報
		model.addAttribute("totalBooks", dashboardService.getTotalBooks());
		model.addAttribute("totalReviews", dashboardService.getTotalReviews());
		model.addAttribute("averageRating", dashboardService.getAverageRating());
		model.addAttribute("activity", dashboardService.getActivity());

		// 最近のレビュー
		model.addAttribute("recentReviews", dashboardService.getRecentReviews());

		// 最近追加された書籍
		model.addAttribute("recentBooks", dashboardService.getRecentBooks());

		// 高評価の書籍（ここが問題のデータ）
		model.addAttribute("topRatedBooks", dashboardService.getTopRatedBooks());

		return "admindashboard";
	}
}
