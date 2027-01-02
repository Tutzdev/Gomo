package br.com.supermercados.prices.collection;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CollectionRunRepository extends JpaRepository<CollectionRun, UUID> {

    @Query("""
            SELECT max(run.foundCount) FROM CollectionRun run
            WHERE run.collectorCode = :collectorCode
                AND run.startedAt >= :since
                AND run.status IN (CollectionStatus.SUCCESS, CollectionStatus.PARTIAL)
            """)
    Optional<Integer> findLargestFoundCount(String collectorCode, Instant since);
}
