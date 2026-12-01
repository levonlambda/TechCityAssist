# Plan: Compact Mode for Phone List Cards

- **Spec:** `_specs/compact-mode-phone-list.md`
- **Branch:** `feature/compare-with-phased-out-phones` (shared, per owner)
- **Status:** Implemented. See Step 6 for what was verified and where.
- **Created:** 2026-11-30

## Approach Summary

Compact Mode is a single boolean that flows from a persisted preference, through the activity's kebab menu, into the one layout object every card already receives. Three things hang off it:

1. **Persistence.** A tiny `ViewModePrefs` object wraps its own `SharedPreferences` file, following the pattern `LocationManager` uses for the store location. The activity reads it once when the menu state is created and writes it on every toggle. It lives in a separate preferences file from sync state, so the sync clear on sign-out does not touch it (spec decision 2).

2. **Menu and plumbing.** The kebab menu's *View Mode* section gets a second `DropdownMenuItem`, a copy of the *Merge Variants* row with the label "Compact Mode". The activity passes the value to `PhoneListScreen`, which already computes a `CardLayoutConfig` once per screen size and hands it to every card. The config gains a `hideImageColumn` flag and is recomputed when the setting changes. Because the image column was baked into the config's width estimate (140 dp column plus 8 dp padding), the estimate stops subtracting it in Compact Mode, so the chip and price font scaling sees the real available width.

   **Phone-width fixes (2026-11-30, after the owner's test on a handset).** Two things broke at roughly 411 dp wide: the price wrapped onto three lines beside the chips, and the taller rows pushed later variant rows below the fixed card height where they were clipped. Both fixes are gated on `hideImageColumn` so the non-compact layout is byte-for-byte unchanged:
   - *Card height.* The fixed height becomes a minimum (`heightIn(min)` plus `height(IntrinsicSize.Min)`), so on tablets the cards are exactly as tall as before, and on a phone they grow only as much as their content needs. Intrinsic measurement is safe here because the pager, which does not support it, is not composed in Compact Mode.
   - *Price.* In the merged card's variant rows and in the single card's bottom row, the price sits in a weighted box at the end of the row and uses the existing `AutoSizeTextDetail` composable to shrink to one line.
   - *Chips.* A second handset test (360 dp wide) still left only ~30 dp for the price, so in Compact Mode the chips read "4GB" and "64GB" without the "RAM"/"Storage" words, and the merged card's fixed chip widths drop from 90/110 dp to 60/76 dp. Rows stay aligned because the widths are still fixed. Outside Compact Mode the labels and widths are the originals.

3. **Cards.** Both `PhoneCard` and `MergedPhoneCard` already have a single "right side" `Column` holding the pager, colour name and dots. That column is wrapped in `if (!layoutConfig.hideImageColumn)`. The left column already uses `weight(1f)`, so it fills the card with no further change. The spec grid keeps its existing vertical/horizontal rule (below 800 dp it stays vertical), which the spec explicitly allows; the extra width goes to each of the four columns, which is what fixes the truncation.

   Two details follow from hiding the pager, because the pager was the only way to pick a colour:
   - **Colour handed to the detail screen.** The card's tap handler reads the pager's current page. In Compact Mode it uses the model's first colour instead (spec FR 10).
   - **Merged-card availability bar.** Today each variant row's bar shows stock *for the colour currently on the pager*. With no pager there is no current colour, so a bar tied to the first colour would read "none" for a variant that is in stock in another colour, which defeats the stated purpose of Compact Mode (checking availability and price). In Compact Mode the bar therefore shows availability across **all** of the variant's colours (union of their locations), with a neutral dark fill instead of a colour swatch. The two-tone "elsewhere" rendering is unchanged. Outside Compact Mode nothing changes.

**Spec edge cases, mapped:**

| Edge case | Handling |
|---|---|
| Model with no image | Whole column hidden, so no "No Image" placeholder. |
| One or many colours | Name and dots hidden with the column. |
| Marked card when toggled | Mark is keyed on phone identity, not layout; survives recomposition. |
| Merge Variants on + Compact on | Variant rows render full width; bar shows all-colour availability. |
| Very narrow screens | Existing `< 800 dp` vertical spec rule still applies; not forced horizontal. |
| Rotation | Config is recomputed from `screenWidthDp` and the flag on every configuration change. |
| Return from detail/comparison | Activity state retained, as with Merge Variants. |
| Restart | Value read from preferences when the activity's state is created. |
| Sign out | Preferences file is separate from sync and location prefs; untouched. |

## Implementation Steps

### Step 1 — Preference holder

New file: `app/src/main/java/com/techcity/techcityassist/Viewmodeprefs.kt`

- `object ViewModePrefs` with `isCompactMode(context)` and `setCompactMode(context, enabled)` over a private `SharedPreferences` file `view_mode_prefs`.

### Step 2 — Layout config flag

File: `Phonelistactivity.kt`

- `CardLayoutConfig` gains `hideImageColumn: Boolean = false`.
- In `PhoneListScreen`, `cardLayoutConfig` is remembered on `(screenWidthDp, tabletTier, useCompactMode)`; the image column width is excluded from `estimatedContentWidth` when compact; the flag is set.

### Step 3 — Menu and state

File: `Phonelistactivity.kt`

- `useCompactMode` state in the activity composable, initialised from `ViewModePrefs`.
- New "Compact Mode" `DropdownMenuItem` under "Merge Variants", same checkbox colours; toggle writes the preference.
- `PhoneListScreen` gains `useCompactMode: Boolean = false` and receives it.

### Step 4 — Single card

File: `Phonelistactivity.kt`, `PhoneCard`

- Right-side column wrapped in `if (!layoutConfig.hideImageColumn)`.
- Tap handler passes the first colour when compact.

### Step 5 — Merged card

File: `Mergedphonecard.kt`, `MergedPhoneCard`

- Current colour index forced to 0 when compact (drives the tap colour).
- Availability per variant computed across all colours when compact; neutral fill.
- Right-side column wrapped in `if (!layoutConfig.hideImageColumn)`.

### Step 6 — Build and verification

```
.\gradlew.bat :app:assembleDebug
```

On the Medium Phone emulator and the Pixel Tablet / Galaxy Tab S8:

1. Menu shows "Compact Mode" under "Merge Variants", unchecked on first run.
2. Check it: images, colour names, dots and "No Image" placeholders disappear from every card; specs are readable on the phone.
3. Both Merge Variants states with Compact on and off.
4. Tap, long press, two-card compare, extended hold still work with Compact on.
5. Kill and relaunch the app: Compact Mode is still on.
6. Uncheck: cards return to today's appearance.
7. Rotate with Compact on.

Verified 2026-11-30 on the Galaxy Tab S8 emulator: items 1 to 6 (both Merge Variants states, tap, long press, extended hold, and persistence across a force-stop and relaunch). The owner's handset test the same day found the wrapped price and clipped variant rows; the phone-width fixes above compile but are verified by the owner on hardware, along with item 7 (rotation).
