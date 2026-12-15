# Add Poco and Villaon Brands

- **Slug:** `add-poco-villaon-brands`
- **Branch:** `feature-add-new-brands`
- **Status:** Draft
- **Created:** 2026-12-14

## Overview

Two brands are being added to the store's line-up: **Poco** and **Villaon**. Both need a logo button in the home screen's brand selection (shown after tapping Phones, Tablets, or Laptops) and a chip in the brand filter row at the top of the phone list screen.

Both new logos have a yellow background, so the brand order is also being rearranged so that the two yellow buttons are not next to each other and the grid stays visually balanced. Adding two brands takes the phone brand grid from 10 buttons to 12, so the button sizing must be adjusted so that the full set still fits in the section the brand buttons occupy today.

Source images supplied by the owner are saved in `_specs/assets/add-poco-villaon-brands/` (`poco-source.png`, `villaon-source.png`).

## Current Behavior

- **Home screen brand buttons.** After a category is tapped, the home screen shows one button per brand found in the synced device data for that category. Brands with a bundled logo show as a logo pill; brands without one fall back to a plain white text button.
- **Bundled logos.** Eleven logos are bundled: Acer, Apple, Honor, Infinix, itel, Oppo, Realme, Samsung, Tecno, Vivo, Xiaomi. Every logo is the same size (640 x 261) with the same rounded-pill shape and transparent corners. Poco and Villaon have no logo, so today they would appear as plain text buttons.
- **Layout.** Up to five brands show in a single column. More than five show in a two-column grid. The grid is tuned so that five rows (ten brands) fit without scrolling on every supported tablet size; pill height and row spacing are already reduced on the medium (11") and small (9" or less) tablet tiers to make that work. Anything beyond that scrolls.
- **Order.** Apple, Samsung, Infinix, Tecno, Xiaomi are listed first in that order; every other brand follows alphabetically. For phones today this gives: Apple, Samsung, Infinix, Tecno, Xiaomi, Honor, itel, Oppo, Realme, Vivo.
- **Phone list screen.** The row of brand chips at the top is built from the same synced data and uses the same ordering rule, with "All" first. Chips are text only (no logos). A brand only appears as a chip or a button when at least one device of that brand exists in the synced data for the current category.

## Goals

- Poco and Villaon each have a logo button on the home screen brand selection that looks like it belongs with the existing eleven.
- The brand buttons, now twelve for phones, occupy the same section of the home screen as today, without scrolling, on all supported tablet sizes.
- Brands appear in the new fixed order on the home screen.
- Poco and Villaon appear as chips in the brand row at the top of the phone list screen, in the same new order, and filter the list when tapped.

## Non-Goals

- No change to how brand buttons or chips behave when tapped (pre-selection, filtering, long-press price list copy, back navigation).
- No change to sync, the data model, or inventory data. Poco and Villaon devices must already exist in the inventory under those brand names to show up.
- No logos in the phone list chip row; chips stay text only.
- No redesign of the existing eleven logos.
- No change to the single-column layout used when a category has five or fewer brands, other than the new logos being usable there.

## Functional Requirements

1. A Poco logo and a Villaon logo are bundled with the app, produced from the supplied source images.
2. Each new logo matches the existing logos exactly in overall dimensions, proportions, rounded-pill shape, and transparent corners, so that it fills the same button area as any other brand. The supplied images have different proportions from the existing logos (Poco is slightly wider, Villaon is noticeably squarer and has square corners), so they must be re-fitted to the standard shape rather than used as is.
3. The wordmark in each new logo is centred and sized so it carries a similar visual weight to the wordmarks in the existing logos, and is not cut off when the pill is cropped vertically on the tablet tiers that use shorter pills.
4. The yellow background of each new logo is kept as supplied; the background fills the whole pill with no visible border or white edge.
5. Brand matching is not case sensitive: a device whose brand is recorded as "POCO", "Poco", or "poco" (and likewise for Villaon) gets the logo button.
6. The brand order everywhere brands are listed is: Apple, Samsung, Infinix, Tecno, Xiaomi, Poco, Honor, Vivo, Villaon, itel, Oppo, Realme.
7. Brands that are not in that list (for example Acer) appear after the listed brands, alphabetically.
8. Brands in the list that have no devices in the current category are skipped without leaving a gap; the remaining brands keep their relative order.
9. With all twelve phone brands present, the two-column grid shows six rows that fit inside the existing brand section without scrolling, on every screen size tier the app already distinguishes (small, standard, medium, and large). Each tier keeps its own sizing, adjusted separately so six rows fit on that tier. Button height, width, and row spacing are reduced as needed to achieve this; all buttons in the grid stay the same size as each other.
10. The brand section's position and overall footprint do not change: the logo, store location label, and the area below the grid stay where they are today.
11. Categories with ten or fewer brands look no worse than today. Buttons may be the same size as today or use the new, slightly smaller sizing, but must be consistent within a grid.
12. On the phone list screen, Poco and Villaon appear as chips in the top brand row when devices of those brands exist for the current category, positioned according to the order in requirement 6, after "All".
13. Tapping the Poco or Villaon button on the home screen opens the phone list with that brand's chip selected and the list filtered to it, the same as every other brand.

