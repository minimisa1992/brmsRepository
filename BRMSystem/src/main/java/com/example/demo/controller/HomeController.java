package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ホームコントローラー
 * 
 * @author 
 */

@Controller
public class HomeController {

	/**
	 * 初期表示（Home）
	 * 
	 * @return 表示画面
	 */
	@GetMapping("/home")
	public String home() {
		return "home"; // ← home.html を表示
	}
}
