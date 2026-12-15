# Plan: Add Poco and Villaon Brands

- **Spec:** `_specs/add-poco-villaon-brands.md`
- **Branch:** `feature-add-new-brands`
- **Status:** Implemented 2026-12-14, not committed. Debug build passes. Smoke check on the running emulator showed the five-row grid unchanged and in the new order; its synced inventory has no Poco or Villaon devices, so the six-row layout and the two new pills have not been seen on a device. Owner checks in Step 5 are outstanding.
- **Created:** 2026-12-14

## Approach Summary

Three small, independent changes. No data, sync, or navigation code is touched.

1. **Two new logo images.** `brand_poco.png` and `brand_villaon.png` are built from the supplied source images to the exact format of the existing eleven logos (640 x 261, same rounded corners, transparent outside the pill) and registered in the logo lookup.

2. **New brand order.** The priority list that both the home screen and the phone list chip row already sort by grows from five names to the twelve in the spec. Because both screens share that one list, the home grid and the chips change together. Brands not on the list (for example Acer) keep following alphabetically, as they do now.

3. **Six-row grid sizing.** When the two-column grid has six rows, every pill is drawn at about 80% of today's width and height. The gaps between rows stay the same. The result is that six rows are exactly as tall as five rows are today, on every screen size tier, so the grid sits in the section it occupies now and cannot overflow anywhere it fits today.

### Why scale both width and height

Measured on the existing logos: the Apple logo is the tallest artwork and needs about 135 of the image's 261 pixel rows to be visible. The other ten need about 100.

The existing shorter pills (medium and small tiers) work by cropping the top and bottom of the image. If six rows were made to fit by cropping further at today's width, the small tier would show only about 130 rows, which clips the top of the Apple logo. Shrinking width and height together keeps exactly the crop each tier has today, so nothing that is visible now gets cut off; pills are simply smaller.

### Sizes per tier

Two-column pill size, today (five rows) and with this change (six rows). Row gap is unchanged.

| Tier | Row gap | Today (W x H) | Six rows (W x H) | Five rows today | Six rows after |
|---|---|---|---|---|---|
| SMALL | 12 dp | 252 x 64 dp | about 202 x 51 dp | 368 dp | 368 dp |
| MEDIUM | 16 dp | 252 x 80 dp | about 202 x 64 dp | 464 dp | 464 dp |
| STANDARD | 16 dp | 252 x 103 dp | about 203 x 83 dp | 578 dp | 578 dp |
| LARGE | 16 dp | 252 x 103 dp | about 203 x 83 dp | 578 dp | 578 dp |

The sizes are calculated from each tier's existing values, not hard-coded, so the four tiers stay in step with their current presets:

- scale = (5 x today's pill height - one row gap) / (6 x today's pill height)
- six-row pill = today's pill width and height, each multiplied by that scale

The grid becomes about 420 dp wide instead of 520 dp, so the side margins grow a little. The horizontal gap between the two columns stays 16 dp.

### What does not change

- Grids with five rows or fewer (ten brands or fewer) are drawn exactly as today. This covers tablets and laptops unless they also reach eleven brands.
- The single-column layout for five brands or fewer.
- The logo, location label, BACK button, and the size of the brand section.
- More than six rows (thirteen or more brands): pills keep the six-row size and the grid scrolls, as it does today beyond five rows.

### Spec requirements, mapped

| Requirement | Handling |
|---|---|
| FR 1 to 4: new logos match existing ones | Step 1 |
| FR 5: brand match ignores case | Lookup already lower-cases the brand name |
| FR 6 to 8: fixed order, others alphabetical, gaps skipped | Step 3; the existing sort already skips missing brands and sorts the rest |
| FR 9 to 11: six rows fit on all four tiers, same footprint, smaller grids unchanged | Step 4 |
| FR 12: chips in the phone list | Step 3; the chip row uses the same order list and is built from synced data |
| FR 13: tapping opens the filtered list | No change needed; new brands use the same button and launch path |

