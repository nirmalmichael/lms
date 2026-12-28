package com.nirmal.lms.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nirmal.lms.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

}
