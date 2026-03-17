package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Book;

/**
 * 本(Book)の管理情報を持たせる DAO
 * - データベースへの直接アクセスを担当
 * - 基本的な CRUD（Create, Read, Update, Delete）を実行
 *
 * 動的な検索条件を使った検索処理は
 * BookRepositoryCustom（カスタムリポジトリ）側で実装する。
 *
 * 管理者ダッシュボード用の簡易取得メソッドもここで定義する。
 *
 * @author minim
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long>, BookRepositoryCustom {

	// ★ 最近追加された書籍（新しい順に5件）
	List<Book> findTop5ByOrderByCreatedAtDesc();

	// ★ 高評価の書籍（評価の高い順に5件）
	List<Book> findTop5ByOrderByRatingDesc();

	// ★ 高評価の書籍（rating 4.0以上をすべて）
	List<Book> findByRatingGreaterThanEqualOrderByRatingDesc(Double rating);

}
