package com.graphql.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.graphql.demo.model.Rating;

// @formatter:off

public record BookInput(
    @NotBlank(message = "Title must not be blank")
    String title,

    @NotNull(message = "Pages is required")
    @Min(value = 1, message = "Pages must be at least 1")
    Integer pages,

    @NotNull(message = "Rating is required")
    Rating rating,

    @NotNull(message = "Author ID is required")
    Integer authorId

) { }

//@formatter:on
