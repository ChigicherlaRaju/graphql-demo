package com.graphql.demo.controller;

import java.util.List;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.stereotype.Controller;

import com.graphql.demo.dto.BookInput;
import com.graphql.demo.exception.ResourceNotFoundException;
import com.graphql.demo.model.Author;
import com.graphql.demo.model.Book;
import com.graphql.demo.model.Rating;
import com.graphql.demo.repository.AuthorRepository;
import com.graphql.demo.repository.BookRepository;
import com.graphql.demo.service.BookEventPublisher;

import reactor.core.publisher.Flux;

// @formatter:off

@Controller
@RequiredArgsConstructor
public class BookController {

  private final BookRepository bookRepository;
  private final AuthorRepository authorRepository;
  private final BookEventPublisher bookEventPublisher;

  @QueryMapping
  public List<Book> allBooks() {
    return bookRepository.findAll();
  }

  @QueryMapping
  public Window<Book> books(ScrollSubrange subrange) {
    ScrollPosition position = subrange.position().orElse(ScrollPosition.offset());
    Limit limit = Limit.of(subrange.count().orElse(2));
    Sort sort = Sort.by(Book::getId).ascending();

    return bookRepository.findBy(position, limit, sort);
  }

  @QueryMapping
  public Book findOne(@Argument("id") Integer id) {
    return bookRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
  }

  @MutationMapping
  public Book createBook(@Argument("input") @Valid BookInput input) {
    Author author = authorRepository.findById(input.authorId())
        .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + input.authorId()));

    Book savedBook = bookRepository.save(
        new Book(input.title(), input.pages(), input.rating(), author)
    );

    bookEventPublisher.publish(savedBook);

    return savedBook;
  }

  @SubscriptionMapping
  public Flux<Book> bookCreated() {
    return bookEventPublisher.getBookCreatedStream();
  }

  @MutationMapping
  public Book updateBook(
      @Argument("id") Integer id,
      @Argument("title") String title,
      @Argument("pages") Integer pages,
      @Argument("rating") Rating rating) {
    Book book = findOne(id);
    if (title != null) {
      book.setTitle(title);
    }
    if (pages != null) {
      book.setPages(pages);
    }
    if (rating != null) {
      book.setRating(rating);
    }
    return bookRepository.save(book);
  }

  @MutationMapping
  public Boolean deleteBook(@Argument("id") Integer id) {
    Book book = findOne(id);
    bookRepository.delete(book);
    return true;
  }

  @SchemaMapping(typeName = "Rating", field = "rating")
  public String ratingName(Rating rating) {
    return rating.name();
  }

  @SchemaMapping(typeName = "Rating", field = "star")
  public String ratingStar(Rating rating) {
    return rating.getStar();
  }

}

//@formatter:on
