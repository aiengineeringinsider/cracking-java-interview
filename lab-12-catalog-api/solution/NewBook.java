package lab12;

import jakarta.validation.constraints.*;

/** What a client sends, with the rules for each field. @Valid in the controller checks them. */
public record NewBook(
    @NotNull @Pattern(regexp = "97[89]\\d{10}", message = "must have 13 digits") String isbn,
    @NotBlank @Size(max = 200) String title,
    @Positive long cents,
    @PositiveOrZero int stock) {}
