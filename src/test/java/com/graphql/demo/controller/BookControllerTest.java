package com.graphql.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.graphql.demo.exception.GraphQlExceptionResolver;
import com.graphql.demo.model.Author;
import com.graphql.demo.model.Book;
import com.graphql.demo.model.Rating;
import com.graphql.demo.repository.AuthorRepository;
import com.graphql.demo.repository.BookRepository;

// @formatter:off

@GraphQlTest(BookController.class)
@Import(GraphQlExceptionResolver.class)
public class BookControllerTest {

  @Autowired
  private GraphQlTester graphQlTester;

  @MockitoBean
  private BookRepository bookRepository;

  @MockitoBean
  private AuthorRepository authorRepository;

  @Test
  void shouldReturnAllBooks() {
    Author josh = new Author(1, "Josh", "Long", List.of());
    Book book = new Book(1, "Reactive Spring", 484, Rating.FIVE_STARS, josh);
    when(bookRepository.findAll()).thenReturn(List.of(book));

    graphQlTester.document("""
        query {
          allBooks {
            id
            title
            rating {
              star
            }
          }
        }
        """).execute().path("allBooks[0].title").entity(String.class).isEqualTo("Reactive Spring");
  }

  @Test
  void shouldReturnNotFoundErrorWhenBookMissing() {
    when(bookRepository.findById(999)).thenReturn(Optional.empty());

    graphQlTester.document("""
        query {
          findOne(id: 999) {
            title
          }
        }
        """).execute().errors().expect(error -> "NOT_FOUND".equals(error.getExtensions().get("classification")));
  }

  @Test
  void shouldFailValidationWhenPagesIsNegative() {
    graphQlTester.document("""
        mutation {
          createBook(input: {
            title: ""
            pages: -5
            rating: FIVE_STARS
            authorId: 1
          }) {
            id
          }
        }
        """).execute().errors().expect(error -> "BAD_REQUEST".equals(error.getExtensions().get("classification")));
  }

  @Test
  void shouldCreateBookSuccessfully() {
    Author josh = new Author(1, "Josh", "Long", List.of());
    Book saved = new Book(4, "Cloud Native Java", 644, Rating.FIVE_STARS, josh);

    when(authorRepository.findById(1)).thenReturn(Optional.of(josh));
    when(bookRepository.save(any(Book.class))).thenReturn(saved);

    graphQlTester.document("""
        mutation {
          createBook(input: {
            title: "Cloud Native Java"
            pages: 644
            rating: FIVE_STARS
            authorId: 1
          }) {
            id
            title
          }
        }
        """).execute().path("createBook.title").entity(String.class).isEqualTo("Cloud Native Java");
  }

}

//@formatter:on
