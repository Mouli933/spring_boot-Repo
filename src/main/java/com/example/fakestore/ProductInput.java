package com.example.fakestore;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record ProductInput(
    @NotBlank @Size(max=200) String title,
    @NotNull @DecimalMin("0.01") @Digits(integer=10, fraction=2) BigDecimal price,
    @NotBlank @Size(max=4000) String description,
    @NotBlank @Size(max=100) String category,
    @NotBlank @Size(max=1000) String image,
    @NotNull @Valid RatingInput rating) {
    public record RatingInput(
        @NotNull @DecimalMin("0.0") @DecimalMax("5.0") @Digits(integer=1, fraction=2) BigDecimal rate,
        @NotNull @Min(0) Integer count) {}
}
