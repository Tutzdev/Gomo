import type { PriceRange } from "@/features/catalog/price-range";
import { apiRequest, queryString } from "@/lib/api";
import type {
  AccountDeletionConfirmation,
  GoogleSignInConfig,
  SupermarketChain,
  Checklist,
  ChecklistItem,
  ChecklistSummary,
  AdminAudit,
  AlertNotification,
  AuthResponse,
  BasicItem,
  BasicItemComparison,
  BasicItemCoverage,
  BillingCycle,
  CatalogItem,
  CatalogItemDetail,
  CatalogItemHistory,
  DealsPage,
  ListGoodPrices,
  ListSubstitutes,
  Purchase,
  RecurringList,
  SavingsReport,
  Trip,
  City,
  CollectionHealth,
  PageResponse,
  PixPayment,
  PixStatus,
  PremiumValue,
  PriceAlert,
  CreatePriceAlertInput,
  PriceRecord,
  Product,
  ProductSearchFacets,
  ProductComparison,
  ProductOffers,
  ProductDiscoveryResult,
  ShoppingList,
  ShoppingListComparison,
  ShoppingListItem,
  ShoppingRecommendation,
  ShoppingListSummary,
  Store,
  StoreProduct,
  SubscriptionStatus,
  User,
  UserPreference,
  WhatsAppContact,
  WhatsAppContactInput,
} from "@/types/api";

export interface ProductFilters {
  query?: string;
  brand?: string;
  gtin?: string;
  category?: string;
  page?: number;
  size?: number;
  storeId?: string;
  unit?: string;
  quantity?: number;
  sort?: string;
}

export const authApi = {
  login: (input: { email: string; password: string }) =>
    apiRequest<AuthResponse>("/auth/login", {
      method: "POST",
      body: input,
      authenticated: false,
    }),
  /** 202 sem corpo e sem sessão, exista ou não conta com o e-mail (o dono recebe um aviso). */
  register: (input: { name: string; email: string; password: string }) =>
    apiRequest<void>("/auth/register", {
      method: "POST",
      body: input,
      authenticated: false,
    }),
  logout: () => apiRequest<void>("/auth/logout", { method: "POST" }),
  logoutEverywhere: () => apiRequest<void>("/auth/logout-all", { method: "POST" }),
  changePassword: (currentPassword: string, newPassword: string) =>
    apiRequest<void>("/auth/password", { method: "POST", body: { currentPassword, newPassword } }),
  session: () => apiRequest<User | undefined>("/auth/session", { authenticated: false }),
  moveSessionToCookie: (legacyToken: string) =>
    apiRequest<User>("/auth/session", {
      method: "POST",
      headers: { Authorization: `Bearer ${legacyToken}` },
      authenticated: false,
    }),
  deleteAccount: (confirmation: AccountDeletionConfirmation) =>
    apiRequest<void>("/users/me", { method: "DELETE", body: confirmation }),
  googleConfig: () =>
    apiRequest<GoogleSignInConfig>("/auth/google/config", { authenticated: false }),
  exportData: () => apiRequest<Record<string, unknown>>("/users/me/export"),
  updateUser: (name: string) =>
    apiRequest<User>("/users/me", { method: "PATCH", body: { name } }),
  requestEmailVerification: () =>
    apiRequest<void>("/auth/email-verifications", { method: "POST" }),
  confirmEmail: (token: string) =>
    apiRequest<void>("/auth/email-verifications/confirm", {
      method: "POST",
      body: { token },
      authenticated: false,
    }),
  requestPasswordReset: (email: string) =>
    apiRequest<void>("/auth/password-resets", {
      method: "POST",
      body: { email },
      authenticated: false,
    }),
  resetPassword: (token: string, password: string) =>
    apiRequest<void>("/auth/password-resets/confirm", {
      method: "POST",
      body: { token, password },
      authenticated: false,
    }),
};

export const basicItemApi = {
  search: (query: string | undefined, cityId: string | undefined, signal?: AbortSignal) =>
    apiRequest<BasicItem[]>(`/basic-items?${queryString({ query, cityId })}`, { anonymous: true, signal }),
  compare: (slug: string, cityId: string, storeIds?: string[]) =>
    apiRequest<BasicItemComparison>(
      `/basic-items/${slug}?${queryString({ cityId, storeIds: storeIds?.join(",") })}`,
    ),
  ofCatalogItem: (catalogItemId: string, cityId: string) =>
    apiRequest<BasicItem | undefined>(
      `/basic-items/of-catalog-item/${catalogItemId}?${queryString({ cityId })}`,
      { anonymous: true },
    ).then((item) => item ?? null),
};

