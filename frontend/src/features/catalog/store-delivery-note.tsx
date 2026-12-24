import { useAllStores, useCities } from "@/lib/reference-data";
import { DELIVERY_FEE_NOTE, deliversFromAnotherCity, deliveryDays, deliveryNote } from "@/lib/store-delivery";

type Detail = "place" | "fee" | "days";

export function StoreDeliveryNote({
  storeId,
  cityId,
  detail = "place",
}: {
  storeId: string;
  cityId: string;
  detail?: Detail;
}) {
  const cities = useCities();
  const stores = useAllStores();
  const store = stores.data?.content.find((candidate) => candidate.id === storeId);
  const note = store ? deliveryNote(store, cityId, cities.data?.content ?? []) : null;

  if (!store || !note) {return null;}

  const sentences = [
    note,
    detail === "days" ? deliveryDays(store, cityId) : null,
  ].filter(Boolean).map((sentence) => `${sentence}.`);

  return (
    <span className="mt-0.5 block text-xs font-normal leading-5 text-muted">
      {[...sentences, ...(detail === "place" ? [] : [DELIVERY_FEE_NOTE])].join(" ")}
    </span>
  );
}

export function CityDeliveryNotes({ cityId }: { cityId: string }) {
  const stores = useAllStores();
  const delivering = (stores.data?.content ?? []).filter(
    (store) => store.priceStatus === "CURRENT" && deliversFromAnotherCity(store, cityId),
  );

  if (!delivering.length) {return null;}

  return (
    <ul className="mb-6 space-y-2 text-sm">
      {delivering.map((store) => (
        <li key={store.id}>
          <span className="font-semibold">{store.name}</span>
          <StoreDeliveryNote
            storeId={store.id}
            cityId={cityId}
            detail="fee"
          />
        </li>
      ))}
    </ul>
  );
}
