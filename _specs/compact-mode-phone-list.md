# Compact Mode for Phone List Cards

- **Slug:** `compact-mode-phone-list`
- **Branch:** `feature/compare-with-phased-out-phones` (current branch, shared with the phased-out comparison feature)
- **Status:** Draft
- **Created:** 2026-11-30

## Overview

Add a **Compact Mode** checkbox to the existing *View Mode* section of the kebab menu on the phone list screen. When it is checked, every card in the list hides its phone image column so the specs, RAM/storage chips and price can use the full card width.

The app is designed for tablets, but staff also install it on their own phones. On a phone-width screen the card's fixed-width image column squeezes the spec grid until labels and values are truncated to one or two characters ("Ba", "Fr", "4,", "IO"), which makes the list unusable for a quick look-up. Hiding the image gives the specs the room they need without changing the tablet layout that the business relies on.

## Current Behavior

- The phone list screen (`PhoneListActivity`) shows a kebab menu with filter sections, a location picker, a **View Mode** section containing one checkbox (**Merge Variants**), and a sign-out item.
- The *Merge Variants* setting is held in memory for the life of the screen and resets to its default (checked) each time the list is opened. It is not persisted.
- Both card types, the single-variant card and the merged-variant card, have the same shape: a left column with the brand logo, model name, a two-row spec grid, RAM/storage chips and price; and a right column of fixed width holding a swipeable image pager, the current colour name, and a row of colour dots.
- Swiping the image changes the current colour, and the colour chosen this way is carried into the detail screen and the comparison screen when the card is tapped or held.
- When no image exists for a model, the right column still occupies its fixed width and shows a "No Image" placeholder.
- The card layout already adapts to screen width: below a certain width the spec grid switches to a vertical arrangement and the card becomes taller, and smaller tablet tiers shrink the image. None of these adaptations removes the image column, so on a phone the left column is still starved of width.

## Goals

- Add a **Compact Mode** checkbox under *View Mode* in the kebab menu, directly below *Merge Variants*, using the same visual style.
- When checked, hide the entire image column (image pager, colour name, and colour dots) on every card in the list, for both single-variant and merged-variant cards, and for every device type the list screen shows.
- Let the left column expand to the full card width so spec labels and values are no longer truncated on phone-width screens.
- Keep every card interaction working exactly as before: tap opens the detail screen, long press marks for comparison, extended hold opens the discontinued-model picker, and in merged view the per-variant rows remain tappable.
- Make the setting independent of *Merge Variants*; any combination of the two must work.

## Non-Goals

- Changing the layout of the detail screen, the comparison screen, or the main brand-selection screen.
- Changing the tablet layout when Compact Mode is unchecked. The default appearance on tablets must be pixel-for-pixel what it is today.
- Redesigning the spec grid, chip row or price placement beyond letting them use the freed width.
- Adding a separate "phone layout" or automatically detecting handsets. Compact Mode is a user choice (see Open Questions for the default).
- Removing images from the cache or changing how images are downloaded. Hidden images are simply not drawn.

## Functional Requirements

1. The kebab menu's *View Mode* section must contain a second checkbox item labelled **Compact Mode**, placed immediately below *Merge Variants*, with the same checkbox colours, text colour and row layout.
2. Tapping the Compact Mode row toggles the checkbox, exactly as tapping the Merge Variants row does. The menu stays open after the toggle, matching the existing behaviour.
3. When Compact Mode is checked, every card in the list must hide its image column: the swipeable image, the "No Image" placeholder, the current colour name, and the row of colour dots.
4. The hidden column must not reserve any width. The left column (logo, model name, spec grid, RAM/storage chips, price) must stretch to the full inner width of the card.
5. The spec grid must reflow to use the extra width so that, on a phone-width screen, every spec label and value is fully readable in Compact Mode. On wider screens the grid keeps its current proportions.
6. The current fixed card height is the minimum in Compact Mode, so on tablets the list scrolls the same distance per card. On narrow screens where the vertical spec layout plus variant rows need more room, the card grows just enough to fit; it must never clip a variant row or the price.
6a. In Compact Mode the price must stay on one line and fully visible on phone-width screens, shrinking its font if the chips leave too little room. Outside Compact Mode the price styling is unchanged.
6b. In Compact Mode the RAM and storage chips drop the words "RAM" and "Storage" and read just "4GB" and "64GB", in that order, with narrower chips, so the price has room on a 360 dp wide phone. Outside Compact Mode the chips are unchanged.
7. Compact Mode must apply to both the single-variant card and the merged-variant card. In merged view, the per-variant rows (RAM/storage chips, colour bar and price) remain visible and tappable.
8. Compact Mode must apply to every device type the list screen can show (phones, tablets, laptops) and every brand filter, including "All".
9. All card gestures must behave identically with Compact Mode on or off: tap, long press to mark, long press on a second card to compare, and extended hold to open the discontinued-model picker.
10. Because the image pager is the only way to change the current colour on a card, in Compact Mode the colour passed to the detail and comparison screens must be the model's first available colour (the same colour the pager would show before any swipe).
11. Toggling Compact Mode must not reset the current brand filter, scroll position, price filters, Merge Variants setting, or any marked-for-comparison state.
12. Compact Mode and Merge Variants are independent. All four combinations (each on or off) must render correctly.
13. The setting takes effect immediately when toggled; no reload, sync or navigation is required.
14. Compact Mode starts unchecked on first use on every device, tablet or phone.
15. The choice must persist across app launches on the device, stored alongside the app's other local preferences. Opening the list after a restart restores the last state. The setting is a device layout preference, so it survives sign-out and re-sign-in; it is not synced between devices.
16. The colour dots and colour name are hidden entirely in Compact Mode. No reduced colour indicator is shown; staff who use Compact Mode are checking availability and price.

