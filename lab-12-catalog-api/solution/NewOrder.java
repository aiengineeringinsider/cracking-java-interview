package lab12;

import jakarta.validation.constraints.*;

public record NewOrder(@NotBlank String isbn, @Min(1) @Max(20) int quantity) {}
