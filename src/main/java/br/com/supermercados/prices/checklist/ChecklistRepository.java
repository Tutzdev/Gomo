package br.com.supermercados.prices.checklist;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ChecklistRepository extends JpaRepository<Checklist, UUID> {

    @Query("""
            select new br.com.supermercados.prices.checklist.ChecklistSummary(
                checklist.id, checklist.name, count(item.id), count(item.checkedAt), checklist.updatedAt)
            from Checklist checklist left join ChecklistItem item on item.checklistId = checklist.id
            where checklist.userId = :userId
            group by checklist.id, checklist.name, checklist.updatedAt
            order by checklist.updatedAt desc, checklist.id
            """)
    List<ChecklistSummary> findSummaries(UUID userId);

    Optional<Checklist> findByIdAndUserId(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select checklist from Checklist checklist where checklist.id = :id and checklist.userId = :userId")
    Optional<Checklist> lockOwned(UUID id, UUID userId);

    long countByUserId(UUID userId);
}
