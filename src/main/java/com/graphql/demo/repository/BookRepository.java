package com.graphql.demo.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;

import com.graphql.demo.model.Author;
import com.graphql.demo.model.Book;

public interface BookRepository extends JpaRepository<Book, Integer> {

  List<Book> findByAuthorId(Integer authorId);

  // 1. Batch query for @BatchMapping (executes: WHERE author_id IN (?, ?, ?))
  List<Book> findByAuthorIn(Collection<Author> authors);

  // 2. Cursor pagination query for Spring Data Window<Book>
  Window<Book> findBy(ScrollPosition position, Limit limit, Sort sort);

}
