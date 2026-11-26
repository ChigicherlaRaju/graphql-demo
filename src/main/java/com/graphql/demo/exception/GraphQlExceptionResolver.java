package com.graphql.demo.exception;

import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolationException;

import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

// @formatter:off

@ControllerAdvice
public class GraphQlExceptionResolver {

  @GraphQlExceptionHandler
  public GraphQLError handleNotFound(ResourceNotFoundException ex, DataFetchingEnvironment env) {
    return GraphqlErrorBuilder.newError()
        .errorType(ErrorType.NOT_FOUND)
        .message(ex.getMessage())
        .path(env.getExecutionStepInfo().getPath())
        .location(env.getField().getSourceLocation())
        .build();
  }

  @GraphQlExceptionHandler
  public GraphQLError handleValidation(ConstraintViolationException ex, DataFetchingEnvironment env) {
    String message = ex.getConstraintViolations().stream()
        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
        .collect(Collectors.joining(", "));

    return GraphqlErrorBuilder.newError()
        .errorType(ErrorType.BAD_REQUEST)
        .message(message)
        .path(env.getExecutionStepInfo().getPath())
        .location(env.getField().getSourceLocation())
        .build();
  }

}

//@formatter:on
