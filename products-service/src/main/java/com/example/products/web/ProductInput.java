package com.example.products.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ProductInput(
        @NotBlank String nombre,
        @NotNull @Min(0) BigDecimal precio
) {}
