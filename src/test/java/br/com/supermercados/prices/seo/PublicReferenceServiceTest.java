package br.com.supermercados.prices.seo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.store.StorePriceStatus;
import br.com.supermercados.prices.store.StoreResponse;

class PublicReferenceServiceTest {

    private static final UUID BARRA_MANSA = UUID.fromString("00000000-0000-0000-0000-00000000b001");
    private static final UUID VOLTA_REDONDA = UUID.fromString("00000000-0000-0000-0000-00000000b002");
    private static final UUID RESENDE = UUID.fromString("00000000-0000-0000-0000-00000000b003");

    @Test
    void picksTheCityWithTheMostMarketsWithCurrentPricesLikeTheSiteDoes() {
        List<StoreResponse> stores = List.of(
            store(BARRA_MANSA, StorePriceStatus.CURRENT),
            store(VOLTA_REDONDA, StorePriceStatus.CURRENT),
            store(BARRA_MANSA, StorePriceStatus.OUTDATED),
            store(VOLTA_REDONDA, StorePriceStatus.CURRENT));

        assertThat(PublicReferenceService.busiestCityId(stores)).isEqualTo(VOLTA_REDONDA);
    }

    @Test
    void aTieGoesToTheCityThatAppearsFirst() {
        List<StoreResponse> stores = List.of(
            store(BARRA_MANSA, StorePriceStatus.CURRENT),
            store(VOLTA_REDONDA, StorePriceStatus.CURRENT));

        assertThat(PublicReferenceService.busiestCityId(stores)).isEqualTo(BARRA_MANSA);
    }

    @Test
    void withoutCurrentPricesTheFirstStoreDecidesAndWithoutStoresThereIsNoCity() {
        assertThat(PublicReferenceService.busiestCityId(List.of(store(RESENDE, StorePriceStatus.OUTDATED))))
                .isEqualTo(RESENDE);
        assertThat(PublicReferenceService.busiestCityId(List.of())).isNull();
    }

    @Test
    void usesTheArticleOnlyInTheCityThatNeedsIt() {
        assertThat(references("Rio de Janeiro").inCity()).isEqualTo(" no Rio de Janeiro");
        assertThat(references("Volta Redonda").inCity()).isEqualTo(" em Volta Redonda");
        assertThat(references(null).inCity()).isEmpty();
    }

    private static PublicReferences references(String cityName) {
        return new PublicReferences(
            null,
            null,
            VOLTA_REDONDA,
            cityName);
    }

    private static StoreResponse store(UUID cityId, StorePriceStatus status) {
        return new StoreResponse(
            UUID.randomUUID(),
            null,
            cityId,
            "Mercado fictício",
            null,
            null,
            null,
            true,
            null,
            null,
            null,
            null,
            null,
            null,
            status,
            List.of());
    }
}