export const catalogApi = {
  catalogItems: (
    filters: PriceRange & { query?: string; cityId?: string; storeIds?: string[]; page?: number; size?: number },
    signal?: AbortSignal,
  ) =>
    apiRequest<PageResponse<CatalogItem>>(
      `/catalog/items?${queryString({ ...filters, storeIds: filters.storeIds?.join(",") })}`,
      { anonymous: true, signal },
    ),
  // Vai com a sessão, quando existe, para a API aplicar o plano da conta.
  catalogItem: (id: string, cityId?: string, storeIds?: string[]) =>
    apiRequest<CatalogItemDetail>(
      `/catalog/items/${id}?${queryString({ cityId, storeIds: storeIds?.join(",") })}`,
    ),
  publicCatalogItem: (id: string, cityId: string) =>
    apiRequest<CatalogItemDetail>(`/catalog/items/${id}?${queryString({ cityId })}`, { anonymous: true }),
  catalogItemHistory: (id: string, cityId: string, storeIds?: string[]) =>
    apiRequest<CatalogItemHistory>(
      `/catalog/items/${id}/history?${queryString({ cityId, storeIds: storeIds?.join(",") })}`,
    ),
  discoverProducts: (filters: ProductFilters & { cityId?: string; storeIds?: string[] } = {}, signal?: AbortSignal) =>
    apiRequest<PageResponse<ProductDiscoveryResult>>(
      `/products/discovery?${queryString({ ...filters, storeIds: filters.storeIds?.join(",") })}`,
      { anonymous: true, signal },
    ),
  cities: (stateId?: string, page = 0, size = 100) =>
    apiRequest<PageResponse<City>>(
      `/cities?${queryString({ stateId, page, size })}`,
      {
        anonymous: true,
      },
    ),
  products: (filters: ProductFilters = {}, signal?: AbortSignal) =>
    apiRequest<PageResponse<Product>>(
      `/products?${queryString({ size: 20, ...filters })}`,
      {
        anonymous: true,
        signal,
      },
    ),
  productFilters: (query: string, signal?: AbortSignal) =>
    apiRequest<ProductSearchFacets>(
      `/products/filters?${queryString({ query })}`,
      { anonymous: true, signal },
    ),
  product: (id: string) =>
    apiRequest<Product>(`/products/${id}`, { anonymous: true }),
  offers: (
    ids: string[],
    cityId: string,
    signal?: AbortSignal,
    storeIds: string[] = [],
  ) =>
    apiRequest<ProductOffers[]>(
      `/products/offers?${queryString({ ids: ids.join(","), cityId, storeIds: storeIds.join(",") })}`,
      { anonymous: true, signal },
    ),
  chains: (page = 0, size = 100) =>
    apiRequest<PageResponse<SupermarketChain>>(`/chains?${queryString({ page, size })}`, { anonymous: true }),
  stores: (cityId?: string, page = 0, size = 100) =>
    apiRequest<PageResponse<Store>>(
      `/stores?${queryString({ cityId, page, size })}`,
      {
        anonymous: true,
      },
    ),
  allStores: async (cityId: string) => {
    const first = await catalogApi.stores(cityId);
    const stores = [...first.content];
    for (let page = 1; page < first.totalPages; page++) {
      stores.push(...(await catalogApi.stores(cityId, page)).content);
    }
    return stores;
  },
  compareAllProductOffers: async (
    productId: string,
    cityId: string,
    storeIds: string[] = [],
  ) => {
    const first = await catalogApi.compareProduct(
      productId,
      cityId,
      0,
      100,
      storeIds,
    );
    const content = [...first.stores.content];
    for (let page = 1; page < first.stores.totalPages; page++) {
      content.push(
        ...(
          await catalogApi.compareProduct(
            productId,
            cityId,
            page,
            100,
            storeIds,
          )
        ).stores.content,
      );
    }
    return { ...first, stores: { ...first.stores, content } };
  },
  store: (id: string) =>
    apiRequest<Store>(`/stores/${id}`, { anonymous: true }),
  storeProducts: (
    id: string,
    query: string,
    prices: PriceRange,
    page = 0,
    signal?: AbortSignal,
  ) =>
    apiRequest<PageResponse<StoreProduct>>(
      `/stores/${id}/products?${queryString({ query, ...prices, page, size: 30 })}`,
      { anonymous: true, signal },
    ),
  priceHistory: (productId: string, storeId: string, page = 0, size = 20) =>
    apiRequest<PageResponse<PriceRecord>>(
      `/prices?${queryString({ productId, storeId, page, size })}`,
    ),
  compareProduct: (
    productId: string,
    cityId: string,
    page = 0,
    size = 100,
    storeIds: string[] = [],
  ) =>
    apiRequest<ProductComparison>(
      `/comparisons/products?${queryString({ productId, cityId, page, size, storeIds: storeIds.join(",") })}`,
    ),
};

