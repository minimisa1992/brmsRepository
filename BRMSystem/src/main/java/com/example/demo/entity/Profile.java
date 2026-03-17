package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

import lombok.Data;

@Entity
@Data
public class Profile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ▼ プロフィール情報
	private String profileImage; // プロフィール画像のパス
	private String gender; // 性別
	private String favoriteBook; // 好きな本
	private String introduction; // 自己紹介文

	// ▼ UserInfo と 1:1 で紐づける
	@OneToOne
	@JoinColumn(name = "user_id") // 外部キー
	private UserInfo user;
}