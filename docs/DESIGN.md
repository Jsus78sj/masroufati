# DESIGN: Masroufati (مصروفاتي)

## Style Direction
Calm, structured personal finance workspace using Deep Pine Emerald and warm neutral tonal surfaces with crisp tabular numbers.

## Anti-Slop Commitments
- Surfaces: Flat tonal hierarchy (`surfaceContainerLowest` to `surfaceContainerHighest`); no generic purple gradients or nested cards.
- Max one primary CTA per screen.
- Strict 4/8dp spacing grid; contrast >= 4.5:1 body text, >= 3:1 icons/borders.

## Color Roles (Light / Dark)
| Role | Light Hex | Dark Hex | Usage |
| :--- | :--- | :--- | :--- |
| primary | `#0F5C4D` | `#7AD5BC` | Main CTA, active indicators |
| onPrimary | `#FFFFFF` | `#00382C` | Content on primary |
| primaryContainer | `#D4F0E7` | `#0D4F41` | Tonal buttons, active nav pill, selected chips |
| onPrimaryContainer | `#062B23` | `#CCF2E6` | Content on primaryContainer |
| secondary | `#4A635D` | `#B1CCC4` | Supporting accents |
| tertiary | `#A8551B` | `#F0B27A` | Top-spend highlight |
| background | `#F7F8F6` | `#101413` | App canvas |
| surface | `#F7F8F6` | `#101413` | Base surface |
| surfaceVariant | `#DFE5E1` | `#3F4946` | Progress tracks, dividers |
| surfaceContainer | `#ECEFE9` | `#1B2220` | Summary hero surface, grouped lists |
| outline | `#6E7975` | `#89938F` | Input borders, hairlines |
| error | `#B3261E` | `#F2B8B5` | Validation, destructive |
| onError | `#FFFFFF` | `#601410` | Content on error |

## Typography
- Primary font (LTR & Numerals): `IBM Plex Sans` with `tnum` tabular figures.
- Arabic font (RTL): `IBM Plex Sans Arabic`, line height 1.45x to 1.55x.
- Body 16sp / 24sp line height; safe at 200% font scale.

## Spacing, Shape & Motion
- Grid: `4, 8, 12, 16, 24, 32, 48dp`.
- Radii: small `8dp`, medium `16dp`, large `28dp`, full for chips and FABs.
- Motion: 150 to 250ms, standard easing, honors system reduced-motion setting.

## Adaptive Layout
- Compact: Bottom `NavigationBar` (`اليوم`, `ملخص الشهر`, `الإعدادات`).
- Medium/Expanded: `NavigationSuiteScaffold` (Navigation Rail) + two-pane view.

## Navigation Map
`Home <-> MonthlySummary <-> Settings`
`Home (+ FAB / Row) -> AddEditExpense`
`MonthlySummary (Category tap) -> Home (filtered)`
