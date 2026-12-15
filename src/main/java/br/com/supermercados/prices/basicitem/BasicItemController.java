package br.com.supermercados.prices.basicitem;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.supermercados.prices.auth.AuthenticatedUser;
import br.com.supermercados.prices.subscription.ComparisonAccess;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class BasicItemController {

    private static final CacheControl SEARCH_CACHE = CacheControl.maxAge(Duration.ofMinutes(5)).cachePublic();

    private final BasicItemService basicItems;
    private final BasicItemLinker linker;

    @GetMapping("/api/v1/basic-items")
    public ResponseEntity<List<BasicItemResponse>> search(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) UUID cityId) {

        return ResponseEntity.ok().cacheControl(SEARCH_CACHE).body(basicItems.search(query, cityId));
    }

    @GetMapping("/api/v1/basic-items/{slug}")
    public BasicItemComparisonResponse compare(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable String slug,
        @RequestParam UUID cityId,
        @RequestParam(required = false) List<UUID> storeIds) {

        BasicItem item = BasicItemService.require(slug);

        return basicItems.compare(item.slug(), cityId, storeIds, ComparisonAccess.of(user));
    }

    @GetMapping("/api/v1/basic-items/of-catalog-item/{catalogItemId}")
    public ResponseEntity<BasicItemResponse> ofCatalogItem(
        @PathVariable UUID catalogItemId,
        @RequestParam(required = false) UUID cityId) {

        return basicItems.forCatalogItem(catalogItemId, cityId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/api/v1/admin/basic-items/coverage")
    public BasicItemCoverageResponse coverage(@RequestParam UUID cityId) {
        return basicItems.coverage(cityId);
    }

    @PostMapping("/api/v1/admin/basic-items/relink")
    public BasicItemLinker.Summary relink() {
        return linker.relink();
    }
}
