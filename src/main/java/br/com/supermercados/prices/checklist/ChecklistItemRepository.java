package br.com.supermercados.prices.checklist;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, UUID> {

    List<ChecklistItem> findByChecklistIdOrderByCreatedAtAscIdAsc(UUID checklistId);

    Optional<ChecklistItem> findByIdAndChecklistId(UUID id, UUID checklistId);

    long countByChecklistId(UUID checklistId);

    boolean existsByChecklistIdAndNameIgnoreCase(UUID checklistId, String name);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ChecklistItem item set item.checkedAt = null where item.checklistId = :checklistId")
    int uncheckAll(UUID checklistId);
}
