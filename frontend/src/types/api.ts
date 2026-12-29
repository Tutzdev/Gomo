export type UserRole = "USER" | "ADMIN";
export type ShoppingType = "DAILY" | "WEEKLY" | "MONTHLY" | "CUSTOM";
export type StockAvailability = "AVAILABLE" | "UNAVAILABLE" | "UNKNOWN";
export type RecommendationStatus = "COMPLETE_STORE_FOUND" | "NO_COMPLETE_STORE";
export type PremiumSource = "SUBSCRIPTION" | "ADMIN" | "NONE";
export type BillingCycle = "MONTHLY" | "ANNUAL";
export type PlanLimit =
  | "SHOPPING_LISTS"
  | "LIST_ITEMS"
  | "ACTIVE_ALERTS"
  | "PRICE_HISTORY"
  | "BELOW_AVERAGE_ALERTS"
  | "DEALS_FOR_MY_LISTS"
  | "SHARED_LISTS";

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiProblem {
  title?: string;
  detail?: string;
  status?: number;
  code?: string;
  limit?: PlanLimit;
  path?: string;
  timestamp?: string;
  errors?: Array<{ field: string; message: string }>;
}

export interface User {
  id: string;
  name: string;
  email: string;
  role: UserRole;
  emailVerified: boolean;
  subscriber: boolean;
  premium: boolean;
  premiumSource: PremiumSource;
  paidUntil: string | null;
  pictureUrl?: string | null;
  hasPassword?: boolean;
  createdAt: string;
  updatedAt: string;
}

/** Com `visibleStoreLimit` null, todos os mercados aparecem. */
export interface ComparisonAccess {
  premium: boolean;
  visibleStoreLimit: number | null;
  lockedStores: number;
}

export interface StartedCheckout {
  checkoutId: string;
  checkoutUrl: string;
}

export interface SubscriptionStatus {
  premium: boolean;
  premiumSource: PremiumSource;
  paidUntil: string | null;
  renews: boolean;
  checkoutAvailable: boolean;
  checkoutRenews: boolean;
  freeLimits: {
    shoppingLists: number;
    listItems: number;
    activeAlerts: number;
    visibleStores: number;
  };
  usage: { shoppingLists: number; activeAlerts: number };
}

export interface PremiumValue {
  listName: string | null;
  savings: number | null;
  storeCount: number;
}

export interface CatalogItemHistory {
  itemId: string;
  since: string;
  stores: Array<{
    storeId: string;
    storeName: string;
    points: Array<{ day: string; price: number }>;
  }>;
  verdict: PriceVerdict;
}

export interface PriceVerdict {
  kind: "LOWEST_IN_PERIOD" | "BELOW_AVERAGE" | "USUAL" | "ABOVE_AVERAGE" | "NOT_ENOUGH_DATA";
  currentPrice: number | null;
  averagePrice: number | null;
  lowestPrice: number | null;
  lowestDay: string | null;
  /** Negativo: mais barato que o preço de sempre. */
  differencePercent: number | null;
  days: number;
  periodDays: number;
}

export interface AuthResponse {
  /** null no site: a sessão vai num cookie HttpOnly. */
  accessToken: string | null;
  tokenType: "Bearer" | "Cookie";
  expiresAt: string;
  user: User;
}

export interface City {
  id: string;
  stateId: string;
  name: string;
}

export interface Product {
  id: string;
  gtin: string | null;
  name: string;
  brand: string | null;
  description: string | null;
  unit: string | null;
  quantity: number | null;
  category: string | null;
  packageDescription: string | null;
  imageUrl: string | null;
  originUrl: string | null;
  sourceId: string;
  sourceReference: string;
  collectedAt: string;
  updatedAt: string;
}

export type StorePriceStatus = "CURRENT" | "OUTDATED" | "NO_PRICES";

export interface SupermarketChain {
  id: string;
  name: string;
}

export interface Store {
  id: string;
  supermarketChainId: string;
  cityId: string;
  name: string;
  address: string | null;
  latitude: number | null;
  longitude: number | null;
  active: boolean;
  sourceId: string;
  sourceReference: string;
  collectedAt: string;
  updatedAt: string;
  lastPriceCollectedAt: string | null;
  priceSourceNote: string | null;
  /** Só vem em /stores e /stores/{id}; nas comparações é null. */
  priceStatus?: StorePriceStatus | null;
  /** Cidades vizinhas onde a loja só entrega; ela continua em `cityId`. */
  deliveries?: StoreDelivery[];
}

export interface StoreDelivery {
  cityId: string;
  deliveryDays: string | null;
}

