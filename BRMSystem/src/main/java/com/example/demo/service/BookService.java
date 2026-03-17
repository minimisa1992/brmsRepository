package com.example.demo.service;

import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.SearchConditionDto;
import com.example.demo.entity.Book;
import com.example.demo.entity.Review;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.ReviewRepository;

@Service
public class BookService {

	private final BookRepository repository;
	private final ReviewRepository reviewRepository;
	private final Random random = new Random();

	// ★ ランダム画像候補（定数化）
	private static final List<String> RANDOM_IMAGES = List.of(
			"/images/books/book11.jpg",
			"/images/books/book22.jpg",
			"/images/books/book33.jpg",
			"/images/books/book44.jpg",
			"/images/books/book55.jpg");

	public BookService(BookRepository repository, ReviewRepository reviewRepository) {
		this.repository = repository;
		this.reviewRepository = reviewRepository;
	}

	/** 全件取得 */
	public List<Book> findAll() {
		return repository.findAll();
	}

	/** 書籍保存（rating 初期値保証＋ランダム画像付与） */
	public Book save(Book book) {

		// ★ rating が null の場合は 0.0 をセット
		if (book.getRating() == null) {
			book.setRating(0.0);
		}

		// ★ imageUrl が空欄ならランダム画像を付与
		if (book.getImageUrl() == null || book.getImageUrl().isBlank()) {
			int index = random.nextInt(RANDOM_IMAGES.size());
			book.setImageUrl(RANDOM_IMAGES.get(index));
		}

		return repository.save(book);
	}

	/** 削除 */
	public void delete(Long id) {
		repository.deleteById(id);
	}

	/** ID で検索 */
	public Book findById(Long id) {
		return repository.findById(id).orElse(null);
	}

	// ============================================================
	// ★★★ ファセット検索（DB側で動的検索を実行）★★★
	// ============================================================
	public List<Book> searchBooks(SearchConditionDto condition) {
		return repository.searchByDynamicCondition(condition);
	}

	// ============================================================
	// ★★★ 書籍の評価を再計算するメソッド（小数点対応版）★★★
	// ============================================================
	@Transactional
	public void updateBookRating(Long bookId) {

		Book book = repository.findById(bookId).orElse(null);
		if (book == null)
			return;

		List<Review> reviews = reviewRepository.findByBook(book);

		if (reviews.isEmpty()) {
			book.setRating(0.0);
		} else {
			double avg = reviews.stream()
					.mapToInt(Review::getRating)
					.average()
					.orElse(0.0);

			book.setRating(avg);
		}

		repository.save(book);
	}

	// ============================================================
	// ★★★ 高評価の書籍（rating 4.0 以上をすべて返す）★★★
	// ============================================================
	public List<Book> getTopRatedBooks() {
		return repository.findByRatingGreaterThanEqualOrderByRatingDesc(4.0);
	}
}