## Implementation Steps

### Step 1: Build the two logo images

New files: `app/src/main/res/drawable-nodpi/brand_poco.png`, `app/src/main/res/drawable-nodpi/brand_villaon.png`

Built with a one-off Python (Pillow) script kept outside the repository. For each source image in `_specs/assets/add-poco-villaon-brands/`:

- Start a 640 x 261 canvas filled with the source's own yellow (Poco about `#FFD403`, Villaon about `#FFE417`).
- Lift the black wordmark out of the source as a mask and redraw it in solid black on the flat yellow. This removes the compression noise in the supplied images and is how the Villaon pill is rebuilt by extending the yellow around the wordmark, as agreed in the spec.
- Scale the wordmark to about 88 pixels tall, the same range as the existing wordmarks (82 to 92), and centre it.
- Copy the transparency (rounded corners) from an existing logo, so the pill outline is identical pixel for pixel.

Check: view both images beside `brand_realme.png` and `brand_tecno.png`, and confirm the wordmark sits inside the middle 100 pixel rows so it survives the cropped tiers.

### Step 2: Register the logos

File: `MainActivity.kt`, `brandLogoRes`

- Add `"poco"` and `"villaon"` entries.

### Step 3: Brand order

File: `Phonelistactivity.kt`

- `MANUFACTURER_PRIORITY` becomes: Apple, Samsung, Infinix, Tecno, Xiaomi, Poco, Honor, Vivo, Villaon, Itel, Oppo, Realme.
- `MANUFACTURER_FILTERS` (a fixed list that nothing currently reads) is updated to the same order so the two lists do not disagree.
- `sortManufacturersWithPriority` is not changed.

### Step 4: Six-row grid sizing

File: `MainActivity.kt`, the two-column branch of the brand grid

- Work out each tier's existing five-row pill size as a width and height (today the STANDARD and LARGE tiers get their height from the image's proportions; the same value is computed from the row width instead).
- When the grid has six or more rows, multiply both by the scale above and draw every pill at that fixed size. The row is centred and only as wide as its two pills plus the 16 dp gap.
- With five rows or fewer, the existing code path runs unchanged.
- Text fallback buttons (brands with no logo) in a six-row grid take the same width as the logo pills so columns stay aligned.
- Update the layout comments that say the grid is tuned for five rows.

### Step 5: Build and verification

```
.\gradlew.bat :app:assembleDebug
```

One quick smoke check by me: open Phones on an already-running emulator if one is available and confirm the grid shows twelve pills in the new order. Poco and Villaon only appear if the synced inventory contains them.

Left to the owner, on real devices for each tier (SMALL, STANDARD, MEDIUM, LARGE):

1. Phones shows six rows with no scrolling, and the BACK button is where it was.
2. Order reads Apple, Samsung / Infinix, Tecno / Xiaomi, Poco / Honor, Vivo / Villaon, itel / Oppo, Realme.
3. Poco and Villaon pills match the others in size and corner shape; no logo is clipped (check Apple in particular).
4. Tablets and Laptops look the same as before.
5. Phone list chip row shows Poco after Xiaomi and Villaon after Vivo.
6. Tapping Poco or Villaon on the home screen opens the list filtered to that brand.

## Open Questions

- **Realme is also yellow.** The existing Realme logo has a yellow background (`#FFC915`), close to Poco and Villaon. In the requested order Villaon lands directly above Realme in the right column (rows five and six). The plan follows the requested order as written. If the two yellows should be separated, one option is to end the order with "... Vivo, Villaon, itel, Oppo, Realme", which puts Villaon in the left column of row five and Realme in the right column of row six. - yes i aggree with your suggestions.
- **Narrower grid.** Six rows are fitted by making pills about 80% as wide as well as 80% as tall, so nothing is cropped more than today. The alternative is to keep today's width and only make pills shorter, which fills the screen width better but clips the top of the Apple logo on the small tier unless that logo is redrawn. - i prefer the apple logo not getting clipped