export type SalesChannel = "ONLINE" | "PHYSICAL_FLYER" | "UNSPECIFIED";

export interface PriceRecord {
  sourceProductReference: string | null;
  sourceProductName: string | null;
  salesChannel: SalesChannel;
  id: string;
  productId: string;
  storeId: string;
  regularPrice: number;
  promotionalPrice: number | null;
  currency: string;
  availability: StockAvailability;
  collectedAt: string;
  recordedAt: string;
  validUntil: string | null;
  promotionValidUntil: string | null;
  promotionCondition: string | null;
  sourceId: string;
  sourceReference: string;
  originUrl: string | null;
}

export interface PriceQuote {
  status: "KNOWN" | "EXPIRED" | "OUT_OF_STOCK" | "NO_OBSERVATION";
  availability: StockAvailability;
  unitPrice: number | null;
  promotionApplied: boolean;
  expiresAt: string | null;
  observation: PriceRecord | null;
}

export interface ProductComparison {
  possibleMatches: Product[];
  productId: string;
  productName: string;
  cityId: string;
  currency: string;
  comparedAt: string;
  stores: PageResponse<{
    storeId: string;
    storeName: string;
    price: PriceQuote;
    measurementPrice: MeasurementPrice | null;
    matchedProduct: Product | null;
    priceSourceNote: string | null;
  }>;
  access: ComparisonAccess;
}

export interface MeasurementPrice {
  amount: number;
  unit: string;
}

export interface ProductDiscoveryResult {
  displayName: string;
  product: Product;
  offers: ProductComparison["stores"]["content"];
  catalogEntries: number;
  identityConfirmed: boolean;
}

export interface ProductOffers {
  productId: string;
  offers: ProductComparison["stores"]["content"];
}

export interface ShoppingListSummary {
  id: string;
  name: string;
  shoppingType: ShoppingType;
  createdAt: string;
  updatedAt: string;
  version: number;
  owned: boolean;
  ownerName: string | null;
  memberCount: number;
}

export interface ShoppingListItem {
  id: string;
  productId: string;
  productName: string;
  quantity: number;
  catalogItemId: string | null;
  imageUrl: string | null;
  checkedAt: string | null;
  checkedBy: string | null;
  checkedByName: string | null;
  basicItem: string | null;
  anyBrandSuggestion: { basicItem: string; name: string } | null;
}

export interface CatalogItem {
  id: string;
  name: string;
  brand: string | null;
  sizeLabel: string;
  category: string | null;
  imageUrl: string | null;
  productId: string;
  storeCount: number;
  pricedStores: number;
  lowestPrice: number | null;
  highestPrice: number | null;
  lowestPriceStore: string | null;
  pricesCollectedAt: string | null;
}

export interface CatalogItemDetail {
  item: CatalogItem;
  offers: {
    storeId: string;
    storeName: string;
    productId: string | null;
    storeProductName: string | null;
    originUrl: string | null;
    price: PriceQuote;
  }[];
  storesWithoutPrice: number;
  missingStores: MissingStore[];
  access: ComparisonAccess;
}

export type MissingPriceReason = "NOT_SOLD_ONLINE" | "OUT_OF_STOCK" | "OUTDATED_PRICES";

export interface MissingStore {
  storeId: string;
  storeName: string;
  reason: MissingPriceReason;
  lastPriceCollectedAt: string | null;
}

export interface BasicItem {
  slug: string;
  name: string;
  aisle: string;
  measure: string;
  typicalPackage: string;
  pricedStores: number;
  comparedStores: number;
  lowestPricePerMeasure: number | null;
  lowestPriceStore: string | null;
}

export interface BasicItemOffer {
  storeId: string;
  storeName: string;
  productId: string;
  catalogItemId: string | null;
  productName: string | null;
  packageLabel: string | null;
  pricePerMeasure: number | null;
  typicalPackage: boolean;
  originUrl: string | null;
  price: PriceQuote;
}

export interface BasicItemComparison {
  item: BasicItem;
  comparedAt: string;
  offers: BasicItemOffer[];
  missingStores: MissingStore[];
  access: ComparisonAccess;
}

export interface BasicItemCoverage {
  stores: { id: string; name: string; pricedItems: number }[];
  items: { slug: string; name: string; aisle: string; pricedStoreIds: string[] }[];
}

export interface ShoppingList extends Omit<ShoppingListSummary, "memberCount"> {
  items: ShoppingListItem[];
  members: Array<{ userId: string; name: string; joinedAt: string }>;
}

