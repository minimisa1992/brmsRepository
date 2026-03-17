package com.example.demo.repository;

import java.util.List;

import com.example.demo.dto.SearchConditionDto;
import com.example.demo.entity.Book;

/**
 * BookRepository のカスタム検索インターフェース。
 *
 * SearchConditionDto に含まれる以下の条件を使って
 * 動的検索を行うためのメソッドを定義する。
 *
 * ・keyword（タイトル・著者・概要の部分一致）
 * ・ratings（複数選択）
 * ・publishYear（単年一致）
 * ・sortBy（rating / publishYear の降順）
 */
public interface BookRepositoryCustom {

	/**
	 * 検索条件 DTO を使った動的検索メソッド。
	 * 条件が null の場合は「条件なし」として扱う。
	 */
	List<Book> searchByDynamicCondition(SearchConditionDto conditionDto);

}
