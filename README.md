# MoneyMate — Free Open-Source Multi-Currency Expense Tracker for Android

[![GitHub Release](https://img.shields.io/github/v/release/helloUzairK/MoneyMate?style=flat-square&color=4F46E5)](https://github.com/helloUzairK/MoneyMate/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-10B981?style=flat-square)](LICENSE)
[![Platform: Android](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/helloUzairK/MoneyMate/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?style=flat-square)](https://developer.android.com/jetpack/compose)
[![Offline First](https://img.shields.io/badge/Privacy-100%25%20Offline--First-0F172A?style=flat-square)](#privacy--security)

**MoneyMate** is a free, open-source, **offline-first personal finance and expense tracker app for Android** built with **Kotlin, Jetpack Compose, Material 3, and Room**. Track cash, bank accounts, e-wallets, and credit cards across **36+ world currencies**, plan upcoming bills and expected income, visualize spending with interactive charts, and protect your data with a 4-digit PIN and fingerprint/face unlock—with **zero ads, zero trackers, and no cloud account required**.

---

## Download MoneyMate APK

- **Latest Release (`v1.0.0`):** [Download MoneyMate-v1.0.0.apk](https://github.com/helloUzairK/MoneyMate/releases/latest)
- Works on **Android 7.0 (API 24) and higher** (tested on Android 14/15).
- Also compatible with **Obtainium** for automatic GitHub release updates.

---

## Why MoneyMate?

Most personal finance apps require cloud sign-ups, show ads, lock multi-currency support behind subscriptions, or mix future bills into your current cash balance. **MoneyMate** is designed to be simple, fast, and private:

| Feature | MoneyMate | Typical Finance Apps |
| :--- | :--- | :--- |
| **Price & Ads** | 100% Free, Open Source (MIT), No Ads | Freemium / Subscriptions / Ads |
| **Privacy** | 100% Offline-First (Room SQLite on device) | Cloud sync & data harvesting |
| **Multi-Currency** | 36+ currencies (0, 2 & 3 decimals) + custom FX | Often single-currency or paid |
| **Real vs. Planned** | Separates Real Balance from Estimated Balance | Mixes or ignores future bills |
| **Security** | 4-Digit PIN + Biometric (Fingerprint/Face) | Often requires online account |

---

## Key Features

### Multi-Currency Worldwide Support
- Track accounts in **36+ world currencies** including `USD`, `EUR`, `GBP`, `PKR`, `NGN`, `INR`, `AED`, `SAR`, `CAD`, `AUD`, `JPY`, `CNY`, `KWD`, `BHD`, and more.
- Proper formatting and parsing for **0-decimal** (`JPY`, `KRW`, `VND`), **2-decimal** (`USD`, `EUR`, `PKR`, `NGN`), and **3-decimal** (`KWD`, `BHD`, `OMR`) currencies.
- Built-in **offline exchange rate table** (editable per currency) for automatic net-worth conversion and **cross-currency transfers**.

### Real Balance vs. Future Planned Entries & Reminders
- Log **past transactions** at their exact historical date & time, **real-time** expenses/income/transfers, or **future/planned** entries (upcoming rent, utility bills, expected salary).
- **Real Balance** only counts completed transactions, while **Planned (+Income / −Expense)** and **Estimated Balance** appear clearly on your dashboard.
- Optional **local notification reminders** alert you at the scheduled date and time.

### Interactive Charts & Insights
- **Interactive Category Donut Chart:** Tap any slice to inspect exact category totals and percentages.
- **Spending Trend Line Chart:** Smooth area-line visualization of spending across your selected period.
- **6-Period Cash Flow Bar Chart:** Compare Income vs. Expense across **Week**, **Month**, or **Year** views, plus savings rate and currency holdings breakdown.

### Budgets, Savings Goals & Repeating Bills
- **Monthly Budgets:** Set overall or per-category monthly spending limits with green/amber/red progress indicators.
- **Savings Goals:** Track targets (Emergency Fund, Travel, Home, etc.) with quick fund additions.
- **Repeating Entries:** Automate Daily, Weekly, Monthly, or Yearly bills and salary entries.

### Fast Entry, Privacy & Backups
- **Built-in Calculator Keypad (`+ − × ÷ =`):** Calculate totals directly inside the amount box.
- **Inline Category Editing:** Add or rename categories with custom Material vector icons and colors while logging a transaction.
- **One-Tap Balance Masking:** Hide or show amounts directly on the Balance card.
- **Data Portability:** Export **CSV** spreadsheets or full **JSON** backups (with one-tap restore).

---

## Tech Stack & Architecture

- **Language:** Kotlin `2.0.21`
- **UI Framework:** Jetpack Compose (BOM `2024.12.01`), Material 3, Material Icons Extended, custom Compose `Canvas` charts
- **Local Database:** Room `2.6.1` with schema versioning & SQLite migrations (`AppDatabase`)
- **Navigation:** Navigation Compose `2.8.5`
- **Security:** `androidx.biometric.BiometricPrompt` + SHA-256 salted PIN verification
- **Notifications:** `AlarmManager` + `BroadcastReceiver` (`POST_NOTIFICATIONS` on Android 13+)
- **Architecture:** Clean single-module MVVM (`domain` → `data` → `ui`)

---

## Build From Source

```bash
git clone https://github.com/helloUzairK/MoneyMate.git
cd MoneyMate
```

1. Open the project in **Android Studio** (JDK 17, Android SDK 35), or configure `sdk.dir` in `local.properties`.
2. Build the debug APK or run unit tests:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```

---

## Frequently Asked Questions (FAQ)

### Is MoneyMate completely free and open source?
Yes. MoneyMate is licensed under the **MIT License** with no ads, no in-app purchases, and no subscriptions.

### Does MoneyMate upload my financial data to any server?
No. MoneyMate is **100% offline-first**. All accounts, transactions, budgets, goals, and FX rates are stored locally on your Android device using Room (SQLite).

### Can I track multiple currencies in one app?
Yes. Each account can use a different currency (for example, a USD bank account, a EUR card, and a PKR/NGN cash wallet). MoneyMate converts totals to your main display currency using customizable offline exchange rates.

### How do Future/Planned transactions work?
When you mark an expense or expected income as **Planned**, it does not change your **Real Balance** until you mark it as Paid/Received. Instead, MoneyMate shows your upcoming total and **Estimated Balance** separately and can notify you at the scheduled time.

---

## Contributing & License

Contributions, bug reports, and feature ideas are welcome! Feel free to open an [Issue](https://github.com/helloUzairK/MoneyMate/issues) or submit a Pull Request.

Distributed under the **MIT License**. See [LICENSE](LICENSE) for more information.