export const preferenceApi = {
  get: () => apiRequest<UserPreference>("/users/me/preferences"),
  setCity: (cityId: string) =>
    apiRequest<UserPreference>("/users/me/preferences/preferred-city", {
      method: "PUT",
      body: { cityId },
    }),
  clearCity: () =>
    apiRequest<UserPreference>("/users/me/preferences/preferred-city", {
      method: "DELETE",
    }),
  addFavoriteStore: (storeId: string) =>
    apiRequest<UserPreference>(
      `/users/me/preferences/favorite-stores/${storeId}`,
      { method: "PUT" },
    ),
  removeFavoriteStore: (storeId: string) =>
    apiRequest<UserPreference>(
      `/users/me/preferences/favorite-stores/${storeId}`,
      { method: "DELETE" },
    ),
};

export const whatsAppApi = {
  get: () => apiRequest<WhatsAppContact>("/users/me/whatsapp"),
  save: (input: WhatsAppContactInput) =>
    apiRequest<WhatsAppContact>("/users/me/whatsapp", { method: "PUT", body: input }),
  remove: () => apiRequest<WhatsAppContact>("/users/me/whatsapp", { method: "DELETE" }),
};

export const checklistApi = {
  list: () => apiRequest<ChecklistSummary[]>("/checklists"),
  get: (id: string) => apiRequest<Checklist>(`/checklists/${id}`),
  create: (name: string) => apiRequest<Checklist>("/checklists", { method: "POST", body: { name } }),
  rename: (id: string, name: string) =>
    apiRequest<Checklist>(`/checklists/${id}`, { method: "PUT", body: { name } }),
  remove: (id: string) => apiRequest<void>(`/checklists/${id}`, { method: "DELETE" }),
  addItem: (id: string, item: { name: string; quantity: number }) =>
    apiRequest<ChecklistItem>(`/checklists/${id}/items`, { method: "POST", body: item }),
  changeQuantity: (id: string, itemId: string, quantity: number) =>
    apiRequest<ChecklistItem>(`/checklists/${id}/items/${itemId}`, { method: "PUT", body: { quantity } }),
  removeItem: (id: string, itemId: string) =>
    apiRequest<void>(`/checklists/${id}/items/${itemId}`, { method: "DELETE" }),
  check: (id: string, itemId: string) =>
    apiRequest<ChecklistItem>(`/checklists/${id}/items/${itemId}/check`, { method: "PUT" }),
  uncheck: (id: string, itemId: string) =>
    apiRequest<ChecklistItem>(`/checklists/${id}/items/${itemId}/check`, { method: "DELETE" }),
  uncheckAll: (id: string) => apiRequest<Checklist>(`/checklists/${id}/checks`, { method: "DELETE" }),
};

