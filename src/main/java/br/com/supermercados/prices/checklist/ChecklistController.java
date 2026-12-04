package br.com.supermercados.prices.checklist;

import br.com.supermercados.prices.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/checklists")
public class ChecklistController {

    private final ChecklistService service;

    public ChecklistController(ChecklistService service) {
        this.service = service;
    }

    @GetMapping
    public List<ChecklistSummary> findChecklists(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.findChecklists(user.id());
    }

    @GetMapping("/{id}")
    public ChecklistResponse getChecklist(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        return service.getChecklist(user.id(), id);
    }

    @PostMapping
    public ResponseEntity<ChecklistResponse> create(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody ChecklistRequest request) {

        var checklist = service.create(user.id(), request);

        return ResponseEntity.created(URI.create("/api/v1/checklists/" + checklist.id())).body(checklist);
    }

    @PutMapping("/{id}")
    public ChecklistResponse rename(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID id,
        @Valid @RequestBody ChecklistRequest request) {

        return service.rename(user.id(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        service.delete(user.id(), id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ChecklistItemResponse> addItem(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID id,
        @Valid @RequestBody ChecklistItemRequest request) {

        var item = service.addItem(user.id(), id, request);

        return ResponseEntity.created(URI.create("/api/v1/checklists/" + id + "/items/" + item.id())).body(item);
    }

    @PutMapping("/{id}/items/{itemId}")
    public ChecklistItemResponse changeQuantity(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID id,
        @PathVariable UUID itemId,
        @Valid @RequestBody ChecklistQuantityRequest request) {

        return service.changeQuantity(user.id(), id, itemId, request);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> removeItem(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID id,
        @PathVariable UUID itemId) {

        service.removeItem(user.id(), id, itemId);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/items/{itemId}/check")
    public ChecklistItemResponse check(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID id,
        @PathVariable UUID itemId) {

        return service.checkItem(user.id(), id, itemId, true);
    }

    @DeleteMapping("/{id}/items/{itemId}/check")
    public ChecklistItemResponse uncheck(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID id,
        @PathVariable UUID itemId) {

        return service.checkItem(user.id(), id, itemId, false);
    }

    @DeleteMapping("/{id}/checks")
    public ChecklistResponse uncheckAll(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        return service.uncheckAll(user.id(), id);
    }
}
