# 🐔 PoliNaidu Traders — Android App

A native **Android (Kotlin + Jetpack Compose)** app for a poultry van business: take daily box orders from chicken shops, enter weights, calculate bills from the company rate, collect payments and track every shop's balance.
It is the mobile version of the [PoliNaidu Traders web portal](https://polinaidu-traders.netlify.app) and works on the **same Supabase database**, so the app and the website always show the same data.

---

## 📸 Screenshots

> Screens rendered with sample (made-up) shops and numbers.

| Login | Home | Chicken Shops | Shop History |
|:---:|:---:|:---:|:---:|
| <img src="screenshots/01_login.png" width="200"/> | <img src="screenshots/02_home.png" width="200"/> | <img src="screenshots/03_shops.png" width="200"/> | <img src="screenshots/04_shop_history.png" width="200"/> |

| Today's Load | Past Orders | Payments | Take Orders |
|:---:|:---:|:---:|:---:|
| <img src="screenshots/05_todays_load.png" width="200"/> | <img src="screenshots/06_past_orders.png" width="200"/> | <img src="screenshots/07_payments.png" width="200"/> | <img src="screenshots/08_take_orders.png" width="200"/> |

| Collect Payments | Add Weight & Bill |
|:---:|:---:|
| <img src="screenshots/09_collect_payments.png" width="200"/> | <img src="screenshots/10_weight_bill.png" width="200"/> |

---

## ✨ Features

### 🔐 Login
- Phone number + password login; the session is saved, so the app opens straight to Home next time.
- Logout (with confirmation) from the top bar.

### 🏠 Home
- **Market Pending Dues**, **Today's Collections** and **Today's Total Load** (boxes).
- **Today's Weighing Progress** — how many shops are weighed, with a progress bar.
- **Top Balance Shops** with a quick **Collect** button, and **Recent Payments**.
- Quick actions: **Take Order**, **Collect Payment**, **Add Shop**.

### 🏪 Chicken Shops
- Totals: balance to get, total shops, shops with no balance (tap to filter).
- Search by shop number, name, owner, phone or area; filter and sort dropdowns.
- Each shop card: call, WhatsApp account statement, Google Maps, balance (Due / Advance / Paid Full), bill and paid totals.
- Add Payment, History, Edit and Delete (delete is blocked while a balance is pending).
- Add / Edit shop with extra rate per kg and Active / Inactive status.
- Export all shops to Excel (CSV).

### 📒 Shop History
- Balance due, total bill, total paid, total boxes and kg delivered.
- **Full Account** ledger with a running balance, plus **Box Orders** and **Payments** tabs.
- Date filter, Add Payment and Send on WhatsApp.

### 📦 Today's Load
- Switch between **Today**, **Yesterday** or any date.
- **Take New Orders** for all shops at once (boxes are added to an existing order for the same date).
- Save the **Company Rate** — bills are calculated automatically for already-weighed orders.
- **Add Weight & Bill**: weight × (company rate + shop extra rate), optional special rate, **Save & Next** to move through shops quickly.
- Send the bill on WhatsApp, edit box count, delete one or many orders.

### 🧾 Past Orders
- Total boxes, not-billed-yet count and total bill value (tap to filter).
- Search, date and status filters; enter / edit bills, edit and delete orders.
- Export to Excel (CSV).

### 💰 Payments
- Total received, cash and PhonePe / Bank totals (tap to filter).
- Search, date and payment-mode filters; delete payments.
- **Collect Payments (All Shops)**: type amounts next to each shop, choose Cash / UPI / Bank, save all at once.
- Export to Excel (CSV).

### 🎨 UI
- Emerald "Khata" (cashbook) theme, mobile and tablet friendly card lists.
- **Animated floating bottom bar** — the selected tab expands into a pill with its label, the icon bounces, and screens slide between tabs.
- Badge on the Load tab for orders not weighed yet, pull-to-refresh on every screen.

---

## 🛠 Tech Stack

| Area | Library |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| Architecture | MVVM — shared `AppViewModel` + `StateFlow`, repository layer |
| Networking | Retrofit 2, OkHttp 4, kotlinx.serialization |
| Backend | Supabase (PostgREST REST API) |
| Storage | SharedPreferences (session, shop numbers / status) |
| Min / Target SDK | 24 / 36 |

---

## 📁 Project Structure

```
app/src/main/java/com/example/traders/
├── MainActivity.kt                 # Login ↔ main app switch
├── core/
│   ├── constants/                  # AppStrings, PaymentModes
│   ├── network/                    # ApiEndpoints, SupabaseApi, NetworkModule (logs every API call)
│   │   └── di/AppContainer.kt      # Simple dependency container
│   ├── session/                    # SessionManager, ShopLocalStore
│   ├── ui/components/              # Shared cards, buttons, dialogs, dropdowns, date picker
│   └── util/                       # Formatters (₹, dates), ShareUtils (call, WhatsApp, maps, CSV)
├── data/model/
│   ├── DashboardModels.kt          # API response models (DTOs)
│   ├── DomainModels.kt             # Shop, Order, Payment, AppData
│   └── respository/                # AppRepository (all reads/writes), AuthRepository
├── feature/
│   ├── auth/                       # LoginScreen + Home dashboard
│   ├── main/                       # MainScreen, AnimatedBottomBar, AppViewModel
│   ├── shops/                      # Shops list, shop form, shop history
│   ├── orders/                     # Today's Load, Past Orders, order dialogs
│   └── payments/                   # Payments list, payment dialogs
└── ui/theme/                       # AppColors, theme, typography
```

---

## 🚀 Getting Started

1. **Clone**
   ```bash
   git clone https://github.com/sushma-star/traders.git
   ```
2. **Open** the project in Android Studio.
3. **Add Supabase keys** to `local.properties` in the project root (this file is git-ignored):
   ```properties
   sdk.dir=/path/to/Android/sdk
   SUPABASE_URL=https://<your-project>.supabase.co/
   SUPABASE_ANON_KEY=<your-anon-or-publishable-key>
   ```
4. **Sync Gradle** and **Run** on an emulator or phone.
5. Log in with a phone number and password from the allowed users list in `AuthRepository`.

### Supabase tables used

| Table | Columns |
|---|---|
| `delivery_points` | `id`, `name`, `owner`, `phone`, `location`, `extra_rate`, `created_at` (optional: `shop_number`, `is_active`) |
| `orders` | `id`, `order_date`, `point_name`, `boxes`, `weight`, `rate`, `total_bill`, `created_at` |
| `transactions` | `id`, `tx_date`, `point_name`, `amount`, `mode`, `created_at` |
| `daily_rates` | `id`, `rate_date` (unique), `rate`, `created_at` |

> If `shop_number` / `is_active` columns are not present, the app keeps shop numbers and Active/Inactive status on the phone (the web portal does the same in the browser).

---

## 📄 License

Private project for PoliNaidu Traders.
