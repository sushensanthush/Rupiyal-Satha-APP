<div align="center">

<img src="app/src/main/res/drawable/splash_logo.png" alt="Rupiyal Satha Logo" width="180" />
<br/>
<img src="app/src/main/res/drawable/ic_rupiyal_satha_icon.png" alt="Rupiyal Satha App Icon" width="64" />

# Rupiyal Satha (රුපියල් සත)

**A 100% local, privacy-first personal finance, multi-currency expense, budget, and savings tracker built with Kotlin & Jetpack Compose.**

*Est. 2026 • Version 1.0 • Built for Sri Lanka & Global Users*

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Room SQLite](https://img.shields.io/badge/Room-SQLite%20v2-0E9F6E)](https://developer.android.com/training/data-storage/room)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-102A43)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-102A43)](https://developer.android.com/about/versions)
[![Privacy](https://img.shields.io/badge/Storage-100%25%20On--Device-065F46)](#privacy--local-first-design)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [UI Previews & Screenshots](#ui-previews--screenshots)
- [System Architecture](#system-architecture)
- [Database Schema (Room v2)](#database-schema-room-v2)
- [Multi-Currency Conversion Flow](#multi-currency-conversion-flow)
- [Supported Languages & Currencies](#supported-languages--currencies)
- [Project Structure](#project-structure)
- [Tech Stack & Permissions](#tech-stack--permissions)
- [Build & Run](#build--run)
- [User Guide Summary](#user-guide-summary)

---

## Overview

**Rupiyal Satha** is a personal money manager designed specifically for Sri Lankan and international users who want full control over their daily, monthly, and yearly finances without creating cloud accounts or sending private ledger data to external servers.

Every transaction, budget, recurring bill, custom category, and savings goal stays stored locally inside an encrypted-at-rest device sandbox (Room SQLite + DataStore Preferences), while supporting instant conversion across **10 currencies** and real-time UI switching across **9 languages** (including full **Right-to-Left** support for Arabic).

---

## Key Features

- **Daily, Monthly & Yearly Horizons**: Step smoothly across days, months, or years on Home, Ledger, and Analytics with animated net balance, income/expense totals, and savings rate metrics.
- **Multi-Currency with Live FX & Offline Cache**: Record transactions in `LKR`, `EUR`, `USD`, `GBP`, `AUD`, `CAD`, `INR`, `SGD`, `AED`, or `JPY`. Live public rates sync from ExchangeRate-API when online, automatically fall back to cached/built-in rates offline, and support custom manual exchange rates.
- **9-Language Instant Switching + Bundled Typography**: Switch live between **English, Sinhala, Tamil, French, German, Spanish, Italian, Arabic (RTL), and Japanese** using locally bundled Google Fonts (`Playfair Display`, `Plus Jakarta Sans`, `Noto Sans Sinhala/Tamil/Arabic/JP`).
- **Custom Categories & Sri Lankan Payment Methods**: Built-in `Utility & Bills`, `Food & Dining`, `Groceries`, `Transport & Fuel`, `Housing & Rent`, `Remittance`, plus user-defined custom categories and `Cash`, `Bank Card`, `LankaQR / Digital`, and `Bank Transfer` payment tags.
- **Interactive Analytics & Localized Insights**: Category breakdown Donut Chart, Cashflow Trend bar charts, daily average spend KPI, and localized financial insights.
- **Budgets, Recurring Bills & Save-Up Goals**:
  - Monthly overall & per-category budgets with **80% warning** and **100%+ exceeded** status alerts.
  - Recurring bills & income (Weekly / Monthly / Yearly) with one-tap **Log Now** prompts when due.
  - **Save Up Goals** with progress tracking, deposits, goal-reached badges, and scheduled **Daily 8:00 PM Notification Reminders** (`AlarmManager` + `POST_NOTIFICATIONS` runtime flow).
- **Portable CSV & JSON Backups**: Export Excel/Google Sheets-ready `.csv` spreadsheets or full `.json` backups (schema v2) and restore via Android's zero-permission Storage Access Framework (SAF).
- **Clean Light-Default Banking Theme**: Deep Banking Navy, Mint Green, and Crisp Slate (`Light` default, plus `Dark` and `System` modes) with adaptive edge-to-edge system bars and floating pill navigation (`NavigationRail` on tablets/foldables >= `700dp`).

---

## UI Previews & Screenshots

> The vector previews below reflect the exact Material 3 Deep Banking Navy, Mint Green & White Light theme layouts implemented in `com.example.ui.screens`.

| Home Dashboard | Analytics & Charts | Plan • Save Up & Reminders | Add Entry Sheet (`FlowRow`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/screen_home.svg" alt="Home Dashboard Preview" width="210"/> | <img src="docs/screenshots/screen_analytics.svg" alt="Analytics Preview" width="210"/> | <img src="docs/screenshots/screen_save_up.svg" alt="Save Up Goals Preview" width="210"/> | <img src="docs/screenshots/screen_add_entry.svg" alt="Add Entry Bottom Sheet Preview" width="210"/> |
| Net balance hero card, savings rate, recent activity & floating pill bar | Interactive donut chart, cashflow bars & localized spending insights | Daily notification reminders toggle & Save-Up goal progress cards | Non-blocking `FlowRow` currency, category (`+ Add Category`) & payment chips |

---

## System Architecture

Rupiyal Satha follows unidirectional data flow (**MVVM + Repository pattern**) powered by Kotlin Coroutines, `StateFlow`, Jetpack Compose, Room, and DataStore.

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose + Material 3)"]
        MA["MainActivity\n(Edge-to-Edge, RTL, SAF Launchers)"]
        Screens["Screens\nHome • Ledger • Analytics • Plan • Settings • Guide"]
        Sheet["TransactionEditorSheet & PlanDialogs\n(FlowRow Pickers, Permission Launcher)"]
        I18N["9-Language Engine\n(LocalAppStrings + Bundled Noto/Jakarta Fonts)"]
    end

    subgraph VM["State Layer"]
        FVM["FinanceViewModel\n(combine 9 reactive Flows -> FinanceUiState)"]
    end

    subgraph Repo["Repository & Domain Layer"]
        FR["FinanceRepository"]
        Cat["CategoryCatalog & SupportedCurrencies\n(LKR Normalization + Display Formatting)"]
        Bak["BackupSerializer (Moshi JSON v2 + CSV)"]
    end

    subgraph Data["Local Storage & System Services"]
        DB[("Room SQLite\nrupiyal_satha_local.db (v2)")]
        DS[("DataStore Preferences\nrupiyal_satha_prefs")]
        FX["Retrofit + OkHttp\nopen.er-api.com/v6/latest/LKR"]
        NOTIF["ReminderScheduler\nAlarmManager + NotificationCompat"]
    end

    MA --> Screens
    MA --> Sheet
    Screens --> FVM
    Sheet --> FVM
    I18N -.-> Screens
    FVM --> FR
    FVM --> Cat
    FR --> DB
    FR --> DS
    FR --> FX
    FR --> Bak
    FVM --> NOTIF
```

---

## Database Schema (Room v2)

All financial data is stored on-device in `RupiyalSathaDatabase` (`version = 2`, with non-destructive `MIGRATION_1_2` upgrading from `v1` without data loss).

```mermaid
erDiagram
    TRANSACTIONS {
        long id PK
        string title
        double amountOriginal
        string currencyCode
        double amountInLkr
        string type "EXPENSE | INCOME"
        string categoryId
        string paymentMethod
        string note
        long timestampMillis
    }

    BUDGETS {
        string categoryId PK "ALL or category ID"
        double limitAmountOriginal
        string currencyCode
        double limitInLkr
    }

    RECURRING_RULES {
        long id PK
        string title
        double amountOriginal
        string currencyCode
        double amountInLkr
        string type
        string categoryId
        string paymentMethod
        string frequency "WEEKLY | MONTHLY | YEARLY"
        long nextDueMillis
        boolean isActive
        string note
    }

    EXCHANGE_RATES {
        string currencyCode PK
        double lkrPerUnit
        long updatedAtMillis
        boolean isLive
    }

    CUSTOM_CATEGORIES {
        string id PK
        string name
        string type "EXPENSE | INCOME"
        long colorHex
    }

    SAVINGS_GOALS {
        long id PK
        string title
        double targetAmountOriginal
        double savedAmountOriginal
        string currencyCode
        double targetInLkr
        double savedInLkr
        long deadlineMillis "nullable"
        boolean reminderEnabled
        string note
        long createdAtMillis
    }

    CUSTOM_CATEGORIES ||--o{ TRANSACTIONS : "categorizes"
    EXCHANGE_RATES ||--o{ TRANSACTIONS : "normalizes to LKR"
    CUSTOM_CATEGORIES ||--o{ BUDGETS : "caps monthly spend"
    CUSTOM_CATEGORIES ||--o{ RECURRING_RULES : "templates"
```

---

## Multi-Currency Conversion Flow

Every entry retains its **original receipt currency and amount** alongside a normalized **`amountInLkr`** baseline so switching the active display currency converts the entire ledger immediately.

```mermaid
sequenceDiagram
    actor User
    participant UI as Compose UI
    participant VM as FinanceViewModel
    participant Repo as FinanceRepository
    participant API as ExchangeRate-API
    participant Room as Room SQLite

    Note over VM,API: Auto-sync on launch if enabled & stale (>12h)
    VM->>Repo: syncLiveExchangeRates()
    alt Online
        Repo->>API: GET /v6/latest/LKR
        API-->>Repo: 1 LKR -> foreign rates
        Repo->>Room: Invert & upsert lkrPerUnit (isLive = true)
    else Offline
        Repo-->>VM: Keep cached Room rates / built-in defaults
    end

    User->>UI: Enter 25.00 EUR expense
    UI->>VM: saveTransaction(25.00, "EUR", ...)
    VM->>VM: convertToLkr(25.00, "EUR", ratesMap)
    VM->>Repo: addOrUpdateTransaction(TransactionEntity)
    Repo->>Room: INSERT transaction (amountOriginal=25.0, amountInLkr=7875.0)
    Room-->>UI: Emit updated StateFlow -> renders in active display currency
```

---

## Supported Languages & Currencies

### 9 Built-in Languages

| Code | Language | Script / Direction | Bundled Font |
| :--- | :--- | :--- | :--- |
| `EN` | English (Default) | Latin / LTR | Plus Jakarta Sans & Playfair Display |
| `සිං` | සිංහල (Sinhala) | Sinhala / LTR | Noto Sans Sinhala |
| `த` | தமிழ் (Tamil) | Tamil / LTR | Noto Sans Tamil |
| `FR` | Français (French) | Latin / LTR | Plus Jakarta Sans |
| `DE` | Deutsch (German) | Latin / LTR | Plus Jakarta Sans |
| `ES` | Español (Spanish) | Latin / LTR | Plus Jakarta Sans |
| `IT` | Italiano (Italian) | Latin / LTR | Plus Jakarta Sans |
| `AR` | العربية (Arabic) | Arabic / **RTL** | Noto Sans Arabic |
| `JA` | 日本語 (Japanese) | CJK / LTR | Noto Sans JP |

### 10 Supported Currencies

`LKR` (Sri Lankan Rupee — base) • `EUR` (Euro) • `USD` (US Dollar) • `GBP` (British Pound) • `AUD` (Australian Dollar) • `CAD` (Canadian Dollar) • `INR` (Indian Rupee) • `SGD` (Singapore Dollar) • `AED` (UAE Dirham) • `JPY` (Japanese Yen)

---

## Project Structure

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/
│   │   ├── MainActivity.kt                  # App root, adaptive nav, SAF export/import, edge-to-edge
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── BackupSerializer.kt      # Moshi JSON (v2) & CSV serializer
│   │   │   │   ├── FinanceEntities.kt       # 6 Room entities
│   │   │   │   ├── RupiyalSathaDatabase.kt  # Room DB v2 + DAOs + MIGRATION_1_2
│   │   │   │   └── UserPreferencesRepository.kt
│   │   │   ├── model/
│   │   │   │   ├── CategoryCatalog.kt       # Built-in + custom category resolver
│   │   │   │   └── FinanceModels.kt         # Currencies, languages, enums, formatters
│   │   │   ├── remote/
│   │   │   │   └── ExchangeRateApi.kt       # Retrofit client for open.er-api.com
│   │   │   └── repository/
│   │   │       └── FinanceRepository.kt     # Single source of truth
│   │   ├── notifications/
│   │   │   └── ReminderScheduler.kt         # Daily AlarmManager & NotificationCompat
│   │   └── ui/
│   │       ├── FinanceViewModel.kt          # Combined StateFlow & business logic
│   │       ├── components/
│   │       │   └── FinanceComponents.kt     # Top bar, FloatingPillBottomBar, pickers
│   │       ├── i18n/
│   │       │   ├── AppStrings.kt            # English, Sinhala, Tamil
│   │       │   ├── EuropeanLanguageStrings.kt # French, German, Spanish, Italian
│   │       │   └── GlobalLanguageStrings.kt # Arabic (RTL), Japanese
│   │       ├── screens/
│   │       │   ├── AnalyticsScreen.kt
│   │       │   ├── DashboardScreen.kt
│   │       │   ├── GuideScreen.kt
│   │       │   ├── LedgerScreen.kt
│   │       │   ├── PlanDialogs.kt
│   │       │   ├── PlanScreen.kt
│   │       │   ├── SettingsScreen.kt
│   │       │   ├── SplashScreen.kt
│   │       │   └── TransactionEditorSheet.kt
│   │       └── theme/
│   │           ├── Color.kt
│   │           ├── Theme.kt
│   │           └── Type.kt
│   └── res/
│       ├── drawable/                        # Adaptive icon foreground/background & splash_logo
│       ├── font/                            # Local Google Font TTFs
│       ├── mipmap-*/                        # Launcher PNGs across all densities
│       └── values/                          # strings.xml, colors.xml, themes.xml
└── test/java/com/example/
    └── FinanceLogicUnitTest.kt              # Currency, Backup v2, Category & i18n unit tests
```

---

## Tech Stack & Permissions

| Layer | Technology / Library |
| :--- | :--- |
| **UI & Navigation** | Jetpack Compose (BOM `2024.09.00`), Material 3, Adaptive `NavigationRail` / `FloatingPillBottomBar` |
| **Architecture & State** | MVVM, `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, Kotlin Coroutines |
| **Local Persistence** | Room (`2.7.0` with KSP), Preferences DataStore (`1.1.7`) |
| **Networking & JSON** | Retrofit (`2.12.0`), OkHttp (`4.10.0`), Moshi (`1.15.2` with KSP codegen) |
| **Notifications** | `AlarmManager.setInexactRepeating` + `NotificationCompat` |
| **Declared Permissions** | `INTERNET`, `ACCESS_NETWORK_STATE` (FX lookup only), `POST_NOTIFICATIONS` (runtime prompt on Android 13+) |

### Privacy & Local-First Design

- No user accounts, analytics trackers, ads, or external user-data servers.
- Zero broad storage permissions (`READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`); CSV & JSON backup files are written/read exclusively through Android's **Storage Access Framework**.

---

## Build & Run

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd <repo-folder>
   ```
2. **Open in Android Studio** (Android Gradle Plugin `9.1.1`, Compile/Target SDK `36`, JDK `11`+) or build via CLI:
   ```bash
   ./gradlew assembleDebug
   ```
3. **Run unit tests**:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
   *(In environments where the Gradle wrapper is omitted, run `gradle assembleDebug` and `gradle :app:testDebugUnitTest` directly.)*

---

## User Guide Summary

1. **Log Entries**: Tap the green **`+`** button anywhere, pick Expense or Income, select currency, category (or tap **`+ Add Category`**), and payment method.
2. **Switch Views & Currencies**: Use the **Daily / Monthly / Yearly** selector to review cashflow, and tap the **Currency Pill** (`LKR`, `EUR`, etc.) in the top bar to convert all figures instantly.
3. **Save Up & Stay Notified**: Open **Plan → Save Up**, create a goal, tap **`+ Add Savings`** as you deposit funds, and toggle **Daily Reminders** for an 8:00 PM check-in notification.
4. **Back Up Safely**: Open **Settings (⚙️)** to export a **CSV Spreadsheet** or a full **JSON Backup**, and restore anytime.