## User Experience

- **Home screen, Phones.** The user taps PHONES and sees a two-column grid of twelve logo pills in six rows:

  | Left    | Right   |
  |---------|---------|
  | Apple   | Samsung |
  | Infinix | Tecno   |
  | Xiaomi  | Poco    |
  | Honor   | Vivo    |
  | Villaon | itel    |
  | Realme  | Oppo    |

  Three pills are yellow: Poco, Villaon, and the existing Realme. Poco sits on the right of row three, Villaon on the left of row five, and Realme on the right of row six, so no two yellow pills are side by side or stacked directly on top of each other.
- All twelve pills are the same size, evenly spaced, and visible at once with no scrolling. The grid sits in the same place it does today; the pills are slightly shorter to make room for the sixth row.
- **Phone list screen.** The chip row reads: All, Apple, Samsung, Infinix, Tecno, Xiaomi, Poco, Honor, Vivo, Villaon, itel, Oppo, Realme (for whichever of those have devices). The row scrolls horizontally as it does today.
- Tapping Poco or Villaon in either place behaves exactly like tapping any existing brand.

## Edge Cases

- **Brand not in inventory yet.** If no Poco or Villaon devices have been synced, the button and chip for that brand do not appear. This is expected and matches every other brand.
- **Brand name spelled differently in inventory.** If inventory records the brand under another spelling (for example "Vilaon" or "Xiaomi Poco"), it will not match the logo and will show as a plain text button in alphabetical position. The inventory spelling must be confirmed before release.
- **Odd number of brands.** When a category has an odd number of brands, the last button stays the same width as the others and sits in the left column, as today.
- **Only one yellow brand present.** The order still holds; the missing brand is simply skipped and later brands move up.
- **Tablets and laptops.** Poco or Villaon may also have tablets. They appear in those categories under the same rules, and the same order applies.
- **Small tablets.** Six rows must fit on the smallest supported screen. If the pills would become too short to read, the wordmark must remain fully visible; scrolling is the fallback of last resort and should not be needed with twelve brands.
- **More than twelve brands in future.** Beyond six rows the grid scrolls, as it does today beyond five.
- **Buttons while syncing.** The new buttons are dimmed and disabled during a sync, like the others.

## Acceptance Criteria

- [ ] Poco and Villaon show as logo pills on the home screen brand selection when their devices are in the synced data.
- [ ] Both new pills are identical in size, shape, and corner rounding to the existing brand pills, with the wordmark centred and fully visible.
- [ ] With all twelve phone brands present, the grid shows six rows with no scrolling on each of the four screen size tiers (small, standard, medium, large), and the grid sits in the same section as before.
- [ ] Home screen brand order is Apple, Samsung, Infinix, Tecno, Xiaomi, Poco, Honor, Vivo, Villaon, itel, Oppo, Realme.
- [ ] No two of the yellow pills (Poco, Villaon, Realme) are side by side or directly above one another in the grid.
- [ ] The phone list chip row shows Poco and Villaon in the same order, after "All".
- [ ] Tapping Poco or Villaon on the home screen opens the phone list filtered to that brand with its chip selected.
- [ ] Tapping the Poco or Villaon chip in the phone list filters the list to that brand.
- [ ] Brands not in the fixed order still appear, after the listed brands, alphabetically.
- [ ] Categories with fewer brands (tablets, laptops) still lay out correctly.

## Open Questions

- What is the exact brand spelling for Poco and Villaon in the inventory data? The logo and ordering only apply when the spelling matches (ignoring upper and lower case). - Poco and Villaon
- "Occupy the same space" is read here as two things: each new logo fills the same button area as the existing logos, and the twelve buttons together fit in the section the ten occupy now, by making every pill a little shorter. Is that the intent, or should pills keep today's size and the grid be allowed to scroll? - the twelve buttons together fit in the section the ten occupy now. please also factor in the different resolution type we made for different devices.
- The supplied Villaon image is low resolution and squarer than the standard pill. Is a higher-quality Villaon logo available, or is it acceptable to rebuild the pill by extending the yellow background around the supplied wordmark? - rebuild the pill by extendending the yellow background around the supplied workdmark
- Should the new order also apply to the tablet and laptop categories (assumed yes), or to phones only? - yes apply to tablet
- 