export const shoppingListApi = {
  list: (page = 0, size = 20) =>
    apiRequest<PageResponse<ShoppingListSummary>>(
      `/shopping-lists?${queryString({ page, size })}`,
    ),
  get: (id: string) => apiRequest<ShoppingList>(`/shopping-lists/${id}`),
  create: (input: {
    name: string;
    shoppingType: "DAILY" | "WEEKLY" | "MONTHLY" | "CUSTOM";
  }) =>
    apiRequest<ShoppingList>("/shopping-lists", {
      method: "POST",
      body: input,
    }),
  update: (
    id: string,
    input: {
      name: string;
      shoppingType: "DAILY" | "WEEKLY" | "MONTHLY" | "CUSTOM";
    },
  ) =>
    apiRequest<ShoppingList>(`/shopping-lists/${id}`, {
      method: "PUT",
      body: input,
    }),
  remove: (id: string) =>
    apiRequest<void>(`/shopping-lists/${id}`, { method: "DELETE" }),
  addItem: (
    id: string,
    input: { productId?: string; catalogItemId?: string; basicItem?: string; quantity: number },
  ) =>
    apiRequest<ShoppingListItem>(`/shopping-lists/${id}/items`, {
      method: "POST",
      body: input,
    }),
  updateItem: (id: string, itemId: string, quantity: number) =>
    apiRequest<ShoppingListItem>(`/shopping-lists/${id}/items/${itemId}`, {
      method: "PUT",
      body: { quantity },
    }),
  removeItem: (id: string, itemId: string) =>
    apiRequest<void>(`/shopping-lists/${id}/items/${itemId}`, {
      method: "DELETE",
    }),
  compare: (
    id: string,
    cityId: string,
    page = 0,
    size = 100,
    storeIds: string[] = [],
  ) =>
    apiRequest<ShoppingListComparison>(
      `/comparisons/shopping-lists/${id}?${queryString({ cityId, page, size, storeIds: storeIds.join(",") })}`,
    ),
  substitutes: (id: string, cityId: string) =>
    apiRequest<ListSubstitutes>(`/comparisons/shopping-lists/${id}/substitutes?${queryString({ cityId })}`),
  switchToAnyBrand: (id: string, itemId: string) =>
    apiRequest<ShoppingListItem>(`/shopping-lists/${id}/items/${itemId}/any-brand`, { method: "POST" }),
  replaceItem: (id: string, itemId: string, input: { catalogItemId: string; quantity: number }) =>
    apiRequest<ShoppingListItem>(`/shopping-lists/${id}/items/${itemId}/replacement`, { method: "POST", body: input }),
  goodPrices: (id: string, cityId: string) =>
    apiRequest<ListGoodPrices>(`/comparisons/shopping-lists/${id}/good-prices?${queryString({ cityId })}`),
  recommendation: (id: string, cityId: string, storeIds: string[] = []) =>
    apiRequest<ShoppingRecommendation>(
      `/comparisons/shopping-lists/${id}/recommendation?${queryString({ cityId, storeIds: storeIds.join(",") })}`,
    ),
};

export const alertApi = {
  list: (page = 0, size = 20) =>
    apiRequest<PageResponse<PriceAlert>>(
      `/alerts?${queryString({ page, size })}`,
    ),
  create: (input: CreatePriceAlertInput) =>
    apiRequest<PriceAlert>("/alerts", { method: "POST", body: input }),
  deactivate: (id: string) =>
    apiRequest<PriceAlert>(`/alerts/${id}/deactivation`, { method: "PATCH" }),
  notifications: (page = 0, size = 20) =>
    apiRequest<PageResponse<AlertNotification>>(
      `/notifications?${queryString({ page, size })}`,
    ),
  unreadNotifications: () => apiRequest<{ unread: number }>("/notifications/unread-count"),
  markNotificationRead: (id: string) =>
    apiRequest<AlertNotification>(`/notifications/${id}/read`, {
      method: "PATCH",
    }),
};

export const adminApi = {
  audit: (page = 0, size = 20) =>
    apiRequest<PageResponse<AdminAudit>>(
      `/admin/audit?${queryString({ page, size })}`,
    ),
  registerSource: (input: {
    code: string;
    name: string;
    baseUrl: string;
    verifiedAt: string;
  }) => apiRequest("/admin/sources", { method: "POST", body: input }),
  ingestChain: (input: unknown) =>
    apiRequest("/admin/chains", { method: "POST", body: input }),
  ingestStore: (input: unknown) =>
    apiRequest("/admin/stores", { method: "POST", body: input }),
  ingestProduct: (input: unknown) =>
    apiRequest("/admin/products", { method: "POST", body: input }),
  recordPrice: (input: unknown) =>
    apiRequest("/admin/prices", { method: "POST", body: input }),
  collectionHealth: () => apiRequest<CollectionHealth>("/admin/collections/health"),
  basicItemCoverage: (cityId: string) =>
    apiRequest<BasicItemCoverage>(`/admin/basic-items/coverage?${queryString({ cityId })}`),
  collect: (collectorCode: string, existingOnly: boolean) =>
    apiRequest<unknown>(`/admin/collections?${queryString({ collectorCode, existingOnly: String(existingOnly) })}`, { method: "POST" }),
};

