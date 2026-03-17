package com.example.demo.dto;

import java.util.List;

import lombok.Data;

/**
 * 書籍検索条件をまとめた DTO。
 * keyword, ratings, publishYearMin, publishYearMax, sortBy の5つの条件を受け取る。
 * null の場合は「条件なし」として扱う。
 */
@Data
public class SearchConditionDto {

	/** キーワード（タイトル・著者・概要に対して部分一致） */
	private String keyword;

	/** 評価（複数選択・Double型） */
	private List<Double> ratings;

	/** 出版年（範囲：最小） */
	private Integer publishYearMin;

	/** 出版年（範囲：最大） */
	private Integer publishYearMax;

	/** ソートキー（rating / publishYear） */
	private String sortBy;
}