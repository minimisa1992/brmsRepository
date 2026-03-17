package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Book;
import com.example.demo.entity.Review;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.ReviewRepository;

@Service
@Transactional(readOnly = true)
public class AdminDashboardService {

	private final BookRepository bookRepository;
	private final ReviewRepository reviewRepository;

	public AdminDashboardService(BookRepository bookRepository,
			ReviewRepository reviewRepository) {
		this.bookRepository = bookRepository;
		this.reviewRepository = reviewRepository;
	}

	/** ① 総書籍数 */
	public long getTotalBooks() {
		return bookRepository.count();
	}

	/** ② 総レビュー数 */
	public long getTotalReviews() {
		return reviewRepository.count();
	}

	/** ③ 平均評価 */
	public double getAverageRating() {
		long totalReviews = getTotalReviews();
		if (totalReviews == 0)
			return 0.0;

		Integer sumRatings = reviewRepository.sumRatings();
		if (sumRatings == null || sumRatings == 0)
			return 0.0;

		return (double) sumRatings / totalReviews;
	}

	/** ④ アクティビティ */
	public double getActivity() {
		long totalBooks = getTotalBooks();
		if (totalBooks == 0)
			return 0.0;

		long totalReviews = getTotalReviews();
		return (double) totalReviews / totalBooks;
	}

	/** ⑤ 最近のレビュー（5件） */
	public List<Review> getRecentReviews() {
		return reviewRepository.findTop5ByOrderByCreatedAtDesc();
	}

	/** ⑥ 最近追加された書籍（5件） */
	public List<Book> getRecentBooks() {
		return bookRepository.findTop5ByOrderByCreatedAtDesc();
	}

	/** ⑦ 高評価の書籍（rating 4.0以上をすべて） */
	public List<Book> getTopRatedBooks() {
		return bookRepository.findByRatingGreaterThanEqualOrderByRatingDesc(4.0);
	}
}
