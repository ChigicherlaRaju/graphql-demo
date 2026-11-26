package com.graphql.demo;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.graphql.demo.model.Author;
import com.graphql.demo.model.Book;
import com.graphql.demo.model.Rating;
import com.graphql.demo.repository.AuthorRepository;
import com.graphql.demo.repository.BookRepository;

// @formatter:off

@SpringBootApplication
public class GraphqlDemoApplication {

  @SuppressWarnings("resource")
  static void main(String[] args) {
    SpringApplication.run(GraphqlDemoApplication.class, args);
  }

  @Bean
  CommandLineRunner initDB(AuthorRepository authorRepo, BookRepository bookRepo) {
    return _ -> {
      Author josh = authorRepo.save(new Author("Josh", "Long"));
      Author mark = authorRepo.save(new Author("Mark", "Heckler"));
      Author greg = authorRepo.save(new Author("Greg", "Turnquist"));

      bookRepo.saveAll(List.of(
          new Book("Reactive Spring", 484, Rating.FIVE_STARS, josh),
          new Book("Spring Boot Up & Running", 328, Rating.FIVE_STARS, mark),
          new Book("Hacking with Spring Boot 2.3", 392, Rating.FIVE_STARS, greg)
       ));
    };
  }

}

//@formatter:on
