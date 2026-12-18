package demo.bookstore;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record BookRequest(
        @NotBlank String isbn,
        @NotBlank String title,
        @NotEmpty List<String> authors,
        List<String> genres,
        String publisher,
        @Min(1000) int year,
        @PositiveOrZero int pages,
        @PositiveOrZero double price,
        @PositiveOrZero int stock,
        @DecimalMin("0") @DecimalMax("5") double rating,
        String language,
        String description) {
}