## User Experience

- Staff open the kebab menu on the phone list. Under **View Mode** they now see two rows: *Merge Variants* and *Compact Mode*.
- Tapping *Compact Mode* checks the box. The list re-renders at once: every card loses its image, colour name and colour dots, and the specs spread across the card. On a phone the previously clipped labels now read in full ("Battery", "Front Cam", "4,005 mAh", "IOS 18.3.1").
- Tapping the row again unchecks it and the images return, with the same card appearance as today.
- Nothing else about the list changes: brand chips, filters, the location picker and sign-out are untouched, and the cards still respond to tap, long press and extended hold in the same way.
- On a tablet, Compact Mode produces a denser list with wider spec columns. It is optional there; the default experience is unchanged.

## Edge Cases

- **Model with no image.** Today the card shows a "No Image" placeholder in the image column. In Compact Mode the column is hidden entirely, so no placeholder is drawn.
- **Model with one colour.** The colour name and single dot are hidden along with the image. The detail screen still shows the colour.
- **Model with several colours.** Staff cannot swipe to pick a colour in Compact Mode. The detail screen is the place to browse colours; it is unaffected by this setting.
- **Card marked for comparison when the mode is toggled.** The mark (tinted card and "Comparing:" pill) must survive the re-layout.
- **Discontinued-model dialog open when the mode is toggled.** The menu cannot be opened while that dialog is showing, so this cannot happen; no handling needed.
- **Merge Variants on, Compact Mode on.** The grouped card shows its variant rows at full width with no image column.
- **Very narrow screens.** Even with the image hidden, the vertical spec layout may still be the right choice below the existing width threshold. Compact Mode must not force the horizontal layout where it would not fit.
- **Rotation.** The card layout is recomputed on configuration change; Compact Mode must be honoured in both orientations.
- **Returning from the detail or comparison screen.** The list screen is still alive, so the setting is retained, exactly as Merge Variants is today.
- **Leaving the list and reopening it, or restarting the app.** The persisted value is read when the list opens, so the last chosen state is restored.
- **Sign out.** Signing out clears cached inventory and sync state but leaves Compact Mode as it was; it is a device preference, not account data.

## Acceptance Criteria

- [ ] The kebab menu shows *Compact Mode* under *View Mode*, below *Merge Variants*, in the same style.
- [ ] Checking Compact Mode hides the image, "No Image" placeholder, colour name and colour dots on every card, in both single and merged view, for every device type.
- [ ] With Compact Mode on, the left column uses the full card width and, on a phone-width screen, every spec label and value is fully legible.
- [ ] With Compact Mode off, the cards look exactly as they do today on tablets.
- [ ] Tap, long press, two-card comparison and extended hold all work with Compact Mode on.
- [ ] The colour passed to the detail and comparison screens in Compact Mode is the model's first available colour.
- [ ] Toggling the setting does not reset the brand filter, scroll position, price filters, Merge Variants, or a marked card.
- [ ] All four combinations of Merge Variants and Compact Mode render without clipping or overlap.
- [ ] Rotating the device keeps Compact Mode applied.
- [ ] Compact Mode starts unchecked on a fresh install.
- [ ] After toggling Compact Mode on and fully restarting the app, the list opens with Compact Mode still on.
- [ ] Compact cards keep the same fixed height as regular cards.

## Resolved Decisions

1. Compact Mode starts unchecked everywhere, on tablets and phones alike.
2. The choice persists across app launches on the device, in local preferences. It survives sign-out because it is a device layout preference rather than account data.
3. The colour dots and colour name are hidden entirely in Compact Mode. No reduced colour indicator is kept; staff use Compact Mode to check availability and price.
4. Compact cards keep the current fixed card height as a minimum so the list scrolls the same distance per card on tablets. Revised 2026-11-30 after a phone test showed clipped variant rows and a wrapped price: on narrow screens the card grows to fit its rows, and the price shrinks to fit one line. Both apply only in Compact Mode.

## Open Questions

None at this time.
