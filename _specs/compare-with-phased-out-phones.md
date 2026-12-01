# Compare With Phased-Out Phones

- **Slug:** `compare-with-phased-out-phones`
- **Branch:** `feature/compare-with-phased-out-phones`
- **Status:** Draft
- **Created:** 2026-11-27

## Overview

Customers sometimes walk in asking for a model that has been phased out and is no longer in inventory. Staff currently have no way to show that customer how the newer model they *do* have compares to the one the customer came in for. This feature adds an "extended long press" gesture on a phone card in the phone list screen (`PhoneListActivity`) that opens a simple two-field dialog: pick a brand, then pick one of that brand's phased-out models of the same device type. Choosing one opens the existing comparison screen (`PhoneComparisonActivity`) with the in-stock card and the phased-out model side by side, so staff can demonstrate that the newer device's specs are comparable or better.

## Current Behavior

- The phone list is built from the `inventory` collection filtered to status `On-Hand` or `On-Display`, grouped by manufacturer, model, RAM, and storage. A model with no available units never appears in the list.
- Device specs live in the `phones` collection, one document per model. Besides the spec fields the app already reads (chipset, cameras, battery, display, OS, network, resolution, refresh rate under `resolution_extra`, wired charging, GPU, CPU, device type), each document also carries a `colors` array, a `storage` array (storage options in GB), and a `storage_extra` array (RAM options in GB), plus fields the app does not currently use such as `released`, `weight`, `wirelessCharging`, `protection`, and `edgeDisplay`.
- Spec documents remain in the collection after a model sells out or is discontinued, but the app only ever reads the ones that match available inventory.
- Images live in the `phone_images` collection, one document per model sharing the `phones` document ID, with one entry per colour. These documents also remain after a model is discontinued.
- In the app, RAM, storage, retail price, colours, and stock count are currently derived from inventory units, not from the `phones` document.
- Comparison today works purely inside the visible list: a long press on a card marks it (blue tint and border, floating "marked" indicator at the bottom). A long press on a second card opens a "Compare Devices" dialog; confirming opens `PhoneComparisonActivity` with both devices' specs passed in. A long press on the already-marked card unmarks it. In merged-variant mode the dialog also lets the user choose which variant of each merged group to compare.
- When the live inventory listener removes a marked or compared phone (sold out), the mark is cleared and any open comparison dialog is dismissed.
- Phased-out models cannot be compared at all, because they are not in the list and no other entry point to the comparison screen exists.

## Goals

- Let staff compare any in-stock card against a model that no longer has available inventory, directly from the phone list, using a gesture that extends the existing long-press comparison interaction rather than adding a new menu.
- Keep the existing short long press (mark / compare two in-stock cards) behaving exactly as it does today.
- Reuse the existing comparison screen so the two devices are displayed in the same familiar layout.
- On the comparison screen, show the phased-out device's colours, RAM, and storage from its spec document, and show "NOT AVAILABLE" for price rather than a zero or blank.
- Keep the picker simple: a brand field and a model list, nothing more.
- Work from already-synced data where possible and load the phased-out list on demand without slowing down the phone list.

## Non-Goals

- Adding, editing, or deleting documents in the `phones` or `phone_images` collections; the app only reads what already exists.
- Showing phased-out models as entries in the normal phone list, or re-listing them as available in any way.
- Comparing two phased-out models with each other (the in-stock card is always one side of the comparison).
- Showing historical or launch prices for discontinued models. Price is always "Not Available" for the phased-out side.
- A "discontinued" or "hidden" flag on spec documents. Phased-out status is inferred purely from inventory absence.
- Reaching the picker from the comparison screen or from the two-card comparison dialog. The extended hold is the only entry point for now.
- Adding new spec rows (released date, weight, wireless charging, protection) to the comparison screen. Those fields exist in the document but are out of scope here.
- Changing the comparison screen's layout or the responsive sizing work already done for it.
- Any change to the Phone Detail screen.

## Functional Requirements

