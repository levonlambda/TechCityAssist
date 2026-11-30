# Plan: Compare With Phased-Out Phones

- **Spec:** `_specs/compare-with-phased-out-phones.md`
- **Branch:** `feature/compare-with-phased-out-phones`
- **Status:** Implemented. Compiles; Step 7 items 1-6 and 9 verified on the Pixel Tablet emulator (2026-11-27, revisions re-verified 2026-11-30); items 7-8 (offline retry, second tablet tier) pending owner verification on hardware.
- **Revised:** 2026-11-30. Badge removed from the comparison screen, price placeholder restyled, model filter field added to the dialog.
- **Created:** 2026-11-27

## Approach Summary

The feature has four parts, and each maps onto something the app already does:

1. **A three-stage press on a card.** Compose's `combinedClickable` only knows tap and one long press, so the cards get a small custom pointer-input modifier instead. It waits for the finger to go down, then races the release against two timers: the platform long-press timeout (first threshold) and three times that timeout (extended threshold, per the spec). Release before the first threshold is a tap, release between the two is the ordinary long press, and holding past the second fires the extended action and swallows the release. Because the ordinary long-press callback only runs on release between the thresholds, FR 2 (never both actions for one hold) falls out of the design rather than needing bookkeeping. Scroll cancellation works the same way `detectTapGestures` does: once the parent `LazyColumn` consumes the drag, the wait for release returns cancelled and nothing fires. A ripple is kept by driving the card's `MutableInteractionSource` manually so the cards look exactly as they do today. Haptics come from the Android view (`performHapticFeedback`), which needs no permission: one pulse at the first threshold and a double pulse at the second.

2. **Working out what is phased out.** The `phones` collection is the universe of models; inventory availability is already held in memory. A model is phased out when its `manufacturer|model` key (case-insensitive) is absent from the union of the list screen's live `phones` state and `PhoneListHolder.allDevices`, both of which span every RAM/storage configuration and every location. That matches FR 6 exactly: a model that is in inventory in any configuration is not phased out. A new `PhasedOutRepository` singleton loads and parses the whole `phones` collection once per session (FR 17) and caches it; the subtraction of in-stock models happens at dialog-open time, so the list is always correct against the latest inventory snapshot. The parser reads the spec fields the app already uses plus the `colors`, `storage` and `storage_extra` arrays the screenshot showed. Images for picker thumbnails are fetched per brand on demand through the existing `fetchAllPhoneImages` and cached in the same repository.

