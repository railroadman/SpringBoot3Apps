package demo.bookstore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequest(
        @NotBlank String customer,
        @NotEmpty List<@Valid Line> items) {

    public record Line(@NotBlank String bookId, @Min(1) int qty) {
    }
}
