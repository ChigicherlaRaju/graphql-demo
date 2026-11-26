package com.graphql.demo.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.graphql.demo.model.Author;
import com.graphql.demo.model.Book;
import com.graphql.demo.repository.AuthorRepository;
import com.graphql.demo.repository.BookRepository;

// @formatter:off

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthorController {

  private final AuthorRepository authorRepository;
  private final BookRepository bookRepository;

  @QueryMapping
  public List<Author> allAuthors() {
    return authorRepository.findAll();
  }

  @BatchMapping(typeName = "Author", field = "books")
  public Map<Author, List<Book>> books(List<Author> authors) {
    log.info("Batch fetching books for {} authors in a single query", authors.size());

    // 1 single SQL query for all authors
    var booksByAuthor = bookRepository.findByAuthorIn(authors)
        .stream()
        .collect(Collectors.groupingBy(Book::getAuthor));

    // Ensure every requested Author key is present in the returned map (even if empty)
    return authors.stream()
        .collect(Collectors.toMap(
            author -> author,
            author -> booksByAuthor.getOrDefault(author, Collections.emptyList()))
        );
  }

}

//@formatter:on
