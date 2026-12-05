# MoneyMate

A clean, modern, offline-first personal finance & multi-currency expense tracker for Android, built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room**.

> **100% Private & Offline-First:** Your financial data stays on your device. No accounts, no cloud tracking, no ads.

---

## Features

- **Multi-Currency Worldwide Support (36+ Currencies)**
  - Supports 0-, 2-, and 3-decimal currencies (`USD`, `EUR`, `GBP`, `PKR`, `NGN`, `INR`, `AED`, `JPY`, `KWD`, and more).
  - Offline FX rate table (customizable per currency) with automatic net-worth conversion and cross-currency transfers.
- **Smart Balance & Planned Transactions**
  - Log **past** transactions at their exact date & time, **current** expenses/income/transfers, or **future/planned** entries (upcoming rent, bills, expected salary).
  - Real Balance stays separated from Planned entries, with **Estimated Balance** shown right on the Home card.
  - Optional local **scheduled reminders** for upcoming payments and income.
- **Visual Insights & Interactive Charts**
  - Interactive category **Donut Chart** (tap any slice to inspect), **Spending Trend** line chart, and **6-Period Cash Flow** bar chart across Week / Month / Year views.
- **Plan & Goals Hub**
  - Monthly overall & per-category **Budgets** with color-coded progress bars.
  - **Savings Goals** with quick fund tracking.
  - **Repeating Rules** (Daily, Weekly, Monthly, Yearly) for automated bills and salary.
- **Built-in Calculator & Editable Categories**
  - Quick `+ − × ÷ =` keypad inside the amount input.
  - Add or rename categories with custom Material vector icons and colors right while logging a transaction.
- **Security, Privacy & Data Portability**
  - 4-digit **PIN** + optional **Fingerprint / Face** biometric unlock.
  - One-tap **Hide/Show Balances** toggle on the Balance card.
  - Export **CSV** spreadsheets and full **JSON** backups (with restore).
  - **Light**, **Dark**, and **Auto** themes (defaults to Light).

---

## Tech Stack

- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose (BOM 2024.12.01), Material 3, Material Icons Extended, custom Canvas charts
- **Persistence:** Room 2.6.1 (with schema export & migrations) + SharedPreferences
- **Navigation:** Navigation Compose 2.8.5
- **Security:** AndroidX Biometric (`BiometricPrompt`) + SHA-256 salted PIN hash
- **Min SDK:** 24 (Android 7.0) · **Target / Compile SDK:** 35

---

## Building from Source

1. Clone the repository:
   ```bash
   git clone https://github.com/helloUzairK/MoneyMate.git
   cd MoneyMate
   ```
2. Open in **Android Studio** (or set `sdk.dir` in `local.properties`) and run:
   ```bash
   ./gradlew assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```

---

## License

Licensed under the [MIT License](LICENSE).
