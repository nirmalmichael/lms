package com.nirmal.lms.services;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nirmal.lms.model.Book;
import com.nirmal.lms.model.Borrowing;
import com.nirmal.lms.model.Member;
import com.nirmal.lms.repos.BookRepository;
import com.nirmal.lms.repos.BorrowingRepository;
import com.nirmal.lms.repos.MemberRepository;

@Service
public class BorrowingServiceImpl implements BorrowingService {

	@Autowired
	BookRepository bookRepository;

	@Autowired
	MemberRepository memberRepository;

	@Autowired
	BorrowingRepository borrowingRepository;

	@Override
	public Borrowing borrowBook(Long bookId, Long memberId) {
		Book book = bookRepository.findById(bookId).orElseThrow(() -> new IllegalArgumentException("Book not found"));

		Member member = memberRepository.findById(memberId)
				.orElseThrow(() -> new IllegalArgumentException("Member not found"));

		if (!borrowingRepository.findByBookIdAndReturnDateIsNull(bookId).isEmpty()) {
			throw new IllegalStateException("Book is already borrowed");
		}

		Borrowing borrowing = new Borrowing();
		borrowing.setBook(book);
		borrowing.setMember(member);
		borrowing.setBorrowDate(new Date());

		return borrowingRepository.save(borrowing);
	}

	@Override
	public Borrowing returnBook(Long borrowingId) {

		Borrowing borrowing = borrowingRepository.findById(borrowingId)
				.orElseThrow(() -> new IllegalArgumentException("Borrowing record not found"));
		borrowing.setReturnDate(new Date());
		return borrowingRepository.save(borrowing);
	}

}
