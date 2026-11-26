package com.graphql.demo.service;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import com.graphql.demo.model.Book;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.util.concurrent.Queues;

// @formatter:off

@Component
@Slf4j
public class BookEventPublisher {

  private final Sinks.Many<Book> sink = Sinks.many().multicast().onBackpressureBuffer(Queues.SMALL_BUFFER_SIZE, false);

  public void publish(Book book) {
    Sinks.EmitResult result = sink.tryEmitNext(book);
    log.info("Published book '{}' -> EmitResult: {}, Current subscribers: {}", book.getTitle(), result, sink.currentSubscriberCount());
  }

  public Flux<Book> getBookCreatedStream() {
    return sink.asFlux()
        .doOnSubscribe(_ -> log.info("Client SUBSCRIBED to bookCreated"))
        .doOnCancel(() -> log.info("Client UNSUBSCRIBED from bookCreated"));
  }

}

//@formatter:on
