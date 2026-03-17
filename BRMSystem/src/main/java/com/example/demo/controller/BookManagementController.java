package com.example.demo.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.dto.SearchConditionDto;
import com.example.demo.entity.Book;
import com.example.demo.entity.Favorite;
import com.example.demo.entity.UserInfo;
import com.example.demo.service.BookService;
import com.example.demo.service.FavoriteService;

@Controller
@RequestMapping("/booklist")
public class BookManagementController {

	private final BookService service;
	private final FavoriteService favoriteService;

	public BookManagementController(BookService service,
			FavoriteService favoriteService) {
		this.service = service;
		this.favoriteService = favoriteService;
	}

	/** 書籍一覧（誰でも閲覧可） */
	@GetMapping
	public String list(Model model, @AuthenticationPrincipal UserInfo user) {

		List<Book> books = service.findAll();
		model.addAttribute("books", books);

		// ログインしている場合、お気に入り済みの bookId をセット
		if (user != null) {
			List<Favorite> favorites = favoriteService.getFavorites(user);
			Set<Long> favoriteBookIds = favorites.stream()
					.map(f -> f.getBook().getId())
					.collect(Collectors.toSet());

			model.addAttribute("favoriteBookIds", favoriteBookIds);
		}

		return "booklist";
	}

	/** 書籍登録フォーム（ログイン必須） */
	@GetMapping("/add")
	public String addForm(@AuthenticationPrincipal UserInfo user, Model model) {

		if (user == null) {
			throw new AccessDeniedException("ログインが必要です");
		}

		model.addAttribute("book", new Book());
		model.addAttribute("isEdit", false);

		return "bookform";
	}

	/** 書籍登録処理（ログイン必須） */
	@PostMapping("/add")
	public String add(@AuthenticationPrincipal UserInfo user,
			@Valid @ModelAttribute Book formBook,
			BindingResult result) {

		if (user == null) {
			throw new AccessDeniedException("ログインが必要です");
		}

		if (result.hasErrors()) {
			return "bookform";
		}

		Book book = new Book();
		book.setTitle(formBook.getTitle());
		book.setAuthor(formBook.getAuthor());
		book.setPublishYear(formBook.getPublishYear());
		book.setIsbn(formBook.getIsbn());
		book.setSummary(formBook.getSummary());
		book.setRating(formBook.getRating() != null ? formBook.getRating() : 0.0);

		book.setUser(user);

		service.save(book);

		return "redirect:/booklist";
	}

	/** 書籍編集フォーム（本人 or 管理者） */
	@GetMapping("/edit/{id}")
	public String editForm(@AuthenticationPrincipal UserInfo user,
			@PathVariable Long id,
			Model model) {

		Book book = service.findById(id);
		if (book == null) {
			model.addAttribute("errorMessage", "指定された書籍が存在しません");
			return "booklist";
		}

		if (!isOwnerOrAdmin(user, book)) {
			throw new AccessDeniedException("編集権限がありません");
		}

		model.addAttribute("book", book);
		model.addAttribute("isEdit", true);

		return "bookform";
	}

	/** 書籍編集処理（本人 or 管理者） */
	@PostMapping("/edit/{id}")
	public String edit(@AuthenticationPrincipal UserInfo user,
			@PathVariable Long id,
			@Valid @ModelAttribute Book updatedBook,
			BindingResult result,
			Model model) {

		Book book = service.findById(id);
		if (book == null) {
			model.addAttribute("errorMessage", "指定された書籍が存在しません");
			return "booklist";
		}

		if (!isOwnerOrAdmin(user, book)) {
			throw new AccessDeniedException("編集権限がありません");
		}

		if (updatedBook.getRating() == null) {
			updatedBook.setRating(0.0);
		}

		if (result.hasErrors()) {
			model.addAttribute("book", updatedBook);
			model.addAttribute("isEdit", true);
			return "bookform";
		}

		book.setTitle(updatedBook.getTitle());
		book.setAuthor(updatedBook.getAuthor());
		book.setPublishYear(updatedBook.getPublishYear());
		book.setIsbn(updatedBook.getIsbn());
		book.setSummary(updatedBook.getSummary());
		book.setRating(updatedBook.getRating());

		service.save(book);

		return "redirect:/booklist";
	}

	/** 非同期検索API（誰でも利用可） */
	@PostMapping("/search/api")
	@ResponseBody
	public List<Book> searchApi(@RequestBody SearchConditionDto conditionDto) {
		return service.searchBooks(conditionDto);
	}

	/** 本人 or 管理者 判定 */
	private boolean isOwnerOrAdmin(UserInfo user, Book book) {
		if (user == null)
			return false;

		boolean isOwner = book.getUser() != null &&
				book.getUser().getId().equals(user.getId());

		boolean isAdmin = "ROLE_ADMIN".equals(user.getRole());

		return isOwner || isAdmin;
	}
}