export const subscriptionApi = {
  status: () => apiRequest<SubscriptionStatus>("/subscription"),
  checkout: (billingCycle: BillingCycle) =>
    apiRequest<{ checkoutUrl: string }>("/subscription/checkout", { method: "POST", body: { billingCycle } }),
  cancelSubscription: () => apiRequest<SubscriptionStatus>("/subscription", { method: "DELETE" }),
  openPix: (billingCycle: BillingCycle) =>
    apiRequest<PixPayment>("/subscription/mercadopago/pix", { method: "POST", body: { billingCycle } }),
  confirmPix: (paymentId: string) =>
    apiRequest<{ status: PixStatus }>(`/subscription/mercadopago/pix/${paymentId}/confirm`, { method: "POST" }),
  confirmMercadoPago: (paymentId: string) =>
    apiRequest<SubscriptionStatus>("/subscription/mercadopago/confirm", { method: "POST", body: { paymentId } }),
  premiumValue: (cityId: string) =>
    apiRequest<PremiumValue>(`/subscription/premium-value?${queryString({ cityId })}`),
};

interface DealFilters extends PriceRange {
  cityId: string;
  storeId?: string;
  category?: string;
  query?: string;
  onlyMyLists?: boolean;
  page?: number;
  size?: number;
}

export const dealApi = {
  list: ({ onlyMyLists = false, ...filters }: DealFilters) =>
    apiRequest<DealsPage>(
      `/deals?${queryString({ ...filters, onlyMyLists: onlyMyLists ? "true" : undefined })}`,
      { anonymous: !onlyMyLists },
    ),
};

interface RecordPurchaseInput {
  /** Criado no aparelho: reenviar a mesma compra não a registra duas vezes. */
  id: string;
  storeId: string;
  items: Array<{ itemId: string }>;
}

export const tripApi = {
  trip: (listId: string, storeId: string) =>
    apiRequest<Trip>(`/shopping-lists/${listId}/trip?${queryString({ storeId })}`),
  check: (listId: string, itemId: string) =>
    apiRequest<ShoppingListItem>(`/shopping-lists/${listId}/items/${itemId}/check`, { method: "PUT" }),
  uncheck: (listId: string, itemId: string) =>
    apiRequest<ShoppingListItem>(`/shopping-lists/${listId}/items/${itemId}/check`, { method: "DELETE" }),
  recordPurchase: (listId: string, input: RecordPurchaseInput) =>
    apiRequest<{ purchase: Purchase; listRestarted: boolean }>(`/shopping-lists/${listId}/purchases`, {
      method: "POST",
      body: input,
    }),
};

export const savingsApi = {
  month: (month?: string) => apiRequest<SavingsReport>(`/savings?${queryString({ month })}`),
  deletePurchase: (id: string) => apiRequest<void>(`/purchases/${id}`, { method: "DELETE" }),
};

export const recurringListApi = {
  mine: (cityId: string) => apiRequest<RecurringList[]>(`/recurring-lists?${queryString({ cityId })}`),
};

// O token do convite vai no corpo do pedido, nunca no endereço, para não ficar em logs.
export const sharingApi = {
  invite: (listId: string) =>
    apiRequest<{ token: string; expiresAt: string }>(`/shopping-lists/${listId}/invites`, { method: "POST" }),
  stopSharing: (listId: string) => apiRequest<void>(`/shopping-lists/${listId}/invites`, { method: "DELETE" }),
  removeMember: (listId: string, userId: string) =>
    apiRequest<void>(`/shopping-lists/${listId}/members/${userId}`, { method: "DELETE" }),
  preview: (token: string) =>
    apiRequest<{
      listId: string;
      listName: string;
      ownerName: string;
      items: number;
      members: number;
      alreadyIn: boolean;
      expiresAt: string;
    }>("/list-invites/preview", { method: "POST", body: { token } }),
  accept: (token: string) =>
    apiRequest<{ listId: string }>("/list-invites/acceptance", { method: "POST", body: { token } }),
};

