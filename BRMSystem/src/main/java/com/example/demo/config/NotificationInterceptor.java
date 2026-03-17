package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.example.demo.entity.UserInfo;
import com.example.demo.service.NotificationService;

@Component
public class NotificationInterceptor implements HandlerInterceptor {

	private final NotificationService notificationService;

	public NotificationInterceptor(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@Override
	public void postHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler,
			ModelAndView modelAndView) throws Exception {

		// View を返さない API などでは modelAndView が null のことがあるのでガード
		if (modelAndView == null)
			return;

		// ログイン中のユーザーを取得
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth != null && auth.getPrincipal() instanceof UserInfo user) {

			// ★ UserInfo ではなく userId（Long）を渡す
			long unread = notificationService.countUnread(user.getId());

			// ★ model に unreadCount を追加
			modelAndView.addObject("unreadCount", unread);
		}
	}
}