1. A phone card in `PhoneListActivity` must support three press durations: tap (open detail, unchanged), long press (mark / compare, unchanged), and an **extended long press** that is held for three times the standard long-press duration.
2. The standard long press and the extended long press must not both fire for a single hold. If the user keeps holding past the extended threshold, the result must be the extended action only; the card must not be left marked for an ordinary comparison as a side effect.
3. The device must give distinct haptic feedback when the standard long-press threshold is reached and again when the extended threshold is reached, so the user can feel when to release.
4. On an extended long press, the app must open a **phased-out model dialog** for the card that was held. Any existing ordinary comparison mark must be cleared when the dialog opens.
5. The dialog has exactly two fields: a **Brand** selector and a **Model** list. The Brand field starts empty; the model list is empty until a brand is chosen and then shows only that brand's phased-out models.
6. A model counts as **phased out** when it has a document in the `phones` collection and *no* inventory unit of that manufacturer and model, in any RAM/storage configuration, in any location, has status `On-Hand` or `On-Display`. A model that is present in inventory in a different RAM/storage configuration is merely out of stock for that variant and must **not** appear in the list.
7. The model list must be restricted to the same **device type** as the held card (phone with phone, tablet with tablet, laptop with laptop), using the `deviceType` field of the spec document. Spec documents with a missing or unrecognised device type are excluded.
8. The brand selector must offer only brands that have at least one phased-out model of the held card's device type, so the model list is never empty after choosing a brand.
9. Each model entry shows the manufacturer and model name and, when a `phone_images` document exists for it, a small thumbnail; otherwise a neutral placeholder.
10. Selecting a model must open `PhoneComparisonActivity` immediately with the held in-stock card and the phased-out model. No ordering preference is required; the held card simply occupies the slot the screen already uses for the first device. In merged-variant mode the held card's variant must be resolved the same way the existing comparison dialog resolves it.
11. The comparison screen must **not** label the phased-out device as "Discontinued". The model might only be out of stock rather than truly phased out, so the only visible difference is the price row (see FR 15).
12. For the phased-out device, spec rows that come from the `phones` document (chipset, cameras, battery, display, OS, network, resolution, refresh rate, charging, GPU, CPU) must be shown normally.
13. The phased-out device's **colours** must be taken from the `colors` array of its spec document. If that array is missing or empty, fall back to the colour entries in its `phone_images` document. If neither exists, the colour row shows "Not Available".
14. The phased-out device's **storage** must be taken from the `storage` array and its **RAM** from the `storage_extra` array of its spec document. Because a discontinued model has no single in-stock variant, all options are shown together in the row (for example "128 / 256 / 512 / 1024 GB" and "12 GB"). If an array is missing or empty, that row shows "Not Available".
15. The phased-out device's **price** must always display "NOT AVAILABLE" in capitals, in the same red used for prices, never 0, blank, or a misleading number.
15a. The picker dialog must include an optional **filter** text field between the Brand field and the Model list. Typing narrows the Model list to models whose name contains the typed text (case-insensitive). The field is disabled until a brand is chosen, clears when the brand changes, has a clear button, and shows a short "no models match" message when nothing matches.
16. Images for the phased-out device on the comparison screen come from its `phone_images` document, matched by colour name the same way in-stock devices are matched. A missing image must never block or fail the comparison.
17. The phased-out list (spec documents minus anything present in inventory) must be computed on demand when the dialog first opens and cached in memory for the rest of the session. Opening the dialog a second time must not re-query Firestore unless the cache is empty.
18. Loading the phased-out list must not block or delay the phone list itself. The dialog shows its own loading state.
19. If the phased-out list cannot be loaded (offline, permission denied), the dialog must show an error state with a retry option and must not crash or close the list screen.
20. The feature must respect the existing Firestore read access rules; no new write permissions are required.
21. The existing live-inventory revalidation must keep working: if the held in-stock card sells out while the dialog is open, the dialog must close and the comparison must not proceed with stale data.

## User Experience

- Staff press and hold an in-stock card. After the normal long-press moment they feel the usual haptic tick; if they keep holding to three times that duration, they feel a second, stronger tick and the card briefly animates (for example a subtle pulse or darker tint) to signal the extended action, then the dialog opens.
- The dialog is titled something like "Compare with a discontinued model" and shows the held device's name at the top as a reminder of what it will be compared against.
- Field one is the **Brand** selector, initially empty, listing only brands that have phased-out models of the same device type. Below it is an optional **Filter models** text field that narrows the list as the user types. Field two is the **Model** list for that brand, filling in as soon as a brand is chosen. Entries show the model name and a thumbnail where one exists.
- Tapping a model opens the comparison screen immediately; no second confirmation dialog is needed since the user has already made an explicit choice.
- On the comparison screen the phased-out device carries no badge or label. Its price row reads "NOT AVAILABLE" in the same red as a price, its colour, storage, and RAM rows show the options from its spec document, and all spec rows compare as usual.
- Pressing Back from the comparison screen returns to the phone list with no card marked.
- The ordinary long press, the floating "marked for comparison" indicator, and the two-card comparison dialog look and behave exactly as before.

## Edge Cases

