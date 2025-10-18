package com.example.cryptotracker.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record PriceAlertRequest(
@NotBlank(message = "symbol is required") String symbol,
@NotBlank(message = "vsCurrency is required") String vsCurrency,
@NotNull(message = "targetPrice is required")
@DecimalMin(value = "0.0", inclusive = false, message = "targetPrice must be > 0")
Double targetPrice,
@NotBlank(message = "direction is required") String direction
) {}