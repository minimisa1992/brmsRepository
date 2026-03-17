package com.example.demo.util;

import java.time.Duration;
import java.time.LocalDateTime;

public class TimeAgoUtils {

	public static String toTimeAgo(LocalDateTime time) {
		if (time == null)
			return "";

		Duration d = Duration.between(time, LocalDateTime.now());

		long seconds = d.getSeconds();
		long minutes = seconds / 60;
		long hours = minutes / 60;
		long days = hours / 24;
		long months = days / 30;
		long years = days / 365;

		if (years > 0)
			return "約" + years + "年前";
		if (months > 0)
			return "約" + months + "ヶ月前";
		if (days > 0)
			return "約" + days + "日前";
		if (hours > 0)
			return "約" + hours + "時間前";
		if (minutes > 0)
			return "約" + minutes + "分前";

		return "たった今";
	}
}