- **User releases between the two thresholds.** The ordinary long-press behaviour applies (mark, unmark, or open the two-card dialog). Nothing from the extended path should trigger.
- **User holds past the extended threshold while another card is already marked.** The mark is cleared and the dialog opens for the held card; the previously marked card is not involved.
- **Extended long press on the already-marked card.** Same as above: clear the mark and open the dialog for that card.
- **A model exists in inventory for another location but not the selected one.** It is still in stock and must not appear in the list. Phased-out status is based on overall availability, not the location filter.
- **A model exists in inventory only in a different RAM/storage configuration.** Out of stock for that variant, not phased out; excluded from the list.
- **No phased-out models for the held card's device type.** The Brand selector is empty and the dialog says so plainly instead of showing an empty list.
- **Spec document with no manufacturer or model.** Excluded from the list entirely.
- **Spec document with a missing or unknown device type.** Excluded, since it cannot be matched to the held card's type.
- **Spec document missing `colors`, `storage`, or `storage_extra`.** Colours fall back to the image document; storage and RAM rows show "Not Available".
- **Phased-out model with no image document.** Placeholder thumbnail in the dialog and no image on the comparison screen; the comparison must not wait on or fail because of a missing image.
- **Colour in the `colors` array with no matching image.** The colour still appears in the colour row; only the image is missing.
- **Duplicate spec documents for the same manufacturer and model.** Show one entry; prefer the one with the most complete specs.
- **The held card sells out while the dialog is open.** Dialog closes with a short message that the device is no longer available.
- **A phased-out model gets restocked during the session.** The cached list may still show it until the next cold start; selecting it must still work, since the comparison only needs its spec document and images.
- **Offline with a previous session cache.** The dialog works from the in-memory cache; with no cache it shows the error/retry state.
- **Scroll during hold.** If the finger moves enough to count as a drag before either threshold, neither long-press action fires, matching current behaviour.
- **Accessibility.** The dialog must be navigable with TalkBack.

## Acceptance Criteria

- [ ] Tap, long press, and extended long press (three times the standard duration) on a card each trigger exactly one distinct action, with no overlap.
- [ ] Haptic feedback fires at both the standard and the extended threshold.
- [ ] Extended long press opens the brand-and-model dialog for the held card and clears any existing comparison mark.
- [ ] The Brand field starts empty and lists only brands with at least one phased-out model of the held card's device type.
- [ ] The model list never contains a model that has any `On-Hand` or `On-Display` inventory in any configuration or location, and never contains a different device type than the held card.
- [ ] Selecting a model opens `PhoneComparisonActivity` with the in-stock device and the phased-out model.
- [ ] The comparison screen shows no "Discontinued" indicator and shows "NOT AVAILABLE" in red for the phased-out device's price.
- [ ] Typing in the filter field narrows the Model list; clearing it restores the full list; a non-matching query shows a "no models match" message.
- [ ] The phased-out device's colours, storage options, and RAM options come from its spec document, with "Not Available" shown when a field is missing.
- [ ] All spec rows sourced from the `phones` document render correctly for the phased-out device.
- [ ] The phased-out list is fetched once per session and reused on subsequent dialog opens.
- [ ] Network or permission failures show an error with retry inside the dialog and never crash the list.
- [ ] Existing two-card comparison, mark/unmark, merged-variant selection, and live sold-out revalidation behave exactly as before (regression check).
- [ ] Works on both the 1200x1920 tablet layout and the lower-resolution layouts already supported.

## Resolved Decisions

1. Extended hold is three times the standard long-press duration.
2. The picker is a dialog with two fields only: Brand, then Model. The Brand field starts empty. No ordering preference between the two devices on the comparison screen.
3. The model list is limited to the same device type as the held card.
4. Price for the phased-out device is always "NOT AVAILABLE", in capitals and in the price red (2026-11-30 revision; was muted "Not Available").
5. Colours, storage, and RAM for the phased-out device come from the spec document's `colors`, `storage`, and `storage_extra` arrays, with colours falling back to the image document when the array is absent. All storage and RAM options are shown together, since there is no in-stock variant to single out.
6. Phased-out status is inferred purely from inventory absence; no flag on the spec document.
7. The picker is not reachable from the comparison screen for now.
8. The two-card comparison dialog gets no shortcut; staff use the extended hold.
9. No "Discontinued" badge on the comparison screen (2026-11-30 revision), because absence from inventory may only mean out of stock.
10. The picker dialog has an optional model-name filter field (2026-11-30 revision).

## Open Questions

None at this time. The spec is ready for planning.
