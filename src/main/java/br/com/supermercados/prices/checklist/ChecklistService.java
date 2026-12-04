package br.com.supermercados.prices.checklist;

import br.com.supermercados.prices.common.ApiException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ChecklistService {

    static final int MAX_CHECKLISTS = 50;
    static final int MAX_ITEMS = 200;

    private final ChecklistRepository checklists;
    private final ChecklistItemRepository items;
    private final Clock clock;

    public ChecklistService(ChecklistRepository checklists, ChecklistItemRepository items, Clock clock) {
        this.checklists = checklists;
        this.items = items;
        this.clock = clock;
    }

    public List<ChecklistSummary> findChecklists(UUID userId) {
        return checklists.findSummaries(userId);
    }

    public ChecklistResponse getChecklist(UUID userId, UUID checklistId) {
        Checklist checklist = checklists.findByIdAndUserId(checklistId, userId).orElseThrow(this::notFound);

        return response(checklist);
    }

    @Transactional
    public ChecklistResponse create(UUID userId, ChecklistRequest request) {
        if (checklists.countByUserId(userId) >= MAX_CHECKLISTS) {
            throw new ApiException(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Você pode ter até 50 compras. Apague uma que não usa mais.");
        }

        Checklist checklist = checklists.save(new Checklist(userId, request.name(), clock.instant()));

        return response(checklist);
    }

    @Transactional
    public ChecklistResponse rename(UUID userId, UUID checklistId, ChecklistRequest request) {
        Checklist checklist = lockOwned(userId, checklistId);

        checklist.rename(request.name(), clock.instant());

        return response(checklist);
    }

    @Transactional
    public void delete(UUID userId, UUID checklistId) {
        checklists.delete(lockOwned(userId, checklistId));
    }

    @Transactional
    public ChecklistItemResponse addItem(UUID userId, UUID checklistId, ChecklistItemRequest request) {
        Checklist checklist = lockOwned(userId, checklistId);
        String name = request.name().strip();

        if (items.existsByChecklistIdAndNameIgnoreCase(checklistId, name)) {
            throw new ApiException(HttpStatus.CONFLICT, "Esse item já está na compra; altere a quantidade.");
        }

        if (items.countByChecklistId(checklistId) >= MAX_ITEMS) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "Uma compra pode ter até 200 itens.");
        }

        Instant now = clock.instant();
        ChecklistItem item = items.save(new ChecklistItem(checklistId, name, request.quantity(), now));

        checklist.touch(now);

        return ChecklistItemResponse.from(item);
    }

    @Transactional
    public ChecklistItemResponse changeQuantity(
        UUID userId,
        UUID checklistId,
        UUID itemId,
        ChecklistQuantityRequest request) {

        Checklist checklist = lockOwned(userId, checklistId);
        ChecklistItem item = requireItem(checklistId, itemId);

        item.changeQuantity(request.quantity());
        checklist.touch(clock.instant());

        return ChecklistItemResponse.from(item);
    }

    @Transactional
    public void removeItem(UUID userId, UUID checklistId, UUID itemId) {
        Checklist checklist = lockOwned(userId, checklistId);

        items.delete(requireItem(checklistId, itemId));
        checklist.touch(clock.instant());
    }

    @Transactional
    public ChecklistItemResponse checkItem(
        UUID userId,
        UUID checklistId,
        UUID itemId,
        boolean checked) {

        Checklist checklist = lockOwned(userId, checklistId);
        ChecklistItem item = requireItem(checklistId, itemId);
        Instant now = clock.instant();

        if (checked) {
            item.check(now);
        } else {
            item.uncheck();
        }

        checklist.touch(now);

        return ChecklistItemResponse.from(item);
    }

    @Transactional
    public ChecklistResponse uncheckAll(UUID userId, UUID checklistId) {
        Checklist checklist = lockOwned(userId, checklistId);

        checklist.touch(clock.instant());
        items.uncheckAll(checklistId);

        return response(checklist);
    }

    private Checklist lockOwned(UUID userId, UUID checklistId) {
        return checklists.lockOwned(checklistId, userId).orElseThrow(this::notFound);
    }

    private ChecklistItem requireItem(UUID checklistId, UUID itemId) {
        return items.findByIdAndChecklistId(itemId, checklistId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Item não encontrado."));
    }

    private ChecklistResponse response(Checklist checklist) {
        return ChecklistResponse.from(checklist, items.findByChecklistIdOrderByCreatedAtAscIdAsc(checklist.getId()));
    }

    private ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "Compra não encontrada.");
    }
}
