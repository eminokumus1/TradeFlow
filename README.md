# TradeFlow

A small, focused **crypto-trading simulation** for Android — real-time prices, a coin detail/trade
screen, and a paper-trading portfolio — built to demonstrate modern, idiomatic Android without
over-engineering.

> Prices are live from Binance's public API. Trading is simulated (paper trading): a starting
> balance of **$10,000 USDT**, orders and balance persisted locally.

## Screens
- **Market** — live tickers (24 curated USDT pairs) over a WebSocket, with green/red price-flash,
  search, and sort (name / price / 24h %).
- **Coin Detail** — live price + 24h stats (REST), with a BUY flow.
- **Portfolio** — USDT balance, your held assets (with live value & P&L), and order history; plus a
  simulation reset.

## Tech stack
- **100% Kotlin + Jetpack Compose**, single-Activity, **type-safe Navigation Compose**
- **Pragmatic Clean MVVM**: Presentation → Domain (use cases) → Data (repositories)
- **Hilt** for DI · **Coroutines / Flow** (StateFlow, SharedFlow, Channel)
- **Hybrid networking**: OkHttp **WebSocket** for the live price stream + **Retrofit** (kotlinx.serialization) for REST
- **Room** for local persistence (balance + orders)

## Architecture at a glance
```
presentation (Compose screens + ViewModels, StateFlow UI state)
      ↓ calls
domain (use cases, models, repository INTERFACES)   ← the dependency-inversion seam
      ↑ implemented by
data (repository impls: Room + Retrofit + WebSocket, mappers, DTOs)
```
See [ARCHITECTURE_PLAN.md](ARCHITECTURE_PLAN.md) for the detailed design and decisions.

## Running it
1. Open in a recent Android Studio (AGP 9.2.1 / Kotlin 2.2.10 toolchain).
2. Let Gradle sync (first sync downloads dependencies).
3. Run on an emulator or device (**minSdk 24**). **Internet is required** — live prices come from
   Binance and the mock order endpoint is `httpbin.org`.

## Tests
```
./gradlew testDebugUnitTest
```
Unit tests use hand-written fakes (no mocking library) + Turbine for Flow assertions.

## Deliberate simplifications
This is a focused sample, so a few things are intentionally scoped down (and would differ in a real
product):
- **Trade execution** is a mock POST to `httpbin.org` (echo) — enough to exercise the
  `Idempotency-Key` interceptor; a real app posts to its own backend.
- **Balance/orders are the local source of truth** (Room). In production the server owns money state;
  the client would cache + reconcile.
- **No limit orders** — order matching belongs on the server, not the client.
- **Portfolio value uses a one-time price snapshot** (REST) rather than a live stream — the WebSocket
  is scoped to the screens that need it.
