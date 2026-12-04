package br.com.supermercados.prices.checklist;

import java.time.Instant;
import java.util.UUID;

public record ChecklistItemResponse(UUID id, String name, int quantity, Instant checkedAt) {

    static ChecklistItemResponse from(ChecklistItem item) {
        return new ChecklistItemResponse(item.getId(), item.getName(), item.getQuantity(), item.getCheckedAt());
    }
}
