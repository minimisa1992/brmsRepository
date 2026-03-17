package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Entity
@Table(name = "book")
@Data
public class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "{book.title.required}")
	@Size(max = 50, message = "{book.title.max}")
	private String title; // タイトル

	private String author; // 著者

	@Column(name = "publish_year")
	private Integer publishYear; // 出版年

	private String isbn; // ISBN

	private String summary; // 概要

	// ★ 平均評価（小数点あり）
	@Column(name = "rating", nullable = false)
	private Double rating; // 平均評価（例：4.3 など）

	@ManyToOne
	@JoinColumn(name = "user_id")
	@JsonIgnore
	private UserInfo user;

	@OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Review> reviews;

	@Column(name = "image_url")
	private String imageUrl;

	// ★ 追加：登録日時（最近追加された書籍の取得に必要）
	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	// ★ 自動セット
	@PrePersist
	public void onCreate() {
		this.createdAt = LocalDateTime.now();
	}
}
