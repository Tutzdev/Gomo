import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { renderToStaticMarkup } from "react-dom/server";
import type { ReactNode } from "react";
import { describe, expect, it } from "vitest";
import { CityDeliveryNotes, StoreDeliveryNote } from "@/features/catalog/store-delivery-note";
import { ALL_STORES_QUERY_KEY, CITIES_QUERY_KEY } from "@/lib/public-query-keys";

const DAYS = "De segunda a sábado; em Bulhões e Parque Mariana, de terça a sexta";

function render(content: ReactNode) {
  const client = new QueryClient();

  client.setQueryData(CITIES_QUERY_KEY, {
    content: [{ id: "quatis", name: "Quatis" }, { id: "porto-real", name: "Porto Real" }],
  });
  client.setQueryData(ALL_STORES_QUERY_KEY, {
    content: [{
      id: "estrela",
      name: "Estrela Supermercados Centro",
      cityId: "quatis",
      priceStatus: "CURRENT",
      deliveries: [{ cityId: "porto-real", deliveryDays: DAYS }],
    }],
  });

  return renderToStaticMarkup(<QueryClientProvider client={client}>{content}</QueryClientProvider>)
    .replace(/<[^>]+>/g, " ")
    .replace(/\s+/g, " ")
    .trim();
}

describe("aviso de entrega ao lado do mercado", () => {
  it("fica curto nos cartões de oferta", () => {
    expect(render(<StoreDeliveryNote storeId="estrela" cityId="porto-real" />))
      .toBe("Fica em Quatis, entrega em Porto Real.");
  });

  it("manda conferir taxa e mínimo, que a loja não publica", () => {
    expect(render(<StoreDeliveryNote storeId="estrela" cityId="porto-real" detail="fee" />))
      .toBe("Fica em Quatis, entrega em Porto Real. Confira a taxa e o pedido mínimo da entrega no site da loja.");
  });

  it("na página do mercado mostra os dias, com os bairros à parte", () => {
    expect(render(<StoreDeliveryNote storeId="estrela" cityId="porto-real" detail="days" />)).toContain(`${DAYS}.`);
  });

  it("não aparece na cidade da loja", () => {
    expect(render(<StoreDeliveryNote storeId="estrela" cityId="quatis" detail="days" />)).toBe("");
    expect(render(<CityDeliveryNotes cityId="quatis" />)).toBe("");
  });

  it("na busca, avisa uma vez por mercado que entrega na cidade", () => {
    expect(render(<CityDeliveryNotes cityId="porto-real" />))
      .toBe("Estrela Supermercados Centro Fica em Quatis, entrega em Porto Real. Confira a taxa e o pedido mínimo da entrega no site da loja.");
  });
});
