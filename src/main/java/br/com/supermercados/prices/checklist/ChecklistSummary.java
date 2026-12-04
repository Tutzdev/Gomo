package br.com.supermercados.prices.checklist;

import java.time.Instant;
import java.util.UUID;

public record ChecklistSummary(
        UUID id,
        String name,
        long itemCount,
        long checkedCount,
        Instant updatedAt) {}
