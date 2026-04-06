# IsCrypto

A cryptocurrency ticker app for Android built as a portfolio/interview project.
Displays real-time 24hr ticker data from the Binance API with offline support and encrypted local storage.

---

## Features

- **Live ticker list** — displays all Binance 24hr trading pairs with symbol, price change % (color coded green/red), and bid/ask prices
- **Detail screen** — full breakdown of all available ticker properties for a selected pair
- **Pull to refresh** — manually refresh ticker data from the list screen
- **Offline support** — data is cached locally and available without an internet connection
- **Offline banner** — persistent bottom banner indicates when the device has no internet connection
- **Auto refresh on reconnect** — automatically fetches fresh data when internet connection is restored
- **Scroll to top FAB** — floating action button appears after scrolling down, animates back to top
- **Encrypted local storage** — ticker data is stored in a SQLCipher-encrypted Room database
- **Secure passphrase** — database passphrase is generated randomly and stored in EncryptedSharedPreferences backed by Android Keystore

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.x |
| UI | Jetpack Compose + Material3 |
| Architecture | MVVM + Repository pattern |
| DI | Hilt |
| Networking | Retrofit + OkHttp + Gson |
| Local storage | Room + SQLCipher |
| Security | EncryptedSharedPreferences + Android Keystore |
| Async | Kotlin Coroutines + Flow |
| Navigation | Jetpack Navigation Compose |
| Testing | JUnit4 + MockK + Turbine + Coroutines Test |

---

## Architecture

UI Layer (Compose Screens)
↓ observes StateFlow
ViewModel Layer (HiltViewModel)
↓ calls
Repository Layer (interface + impl)
↓                    ↓
Remote (Retrofit)     Local (Room + SQLCipher)
↓                    ↑
Binance API    ←→    Single source of truth

Data always flows from Room to the UI. The repository fetches from the network,
writes to Room, and the UI observes Room's Flow — never the network directly.

---

## API

**Base URL:** `https://api2.binance.com/`

**Endpoint:** `GET /api/v3/ticker/24hr`

Returns a list of 24hr ticker statistics for all trading pairs. No API key required.

---

## Requirements

- Android Studio Hedgehog or later (tested on Panda 2 / 2025.3.2)
- Android SDK 34
- Minimum SDK 26 (Android 8.0)
- Gradle 9.3.1
- Kotlin 2.x
- Internet permission (declared in manifest)
- No API key needed

---
