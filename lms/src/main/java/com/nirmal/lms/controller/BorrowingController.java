package com.nirmal.lms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.nirmal.lms.repos.BookRepository;
import com.nirmal.lms.repos.BorrowingRepository;
import com.nirmal.lms.repos.MemberRepository;
import com.nirmal.lms.services.BorrowingService;

@Controller
public class BorrowingController {

	@Autowired
	BookRepository bookRepository;

	@Autowired
	MemberRepository memberRepository;

	@Autowired
	BorrowingRepository borrowingRepository;

	@Autowired
	BorrowingService borrowingService;

	@GetMapping("/borrow")
	public String showBorrowForm(Model model) {
		model.addAttribute("books", bookRepository.findAll());
		model.addAttribute("members", memberRepository.findAll());
		return "borrow_book";
	}

	@PostMapping("/borrow")
	public String borrowBook(@RequestParam Long memberId, @RequestParam Long bookId, Model model) {
		try {
			borrowingService.borrowBook(bookId, memberId);
			model.addAttribute("message", "Book borrowed successfully!");
			return "borrow_success";
		} catch (IllegalArgumentException | IllegalStateException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("books", bookRepository.findAll());
			model.addAttribute("members", memberRepository.findAll());
			return "borrow_book";
		}
	}

	@GetMapping("/return")
	public String showReturnForm(Model model) {
		model.addAttribute("borrowers", borrowingRepository.findByReturnDateIsNull());
		return "return_book";
	}

	@PostMapping("/return")
	public String returnBook(@RequestParam(required = false) Long borrowingId, Model model) {
		if (borrowingId == null) {
			model.addAttribute("message", "No books");
			model.addAttribute("borrowers", borrowingRepository.findByReturnDateIsNull());
			return "return_book";
		}

		try {
			borrowingService.returnBook(borrowingId);
			model.addAttribute("message", "Book returned");
			return "return_success";
		} catch (IllegalArgumentException e) {
			model.addAttribute("message", e.getMessage());
			model.addAttribute("borrowers", borrowingRepository.findByReturnDateIsNull());
			return "return_book";
		}
	}

	@GetMapping("/borrowings")
	public String listBorrowings(Model model) {
		model.addAttribute("borrowings", borrowingRepository.findAll());
		return "borrowings";
	}
}