export interface ShoppingComparisonItem {
  matchedProduct: Product | null;
  hasPossibleMatches: boolean;
  productId: string;
  productName: string;
  quantity: number;
  price: PriceQuote;
  lineTotal: number | null;
}

export interface ShoppingStoreComparison {
  priceSourceNote: string | null;
  storeId: string;
  storeName: string;
  requestedItems: number;
  pricedItems: number;
  missingItems: number;
  subtotalKnown: number | null;
  completeShoppingList: boolean;
  items: ShoppingComparisonItem[];
}

export interface ShoppingListComparison {
  shoppingListId: string;
  cityId: string;
  currency: string;
  comparedAt: string;
  stores: PageResponse<ShoppingStoreComparison>;
  access: ComparisonAccess;
}

export interface StoreRecommendationCandidate {
  storeId: string;
  storeName: string;
  total: number | null;
  requestedItems: number;
  pricedItems: number;
  missingItems: number;
  missingProductIds: string[];
  completeShoppingList: boolean;
  stockUncertain: boolean;
}

export interface ShoppingRecommendation {
  shoppingListId: string;
  cityId: string;
  currency: string;
  comparedAt: string;
  evaluatedStores: number;
  status: RecommendationStatus;
  recommendation: StoreRecommendationCandidate | null;
  closestMatches: StoreRecommendationCandidate[];
  combination: ShoppingCombination;
  splitSavings: {
    storeId: string;
    storeName: string;
    comparedItems: number;
    savings: number;
  } | null;
  twoStoreCombination: ShoppingCombination;
  twoStoreSavings: ShoppingRecommendation["splitSavings"];
}

export interface ProductSearchFacets {
  brands: string[];
  categories: string[];
  measurements: Array<{ unit: string; quantity: number }>;
  markets: Array<{ id: string; name: string }>;
}

export interface ShoppingCombination {
  requestedItems: number;
  pricedItems: number;
  missingProductIds: string[];
  subtotalKnown: number | null;
  completeShoppingList: boolean;
  savingsAgainstCompleteStore: number | null;
  stores: Array<{
    storeId: string;
    storeName: string;
    subtotal: number;
    items: ShoppingComparisonItem[];
  }>;
  locked: boolean;
  storeCount: number;
}

export interface StoreProduct {
  product: Product;
  price: PriceQuote;
}

export type PriceAlertKind = "TARGET_PRICE" | "BELOW_AVERAGE";

export type CreatePriceAlertInput =
  | { productId: string; cityId: string; kind: "TARGET_PRICE"; targetPrice: number }
  | { productId: string; cityId: string; kind: "BELOW_AVERAGE"; discountPercent: number };

export interface PriceAlert {
  id: string;
  productId: string;
  cityId: string;
  kind: PriceAlertKind;
  targetPrice: number | null;
  discountPercent: number | null;
  active: boolean;
  createdAt: string;
  updatedAt: string;
  lastNotifiedAt: string | null;
}

export interface AlertNotification {
  id: string;
  alertId: string;
  priceRecordId: string;
  storeId: string;
  unitPrice: number;
  createdAt: string;
  readAt: string | null;
  productId: string;
  productName: string;
  storeName: string;
  cityId: string;
  alertKind: PriceAlertKind;
  targetPrice: number | null;
  discountPercent: number | null;
}

export interface WhatsAppContact {
  available: boolean;
  phoneNumber: string | null;
  consentedAt: string | null;
}

export interface WhatsAppContactInput {
  phoneNumber: string;
  consent: boolean;
}

export interface UserPreference {
  preferredCityId: string | null;
  favoriteStoreIds: string[];
}

export type MarketStatus = "OK" | "STALE" | "DOWN" | "NO_SOURCE";
export type CollectionRunStatus = "RUNNING" | "SUCCESS" | "PARTIAL" | "FAILED";

export interface CollectorHealth {
  code: string;
  scheduled: boolean;
  lastStatus: CollectionRunStatus | null;
  lastRunAt: string | null;
  lastSuccessAt: string | null;
  lastError: string | null;
}

export interface MarketHealth {
  storeId: string | null;
  storeName: string;
  status: MarketStatus;
  lastPriceAt: string | null;
  /** Quando o preço mais recente deixa de valer (null sem preço). */
  priceExpiresAt: string | null;
  currentProducts: number;
  collectors: CollectorHealth[];
}

export interface CollectionHealth {
  checkedAt: string;
  healthy: boolean;
  staleAfter: string;
  priceMaxAge: string;
  markets: MarketHealth[];
}

