package br.com.supermercados.prices.checklist;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ChecklistQuantityRequest(@NotNull @Min(1) @Max(999) Integer quantity) {}
