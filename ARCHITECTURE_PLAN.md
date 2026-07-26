# TradeFlow — Architecture & Implementation Plan

A 3-screen crypto-trading simulation app built as a live-code-review deliverable. The goal is a
**modern, idiomatic, but deliberately not over-engineered** codebase — every line should be
explainable line-by-line in a live session. No custom Gradle plugins, no multi-module split, no
speculative abstractions.

## Tech stack
- **AGP 9.2.1 · Kotlin 2.2.10 · Gradle 9.4.1 · Compose BOM 2026.02.01**
- `compileSdk 36 · minSdk 24 · targetSdk 36`, namespace `com.eminokumus.tradeflow`
- 100% Kotlin + Jetpack Compose, Single-Activity + **type-safe Navigation Compose**
- Pragmatic Clean MVVM: Presentation → Domain (UseCases) → Data (Repository)
- Hilt (Dagger) DI · Coroutines + StateFlow + SharedFlow + Channels
- Hybrid network layer: **OkHttp `WebSocketListener`** for real-time Binance price streaming +
  **Retrofit** for REST (24h stats GET, portfolio price-snapshot GET, order-execution POST with `Idempotency-Key`)
- Market screen subscribes to a **combined WebSocket stream** of exactly its **~24-coin USDT market
  list** (`/stream?streams=btcusdt@ticker/…`) — the efficient, real-world approach (only the symbols
  we render). `.conflate()` keeps the 120Hz UI on the latest snapshot under bursts. (The all-market
  `!ticker@arr` firehose was dropped: it accepts a connection but pushes no data.)
- Room for USDT balance ($10,000 default) + executed orders (price ticks stay in RAM/StateFlow)

### Key decisions
1. **`kotlinx.serialization`** used for **both** type-safe nav routes **and** the Retrofit REST
   layer (`converter-kotlinx-serialization`) — one serialization lib, reflection-free, and one
   fewer KSP processor than Moshi.
2. **Trade POST** hits `https://httpbin.org/post` (echo) via Retrofit `@Url`, so the
   `Idempotency-Key` interceptor + HTTP logging genuinely fire and are visible in Logcat.
3. **Tests**: focused unit tests — `ExecuteBuyOrderUseCase` (balance math / insufficient funds) +
   a Turbine `Flow` test. Hand-written fakes, no mocking lib.
4. **Assets are derived, not stored** — positions are a projection of the order ledger (single
   source of truth, no drift; event-sourcing-lite). The portfolio values them with a **one-time REST
   price snapshot** (`GET /ticker/price?symbols=[…]`), so the WebSocket stays scoped to the live
   market/detail screens rather than streaming a jittery portfolio value.

## Explainable concepts → where they live
| Concept | Location |
|---|---|
| `@JvmInline value class` | `domain/model/CoinSymbol.kt`, `Amount.kt` |
| `supervisorScope` + parallel `async` | `CoinDetailViewModel` (mock stats-failure toggle) |
| `Flow.conflate()` | `PriceWebSocketClient` callbackFlow (combined watchlist `@ticker` streams) |
| `LazyColumn` stability | `MarketWatchScreen` ~24 rows with `key`/`contentType`; only visible+changed rows recompose |
| `SharedFlow` (multi-subscriber) | `core/network/NetworkEventBus` (network banner) |
| `Channel.receiveAsFlow()` (single-consumer) | `CoinDetailViewModel` UI events (toast/nav) |
| `@Immutable` + `ImmutableList` stability | UI models (`TickerUi`, `AssetUi`) in `LazyColumn` |
| `Idempotency-Key` interceptor | `data/remote/rest/IdempotencyKeyInterceptor` |
| Atomic balance mutation | `PortfolioRepositoryImpl` via Room `withTransaction` |
| Derived state (order log → positions) | `ObserveAssetsUseCase` aggregates orders, valued via a REST snapshot |
| `LazyListScope` section extensions | `OrdersAndPortfolioScreen` (Balance / Assets / Orders sections) |

## Package structure (`com.eminokumus.tradeflow`)
```
├─ TradeFlowApp.kt                 @HiltAndroidApp
├─ MainActivity.kt                 @AndroidEntryPoint; hosts NavHost
├─ core/
│  ├─ di/          NetworkModule, DatabaseModule, RepositoryModule
│  ├─ network/     NetworkAlert, NetworkEventBus (SharedFlow)
│  └─ util/        Formatters
├─ domain/
│  ├─ model/       CoinSymbol, Amount, PriceDirection, Ticker, MarketStats, Order, Asset
│  ├─ repository/  MarketRepository, PortfolioRepository (interfaces)
│  └─ usecase/     ObservePrices, GetMarketStats, ExecuteBuyOrder, ObserveOrders, ObserveBalance, ObserveAssets
├─ data/
│  ├─ local/       TradeFlowDatabase, Converters, entity/*, dao/*
│  ├─ remote/rest/ MarketApi, IdempotencyKeyInterceptor, dto/*
│  ├─ remote/ws/   PriceWebSocketClient (combined @ticker streams), dto/{TickerDto,StreamFrameDto}, MarketSymbols
│  ├─ mapper/      Mappers
│  └─ repository/  MarketRepositoryImpl, PortfolioRepositoryImpl
├─ presentation/
│  ├─ navigation/  Routes (@Serializable), TradeFlowNavHost
│  ├─ common/      UiEvent
│  ├─ market/      Screen, ViewModel, UiState, components/*
│  ├─ detail/      Screen, ViewModel, UiState
│  └─ portfolio/   Screen, ViewModel, UiState
└─ ui/theme/       Color, Theme, Type (existing)
```

## Build order (each phase reviewed before the next)
- **Phase A — Build config**: version catalog, plugins (KSP/Hilt/serialization), Java 17, deps,
  manifest (INTERNET + app name), `TradeFlowApp`, `@AndroidEntryPoint`.
- **Phase B — Data layer**: value classes + formatters, Room, REST DTOs/API/interceptor, WS client,
  `NetworkEventBus`, Hilt modules, mappers, repository impls.
- **Phase C — Domain layer**: repository interfaces + use cases.
- **Phase D — Presentation layer**: routes, per-feature UiState → ViewModel → Screen, NavHost.
- **Phase E — Polish & tests**: flash animation, banner, search, states; unit tests.

## Screens
1. **MarketWatchScreen** — a `LazyColumn` of ~24 live tickers (from a combined WebSocket stream of
   the market list's `@ticker` streams) with per-row green/red flash, a search filter, and a
   `SharedFlow`-driven network banner. Stable `key`s + `@Immutable` rows keep price ticks from
   recomposing the whole list.
2. **CoinDetailScreen** — live price + 24h REST stats loaded in parallel via `supervisorScope`;
   quantity input + BUY → Retrofit POST (Idempotency-Key) → atomic balance deduct → `Channel`
   toast/nav event.
3. **OrdersAndPortfolioScreen** — USDT balance, **held assets** (order log aggregated into
   positions, valued by a one-time REST price snapshot with live P&L math), and reactive order
   history from Room `Flow`. One sectioned `LazyColumn` (Balance / Assets / Orders) built from
   `LazyListScope` extension functions.

## Verification
1. `./gradlew :app:assembleDebug` and `:app:testDebugUnitTest`.
2. Emulator: live flashing tickers, search filter, network banner on connectivity change.
3. BUY flow: Idempotency-Key + POST body visible in Logcat, success toast, nav back.
4. Portfolio: balance reduced from $10,000, order persisted across relaunch (Room).
5. Toggle `mockStatsFailure` → stats error but price keeps streaming (supervisorScope proof).
