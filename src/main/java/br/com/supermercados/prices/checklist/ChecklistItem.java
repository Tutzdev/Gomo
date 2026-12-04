package br.com.supermercados.prices.checklist;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "checklist_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChecklistItem {

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID checklistId;

    @Column(nullable = false, updatable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int quantity;

    private Instant checkedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    ChecklistItem(
        UUID checklistId,
        String name,
        int quantity,
        Instant now) {

        this.id = UUID.randomUUID();
        this.checklistId = checklistId;
        this.name = name.strip();
        this.quantity = quantity;
        this.createdAt = now.truncatedTo(ChronoUnit.MICROS);
    }

    void changeQuantity(int quantity) {
        this.quantity = quantity;
    }

    void check(Instant now) {
        if (checkedAt == null) {
            checkedAt = now.truncatedTo(ChronoUnit.MICROS);
        }
    }

    void uncheck() {
        checkedAt = null;
    }
}
