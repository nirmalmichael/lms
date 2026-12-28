package com.nirmal.lms.services;

import com.nirmal.lms.model.Borrowing;

public interface BorrowingService {

	Borrowing borrowBook(Long bookId,Long memberId);

	Borrowing returnBook(Long borrowingId);

}
