package br.com.supermercados.prices.checklist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChecklistRequest(@NotBlank @Size(max = 120) String name) {}