3. **The two-field dialog.** A Material 3 `AlertDialog` in the list screen with a read-only Brand field (dropdown; starts empty; only brands that have at least one phased-out model of the held card's device type), an optional free-text "Filter models" field (enabled once a brand is chosen; case-insensitive contains match on the model name; reset on brand change) and a Model list that fills once a brand is chosen. Loading, error-with-retry, and "nothing phased out for this device type" states are all inside the dialog so the list screen is never affected (FR 15, FR 16, FR 19). Tapping a model builds the comparison intent and starts the comparison screen immediately (FR 10).

4. **Discontinued handling on the comparison screen.** The comparison activity receives two new boolean extras (one per side) saying whether that device is discontinued. For a discontinued side it shows no badge (the model may only be out of stock), renders the price as "NOT AVAILABLE" in the price red, formats multi-option RAM and storage as "128 / 256 / 512 GB", shows "Not Available" when those arrays were empty, and neutralises the RAM/Storage comparison arrows (there is no single variant to compare against). Colours come from the spec document; if that array was empty, the column falls back to the colour keys of the image document once it loads (FR 13). The image view already copes with a missing image.

The intent-building block that the existing two-card dialog used (36 `putExtra` lines) is pulled into one helper so both entry points build the comparison identically.

**Spec edge cases, mapped:**

| Edge case | Handling |
|---|---|
| Release between thresholds | Ordinary long-press path only; extended timer never completes. |
| Hold past extended threshold with another card marked | Extended handler clears the mark and any open two-card dialog before opening the phased-out dialog. |
| Extended press on the marked card | Same path; mark cleared. |
| In stock in another location only | Availability set is built from all-location data, so the model is excluded. |
| In stock in another RAM/storage configuration | Key is `manufacturer|model`, so the model is excluded. |
| No phased-out models for the device type | Dialog shows a plain message; Brand field disabled. |
| Spec doc missing manufacturer/model or device type | Dropped by the parser / excluded by the device-type filter. |
| Spec doc missing colours / storage / RAM | Colours fall back to image doc; RAM and storage rows show "Not Available". |
| No image document | Placeholder in picker; "No Image Available" on comparison. |
| Colour with no image | Colour dot still shown; image area shows "No Image Available". |
| Duplicate spec docs for one model | Parser keeps the document with the most non-empty fields. |
| Held card sells out while dialog is open | Existing revalidation effect closes the dialog and shows a toast. |
| Restocked during the session | Cached spec list is unchanged, but the availability check at open time now excludes it. |
| Offline with cache | Repository returns cached list; without cache the dialog shows retry. |
| Scroll during hold | Drag consumption cancels the gesture before either threshold. |

## Implementation Steps

### Step 1 — Extended-press modifier

New file: `app/src/main/java/com/techcity/techcityassist/Extendedlongpress.kt`

- `Modifier.extendedCombinedClickable(onClick, onLongClick, onExtendedLongClick)` built on `pointerInput` + `awaitEachGesture`.
- Thresholds from `LocalViewConfiguration.longPressTimeoutMillis`; extended = 3x.
- Manual `PressInteraction` emission plus `indication(..., ripple())` to keep the card ripple.
- Haptics via `LocalView.current.performHapticFeedback(LONG_PRESS)`; double pulse at the extended threshold.

### Step 2 — Phased-out repository

New file: `app/src/main/java/com/techcity/techcityassist/Phasedoutrepository.kt`

- `PhasedOutModel` (a `Phone` with every spec field, colours from the doc, plus `storageOptions` and `ramOptions` lists).
- `PhasedOutRepository.loadAllSpecModels()` reads the `phones` collection once, parses, dedupes, caches. `phasedOutFor(deviceType, availableKeys)` filters the cache. `imagesFor(docIds)` fetches and caches thumbnails.
- `toComparisonPhone()` turns a `PhasedOutModel` into the `Phone` the comparison screen expects, joining options with " / ".

### Step 3 — Dialog composable

New file: `app/src/main/java/com/techcity/techcityassist/Phasedoutcomparisondialog.kt`

- `PhasedOutComparisonDialog(heldPhone, deviceType, availableModelKeys, imageLoader, onDismiss, onModelSelected)`.
- States: loading, error + retry, empty, brand dropdown, model filter text, model list with thumbnails, "no models match" message.

### Step 4 — Card wiring

Files: `Phonelistactivity.kt`, `Mergedphonecard.kt`

- `PhoneCard` and `MergedPhoneCard` gain `onExtendedLongClick`; their `combinedClickable` calls become `extendedCombinedClickable`.
- Both call sites in `PhoneListScreen` pass a handler that clears comparison state and sets `phasedOutDialogPhone`.

### Step 5 — List screen state and launch

File: `Phonelistactivity.kt`

- New state `phasedOutDialogPhone: Phone?`; the dialog renders when non-null.
- Revalidation effect also clears `phasedOutDialogPhone` (with a toast) when the held phone disappears.
- `buildComparisonIntent(context, phone1, phone2, phone2Discontinued)` replaces the inline intent in the two-card dialog and is reused by the new dialog.

### Step 6 — Comparison screen

File: `phonecomparisonactivity.kt`

- New extras `EXTRA_PHONE1_DISCONTINUED` / `EXTRA_PHONE2_DISCONTINUED`.
- `PhoneComparisonScreen` and `PhoneComparisonColumn` take `isDiscontinued`; "NOT AVAILABLE" price in red, RAM/storage formatting, neutral RAM/Storage arrows, colour fallback from the image document. No badge.

### Step 7 — Build and on-device verification

```
.\gradlew.bat :app:compileDebugKotlin
```

Then on the Galaxy Tab S8 and one lower-resolution tablet:

1. Tap a card: detail opens. Long press: card marks. Long press another: two-card dialog. (Regression.)
2. Hold a card past the second pulse: dialog opens, no card is left marked.
3. Hold with another card marked: mark clears, dialog opens.
4. Scroll while holding: nothing fires.
5. Brand field starts empty and lists only brands with phased-out models of the current device type; model list fills on choosing a brand.
6. Choose a model: comparison opens with no badge, "NOT AVAILABLE" price in red, storage and RAM options joined, colours shown, no arrow on RAM/Storage.
7. Airplane mode on a fresh launch: dialog shows the error and retry works after reconnecting.
8. Repeat on the second tablet tier.
9. Filter: type part of a name and the list narrows; a non-matching query shows the "no models match" text; the clear button restores the list; changing brand clears the filter.
