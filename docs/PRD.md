# PRD: Masroufati (مصروفاتي)

## Goal
Log daily expenses in seconds and track monthly totals by category offline for Arabic-first (with English support) Android users.

## Assumptions
- Platform: Android phone (`minSdk 24`, `targetSdk 36` — verify against current Play requirement before release), Kotlin + Jetpack Compose + Material 3.
- Form factors: Phone primary + responsive tablet/foldable support via `WindowSizeClass`.
- Localization / RTL: Arabic (RTL) primary + English (LTR) switchable via Per-App Language / DataStore.
- Offline behavior: Local-only Room database (source of truth) + DataStore Preferences.
- Sync / conflict policy: N/A (100% offline, no cloud sync in MVP).
- Execution mode: Mode B: Phone-First CI (GitHub Actions builds Debug APK and runs lint/unit tests).
- Default currency: Configurable in Settings (default `SAR`, switchable to `YER`, `USD`, or custom).

## MVP Features (3 to 6)
1. **Quick Expense Entry:** Fast amount entry, one-tap category chips, optional note, and date selection (defaults to today).
2. **Daily & Recent Feed:** Grouped expense list by day with current-month running total header, edit/delete with undo snackbar.
3. **Monthly Summary & Category Breakdown:** Month switcher, total monthly spend (tabular numerals), proportional category bars with totals and percentages, and tap-to-filter.
4. **Offline Search & Filter:** Instant filtering by category or note text using `flatMapLatest`.
5. **Bilingual & Theme Settings:** Arabic (RTL) / English (LTR), Light / Dark / System theme, currency selector, and custom categories.

## Later (Post-MVP)
- Monthly budget limits with threshold warnings.
- CSV / PDF local export via Storage Access Framework.
- Recurring expenses and home-screen quick-add widget.

## Screens
| Screen | Purpose | Primary Action |
| :--- | :--- | :--- |
| `Home` (اليوم) | Monthly total banner + grouped daily expenses + quick category filter | `+` FAB to add expense |
| `AddEditExpense` (إضافة/تعديل) | Fast amount input, category selector, date & note | Save expense (`حفظ`) |
| `MonthlySummary` (ملخص الشهر) | Monthly total, month navigation, category breakdown & percentages | Switch month / inspect category |
| `Settings` (الإعدادات) | Currency, language (AR/EN), theme, manage categories | Update preference |

## Data Model & Storage
- Entities:
  - `ExpenseEntity(id, amountMinorUnits: Long, categoryId: Long, note: String?, dateEpochDay: Long, createdAtMillis: Long)`
  - `CategoryEntity(id, nameAr, nameEn, iconKey, colorTokenKey, isDefault)`
- Storage: Room + DataStore Preferences (`currencyCode`, `themeMode`, `appLanguage`).

## Permissions
- None (100% offline local operation).

## Non-Goals
- No accounts, cloud sync, bank linking, ads, or analytics SDKs.

## Success Criteria
- Every MVP journey works across Loading, Content, Empty, Error, Dark Mode, Arabic RTL, English LTR, and 200% font scale.
- Clean build, Android Lint, and unit tests pass via GitHub Actions CI.
