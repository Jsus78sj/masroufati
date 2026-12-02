# FINDINGS: Masroufati

## Architecture & Library Decisions
- [2026-12-03] Decision: Single `:app` module packaged by feature | Reason: 4 screens total (within 1–4 screen scaling rule).
- [2026-12-03] Decision: Store `amountMinorUnits: Long` instead of `Double` | Reason: Avoids floating-point rounding drift in monthly totals; `CurrencyFormatter` parses Western and Arabic-Indic numerals via `BigDecimal` to exact minor units.
- [2026-12-03] Decision: Auto-generate Gradle wrapper in `.github/workflows/android-ci.yml` when `gradlew` is absent | Reason: Mode B Phone-First cannot easily generate binary `gradle-wrapper.jar` locally.
- [2026-12-03] Decision: Enable `isCoreLibraryDesugaringEnabled = true` with `desugar_jdk_libs` | Reason: Allows `java.time.LocalDate` and `java.time.YearMonth` on `minSdk = 24` without Android Lint `NewApi` failures.
- [2026-12-03] Decision: Seed 6 default categories inside `DatabaseSeederCallback.onCreate()` in an explicit SQLite transaction | Reason: Atomic, zero `GlobalScope`, no Hilt circular dependency at database creation.
- [2026-12-03] Decision: Separate `core/model` domain classes (`@Immutable`) from `data/local/entity` Room classes | Reason: Enforces repository boundary so Compose UI never imports Room entities and maintains Compose stability.
- [2026-12-03] Decision: Use Navigation3 (`NavKey`, `rememberNavBackStack`, `NavDisplay`, `entryProvider`) inside `NavigationSuiteScaffold` | Reason: Modern state-backed back stack with adaptive bottom bar / navigation rail and single-top tab behavior.
- [2026-12-03] Decision: Add `androidx.core:core-splashscreen` + adaptive/monochrome launcher icons (`66dp` safe zone) + Detekt with Compose Rules | Reason: Completes Android 12–16+ launch polish and CI static analysis.

## Version Pins Needing Verification
Every version below is marked `# VERIFY` in `gradle/libs.versions.toml` and `.github/workflows/android-ci.yml` (Rule 7 — Version Truth). Confirm against official release tables or the first CI run:
- `gradle` (CI wrapper step): `8.13` `# VERIFY`
- `agp`: `8.10.0` `# VERIFY`
- `kotlin`: `2.1.20` `# VERIFY`
- `ksp`: `2.1.20-2.0.1` `# VERIFY`
- `desugarJdkLibs`: `2.1.5` `# VERIFY`
- `coreKtx`: `1.16.0` `# VERIFY`
- `coreSplashscreen`: `1.0.1` `# VERIFY`
- `appcompat`: `1.7.0` `# VERIFY`
- `lifecycle`: `2.9.0` `# VERIFY`
- `activityCompose`: `1.10.1` `# VERIFY`
- `composeBom`: `2025.04.01` `# VERIFY`
- `hilt`: `2.56.2` `# VERIFY`
- `hiltNavigationCompose`: `1.2.0` `# VERIFY`
- `room`: `2.7.1` `# VERIFY`
- `datastore`: `1.1.5` `# VERIFY`
- `coroutines`: `1.10.2` `# VERIFY`
- `kotlinxSerialization`: `1.8.1` `# VERIFY`
- `navigation3`: `1.0.0-alpha01` `# VERIFY`
- `detekt`: `1.23.8` `# VERIFY`
- `detektComposeRules`: `0.4.22` `# VERIFY`
- `junit`: `4.13.2` `# VERIFY`
- `truth`: `1.4.4` `# VERIFY`
- `turbine`: `1.2.0` `# VERIFY`
- GitHub Actions: `actions/checkout@v4`, `actions/setup-java@v4`, `gradle/actions/setup-gradle@v4`, `actions/upload-artifact@v4` `# VERIFY`

## Resolved Issues & Gotchas
- [2026-12-03] Caught `java.time` API 26 requirement vs `minSdk 24` early in T3/T4; resolved via `coreLibraryDesugaring`.
- [2026-12-03] Resolved T7 a11y & motion review findings: extracted `rememberReduceMotionPreference()` into `MotionAccessibility.kt`, applied it to `MonthlySummaryScreen` bar animation, added `heading()` semantics on breakdown header, replaced empty-label icon chips in `AddCategoryDialog` with localized `Role.RadioButton` icon buttons (`48dp`), and removed unused `Spacer` import in `HomeScreen.kt`.
- [2026-12-03] Caught hidden dotfiles (`.github/workflows/android-ci.yml`, `.gitignore`) dropped between sandbox runs; re-verified and packaged directly into `masroufati-final.zip`.
- [2026-12-03] Issue: CI failed at `:app:extractDebugSupportedLocales` ("No resources.properties file found") -> Root cause: `androidResources { generateLocaleConfig = true }` requires `src/main/res/resources.properties`, and it also duplicated the manual `xml/locales_config.xml` + `android:localeConfig` -> Fix: removed `generateLocaleConfig`; the manual locale config (ar, en) remains the single source. Status: fix applied, NOT YET RE-RUN on CI.
- [2026-12-02] Issue: local `assembleDebug` build failed at `:app:compileDebugKotlin` — `Unresolved reference 'edit' / 'emptyPreferences' / 'stringPreferencesKey'` in `PreferencesDataSource.kt` -> Root cause: `androidx.datastore:datastore-preferences-core-android:1.1.5` publication on Google Maven ships `classes.jar` WITHOUT `META-INF/datastore-preferences-core_release.kotlin_module`, so Kotlin 2.1.20 cannot discover the package-level functions (verified byte-identical downloads and sha1 `02b16760...` matching Google's own module metadata) -> Fix: bumped `datastore` to `1.1.7` in `gradle/libs.versions.toml` (1.1.6+ restores the missing `kotlin_module`; no source or API change). Status: fix applied, `assembleDebug` verified green locally (Gradle 8.14.2, JDK 21, AGP 8.10.0, compileSdk 36).
- [2026-12-02] Issue: Gradle daemon killed by OOM on a 4 GB sandbox during `mergeExtDexDebug`/`compileDebugKotlin` -> Fix: `gradle.properties` tuned to `-Xmx1536m -XX:MaxMetaspaceSize=512m`, `org.gradle.workers.max=2`, `kotlin.compiler.execution.strategy=in-process` (also helps low-memory CI runners; no effect on build output). Gradle wrapper now committed at 8.14.2 (proven combination), so CI's "generate wrapper if missing" step is a no-op.
- [2026-12-03] Issue: CI run #2 `:app:detekt` failed with 20 weighted issues (unit tests + lint green) -> Fix: moved `PendingHomeFilter` and `MasroufatiSpacing` to their own files (`MatchingDeclarationName`); `rememberUpdatedState` for lambda params used in `LaunchedEffect` in `HomeRoute`/`AddEditExpenseRoute` and renamed `onPendingFilterConsumed` -> `onConsumePendingFilter` (`LambdaParameterInRestartableEffect`, `ParameterNaming`); `@Suppress("CompositionLocalAllowlist")` on the single intentional `LocalMasroufatiSpacing`; split `AddEditExpenseScreen` into `DeleteExpenseDialog`, `ExpenseDatePickerDialog`, `SaveBottomBar`, `ExpenseForm` (`CyclomaticComplexMethod`); named args / `PREVIEW_YEAR` const in previews (`MagicNumber`); wrapped long lines (`MaxLineLength`). Status: core Detekt rules verified green locally with detekt-cli 1.23.8; Compose-rules findings reasoned manually, NOT YET RE-RUN on CI.
