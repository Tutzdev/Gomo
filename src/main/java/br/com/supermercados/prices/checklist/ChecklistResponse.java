package br.com.supermercados.prices.checklist;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChecklistResponse(
        UUID id,
        String name,
        List<ChecklistItemResponse> items,
        Instant createdAt,
        Instant updatedAt) {

    static ChecklistResponse from(Checklist checklist, List<ChecklistItem> items) {
        return new ChecklistResponse(
            checklist.getId(),
            checklist.getName(),
            items.stream().map(ChecklistItemResponse::from).toList(),
            checklist.getCreatedAt(),
            checklist.getUpdatedAt());
    }
}
