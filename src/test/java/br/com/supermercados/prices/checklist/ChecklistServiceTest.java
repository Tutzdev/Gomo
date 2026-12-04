package br.com.supermercados.prices.checklist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.supermercados.prices.common.ApiException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class ChecklistServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");

    @Mock ChecklistRepository checklists;
    @Mock ChecklistItemRepository items;

    ChecklistService service;
    final UUID userId = UUID.randomUUID();
    Checklist checklist;

    @BeforeEach
    void setUp() {
        service = new ChecklistService(checklists, items, Clock.fixed(NOW, ZoneOffset.UTC));
        checklist = new Checklist(userId, "Churrasco", NOW.minus(Duration.ofDays(1)));
    }

    @Test
    void fiftyFirstChecklistIsRefusedBeforeWriting() {
        when(checklists.countByUserId(userId)).thenReturn((long) ChecklistService.MAX_CHECKLISTS);

        assertThatThrownBy(() -> service.create(userId, new ChecklistRequest("Mais uma")))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT));
        verify(checklists, never()).save(any());
    }

    @Test
    void fullChecklistRefusesAnotherItemBeforeWriting() {
        when(checklists.lockOwned(checklist.getId(), userId)).thenReturn(Optional.of(checklist));
        when(items.countByChecklistId(checklist.getId())).thenReturn((long) ChecklistService.MAX_ITEMS);

        assertThatThrownBy(() -> service.addItem(userId, checklist.getId(), new ChecklistItemRequest("Carvão", 1)))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT));
        verify(items, never()).save(any());
    }

    @Test
    void sameItemNameIsRefusedWhateverTheCase() {
        when(checklists.lockOwned(checklist.getId(), userId)).thenReturn(Optional.of(checklist));
        when(items.existsByChecklistIdAndNameIgnoreCase(checklist.getId(), "leite")).thenReturn(true);

        assertThatThrownBy(() -> service.addItem(userId, checklist.getId(), new ChecklistItemRequest("  leite ", 2)))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(items, never()).save(any());
    }

    @Test
    void checkingAnItemMovesTheChecklistToTheTop() {
        ChecklistItem item = new ChecklistItem(checklist.getId(), "Carvão", 2, NOW.minus(Duration.ofHours(1)));
        when(checklists.lockOwned(checklist.getId(), userId)).thenReturn(Optional.of(checklist));
        when(items.findByIdAndChecklistId(item.getId(), checklist.getId())).thenReturn(Optional.of(item));

        var checked = service.checkItem(userId, checklist.getId(), item.getId(), true);

        assertThat(checked.checkedAt()).isEqualTo(NOW);
        assertThat(checklist.getUpdatedAt()).isEqualTo(NOW);
    }

    @Test
    void anotherAccountsChecklistIsNotFound() {
        UUID stranger = UUID.randomUUID();
        when(checklists.lockOwned(checklist.getId(), stranger)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.rename(stranger, checklist.getId(), new ChecklistRequest("Minha")))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}