export interface AdminAudit {
  id: string;
  actorUserId: string;
  action: string;
  resourceType: string;
  resourceId: string;
  occurredAt: string;
}

export interface Deal {
  itemId: string;
  name: string;
  brand: string | null;
  sizeLabel: string;
  category: string | null;
  imageUrl: string | null;
  storeId: string;
  storeName: string;
  price: number;
  usualPrice: number;
  discountPercent: number;
  promotion: boolean;
  lowestIn90Days: boolean;
  collectedAt: string;
}

export interface DealsPage {
  cityId: string;
  computedAt: string;
  minimumDiscountPercent: number;
  deals: PageResponse<Deal>;
  stores: Array<{ storeId: string; storeName: string; deals: number }>;
  categories: Array<{ category: string; deals: number }>;
  onlyMyLists: boolean;
}

export interface Trip {
  listId: string;
  listName: string;
  storeId: string;
  storeName: string;
  cityId: string;
  items: TripItem[];
  pricedItems: number;
  expectedTotal: number;
}

export interface TripItem {
  itemId: string;
  productId: string;
  productName: string;
  quantity: number;
  catalogItemId: string | null;
  imageUrl: string | null;
  /** null: o Gomo não tem preço atual deste item neste mercado. */
  unitPrice: number | null;
  lineTotal: number | null;
  promotion: boolean;
  checkedAt: string | null;
  checkedBy: string | null;
  checkedByName: string | null;
}

export interface Purchase {
  id: string;
  listId: string | null;
  listName: string;
  storeId: string;
  storeName: string;
  purchasedAt: string;
  totalPaid: number;
  comparedItems: number;
  comparedPaid: number;
  comparedCityAverage: number;
  /** Negativo: a pessoa pagou mais que a média. */
  savings: number;
  itemsWithoutPrice: number;
  items: Array<{
    productId: string;
    productName: string;
    quantity: number;
    unitPrice: number;
    cityAveragePrice: number | null;
    cityStores: number;
    linePaid: number;
    savings: number | null;
  }>;
}

export interface SavingsReport {
  /** yyyy-MM */
  month: string;
  purchases: number;
  totalPaid: number;
  savings: number;
  comparedItems: number;
  locked: boolean;
  details: Purchase[];
}

export interface ListGoodPrices {
  listId: string;
  cityId: string;
  locked: boolean;
  stockUpItems: number;
  belowAverageItems: number;
  items: Array<{
    itemId: string;
    productId: string;
    productName: string;
    catalogItemId: string | null;
    quantity: number;
    kind: "LOWEST_IN_PERIOD" | "BELOW_AVERAGE";
    currentPrice: number;
    storeId: string;
    storeName: string;
    usualPrice: number;
    differencePercent: number;
    lowestPrice: number;
    periodDays: number;
    stockUp: boolean;
  }>;
}

export interface ListSubstitutes {
  listId: string;
  cityId: string;
  locked: boolean;
  substitutes: number;
  items: Array<{
    itemId: string;
    productName: string;
    quantity: number;
    price: number;
    pricePerMeasure: number;
    measureUnit: "KG" | "L" | "UN";
    substituteCatalogItemId: string;
    substituteName: string;
    substituteBrand: string | null;
    substituteSize: string;
    substituteImageUrl: string | null;
    substitutePrice: number;
    substitutePricePerMeasure: number;
    substituteStoreId: string;
    substituteStoreName: string;
    suggestedQuantity: number;
    savingsPercent: number;
  }>;
}

export interface RecurringList {
  listId: string;
  name: string;
  shoppingType: ShoppingType;
  cityId: string;
  storeId: string | null;
  storeName: string | null;
  total: number | null;
  /** Quando false, `total` soma só os itens que o mercado tem. */
  complete: boolean;
  pricedItems: number;
  requestedItems: number;
  previousDay: string | null;
  previousTotal: number | null;
  previousStoreName: string | null;
  /** total − previousTotal: negativo é mais barato hoje; null sem base de comparação ou com a lista alterada. */
  difference: number | null;
  listChanged: boolean;
}

export interface ChecklistSummary {
  id: string;
  name: string;
  itemCount: number;
  checkedCount: number;
  updatedAt: string;
}

export interface ChecklistItem {
  id: string;
  name: string;
  quantity: number;
  checkedAt: string | null;
}

export interface Checklist {
  id: string;
  name: string;
  items: ChecklistItem[];
  createdAt: string;
  updatedAt: string;
}

export interface GoogleSignInConfig {
  enabled: boolean;
}

export type AccountDeletionConfirmation = { password: string } | { confirmation: "EXCLUIR" };
