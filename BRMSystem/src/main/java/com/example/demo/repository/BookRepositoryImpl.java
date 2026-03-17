package com.example.demo.repository;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.stereotype.Repository;

import com.example.demo.dto.SearchConditionDto;
import com.example.demo.entity.Book;

@Repository
public class BookRepositoryImpl implements BookRepositoryCustom {

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<Book> searchByDynamicCondition(SearchConditionDto conditionDto) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Book> query = cb.createQuery(Book.class);
		Root<Book> root = query.from(Book.class);

		List<Predicate> predicates = new ArrayList<>();

		/* ============================
		   ▼ キーワード（部分一致）
		============================= */
		if (conditionDto.getKeyword() != null && !conditionDto.getKeyword().isBlank()) {
			String like = "%" + conditionDto.getKeyword() + "%";
			predicates.add(
					cb.or(
							cb.like(root.get("title"), like),
							cb.like(root.get("author"), like),
							cb.like(root.get("summary"), like)));
		}

		/* ============================
		   ▼ 評価（複数選択：IN）
		   ★ 空リストは条件に含めない
		============================= */
		List<Double> ratings = conditionDto.getRatings();
		if (ratings != null && !ratings.isEmpty()) {
			predicates.add(root.get("rating").in(ratings));
		}

		/* ============================
		   ▼ 出版年（範囲：Min〜Max）
		============================= */
		if (conditionDto.getPublishYearMin() != null) {
			predicates.add(
					cb.greaterThanOrEqualTo(
							root.get("publishYear"),
							conditionDto.getPublishYearMin()));
		}

		if (conditionDto.getPublishYearMax() != null) {
			predicates.add(
					cb.lessThanOrEqualTo(
							root.get("publishYear"),
							conditionDto.getPublishYearMax()));
		}

		/* ============================
		   ▼ WHERE 条件まとめ
		============================= */
		if (!predicates.isEmpty()) {
			query.where(predicates.toArray(new Predicate[0]));
		}

		/* ============================
		   ▼ ソート（降順）
		============================= */
		String sortBy = conditionDto.getSortBy();
		if (sortBy != null && !sortBy.isBlank()) {

			switch (sortBy) {
			case "rating":
				query.orderBy(cb.desc(root.get("rating")));
				break;

			case "publishYear":
				query.orderBy(cb.desc(root.get("publishYear")));
				break;

			default:
				// ソートなし
				break;
			}
		}

		return em.createQuery(query).getResultList();
	}
}