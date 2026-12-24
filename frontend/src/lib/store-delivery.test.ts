import { describe, expect, it } from "vitest";
import { deliversFromAnotherCity, deliveryDays, deliveryNote, servedOnlyByDelivery, servesCity } from "@/lib/store-delivery";
import type { City, Store } from "@/types/api";

const QUATIS: City = { id: "quatis", stateId: "rj", name: "Quatis" };
const PORTO_REAL: City = { id: "porto-real", stateId: "rj", name: "Porto Real" };
const RIO: City = { id: "rio", stateId: "rj", name: "Rio de Janeiro" };
const CITIES = [QUATIS, PORTO_REAL, RIO];
const DAYS = "De segunda a sábado; em Bulhões e Parque Mariana, de terça a sexta";

const estrela = {
  cityId: QUATIS.id,
  deliveries: [{ cityId: PORTO_REAL.id, deliveryDays: DAYS }],
} as Store;

const local = { cityId: PORTO_REAL.id, deliveries: [] as Store["deliveries"] } as Store;

describe("loja que entrega em outra cidade", () => {
  it("diz onde fica e onde entrega, só na cidade da entrega", () => {
    expect(deliveryNote(estrela, PORTO_REAL.id, CITIES)).toBe("Fica em Quatis, entrega em Porto Real");
    expect(deliveryNote(estrela, QUATIS.id, CITIES)).toBeNull();
    expect(deliveryNote(estrela, RIO.id, CITIES)).toBeNull();
    expect(deliveryNote(estrela, "", CITIES)).toBeNull();
  });

  it("não inventa o aviso enquanto as cidades não carregam", () => {
    expect(deliveryNote(estrela, PORTO_REAL.id, [])).toBeNull();
  });

  it("separa os dias dos bairros que têm outro calendário", () => {
    expect(deliveryDays(estrela, PORTO_REAL.id)).toBe(DAYS);
    expect(deliveryDays(estrela, QUATIS.id)).toBeNull();
  });

  it("atende a própria cidade e a da entrega, e nenhuma outra", () => {
    expect(servesCity(estrela, QUATIS.id)).toBe(true);
    expect(servesCity(estrela, PORTO_REAL.id)).toBe(true);
    expect(servesCity(estrela, RIO.id)).toBe(false);
    expect(deliversFromAnotherCity(estrela, QUATIS.id)).toBe(false);
    expect(servesCity({ cityId: QUATIS.id }, PORTO_REAL.id)).toBe(false);
  });

  it("reconhece a cidade sem mercado próprio", () => {
    expect(servedOnlyByDelivery([estrela], PORTO_REAL.id)).toBe(true);
    expect(servedOnlyByDelivery([estrela, local], PORTO_REAL.id)).toBe(false);
    expect(servedOnlyByDelivery([estrela], QUATIS.id)).toBe(false);
    expect(servedOnlyByDelivery([], PORTO_REAL.id)).toBe(false);
  });
});
