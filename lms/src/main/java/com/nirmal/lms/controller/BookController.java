package com.nirmal.lms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nirmal.lms.model.Book;
import com.nirmal.lms.repos.BookRepository;

@Controller
public class BookController {

	@Autowired
	private BookRepository bookRepository;

	@GetMapping("/")
	public String listBooks(Model model) {
		model.addAttribute("books", bookRepository.findAll());
		return "books";
	}

	@GetMapping("/book/new")
	public String showCreateForm(Model model) {
		Book book = new Book();
		model.addAttribute("book", book);
		return "create_book";
	}

	@PostMapping("/books")
	public String saveBook(Book book) {
		bookRepository.save(book);
		return "redirect:/";
	}

	@GetMapping("/book/edit/{id}")
	public String showEditBookForm(@PathVariable Long id, Model model) {
		Book book = bookRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
		model.addAttribute("book", book);
		return "edit_book";
	}

	@PostMapping("/book/update")
	public String updateBook(@ModelAttribute("book") Book book) {
		bookRepository.save(book);
		return "redirect:/";
	}

	@GetMapping("/book/delete/{id}")
	public String deleteBook(@PathVariable Long id, RedirectAttributes ra) {
		try {
			bookRepository.deleteById(id);
			ra.addFlashAttribute("message", "Book deleted!");
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Cannot delete: Book is used in borrowing records");
		}
		return "redirect:/";
	}

	@PostMapping("/api/books")
	@ResponseBody
	public ResponseEntity<String> addBookApi(@RequestBody Book book) {
		try {
			bookRepository.save(book);
			return ResponseEntity.status(HttpStatus.CREATED).body("Book added successfully");
		} catch (DataIntegrityViolationException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body("ISBN already exists");
		}
	}
}
