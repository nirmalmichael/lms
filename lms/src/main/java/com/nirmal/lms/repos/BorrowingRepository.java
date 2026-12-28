package com.nirmal.lms.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nirmal.lms.model.Borrowing;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

	List<Borrowing> findByBookIdAndReturnDateIsNull(Long bookId);
	List<Borrowing> findByReturnDateIsNull();
}
