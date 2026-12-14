# GOAT UX reference

This is the single reference for GOAT's spacing, shape, motion, and smoothness rules. The values live in code. This page explains which value to use where and why. Two unit tests enforce the rules: `GapGuideTest` checks spacing and `MotionGuideTest` checks motion.

GOAT's look comes from the liquid web UI. GOAT follows the same tokens and motion table, adapted for Android (dp instead of px, Compose instead of CSS).

## 1. Spacing

The source of truth is `core/.../ui/components/Gap.kt` (`Gap`, `Space`, `Inset`, `Radius`, `Tile`).

**Vertical spacing.** Closer relationships use smaller gaps.

| Relationship | Token | dp |
|---|---|---|
| Title → its description, paragraph → paragraph of one description | none (line height only) | 0 |
| Bullet items, meta line (badge, code, pill) next to text | `Gap.Tight` | 4 |
| Text ↔ control or illustration (above or below); stacked controls | `Gap.Item` | 10 |
| Card ↔ card, list item ↔ list item, above a section title | `Gap.Card` | 12 |
| Next settings group inside one card | `Gap.Section` | 14 |
| Below a sheet's large title | `Gap.Title` | 16 |
| Card inner padding (all four sides) | `Gap.CardPadding` | 16 |
| Tappable row top/bottom padding (outer edge cancelled by `rowListEdges`) | `Gap.RowPad` | 10 |

Rules:
- Vertical gaps come from `Spacer(Gap.*)`, or from container padding set to a `Gap` token. Do not pad text or buttons to make a gap.
- Do not write a number of dp for a gap. If no token fits, the layout is probably mixing two relationships.

**Horizontal spacing** (`Space`): screen edge 16, icon ↔ text 12, text ↔ inline badge/value 8, number ↔ unit 4, side-by-side buttons/chips 10, separate groups 16.

**Shape.**
- Cards use 22 dp continuous corners (`Radius.Card`).
- Boxes inside cards use 6 dp (`Radius.Box`). This is concentric with the card: 22 − 16 padding = 6.
- Buttons, chips and badges use the clothoid capsule (`PillShape`).
- Icon tiles use the `Tile` sizes.

## 2. Motion tokens

The source of truth is `core/.../ui/liquid/LiquidMotion.kt`. Use only these curves and durations. Ad-hoc curves are not allowed (`MotionGuideTest` checks `CubicBezierEasing`).

| Use | Duration | Curve |
|---|---|---|
| Press down | 80 ms (`PRESS_MS`), held at least 140 ms (`HOLD_MIN_MS`) | — |
| Release bounce | 380 ms | `Bounce` (.3, 1.7, .5, 1) |
| Content fade in | 250 ms (`FADE_IN_MS`) | `Ease` (.25, .1, .25, 1) |
| Content fade out | 200 ms (`FADE_OUT_MS`) | `Ease` |
| Height expand / collapse | 300 ms / 500 ms (`EXPAND_MS` / `COLLAPSE_MS`) | `Soft` (.2, .9, .3, 1) |
| Selection blob slide | 550 ms (`SLIDE_MS`) | `Slide` (.3, 1.5, .5, 1), or the `Springs.calm` spring |
| Appear (rise into place) | 600 ms (`APPEAR_MS`) | `Appear` (.3, 1.4, .5, 1) |
| Old screen leaving on navigation | 300 ms (`NAV_OUT_MS`) | `Ease` |
| Bar fill / ink spread | 400 ms / 480 ms | `Soft` |

Ready-made pieces:
- `LiquidExpand(visible)` shows and hides content with the standard expand and collapse.
- `Modifier.animateContentSize(tween(LiquidMotion.EXPAND_MS, easing = LiquidMotion.Soft))` animates a size change.
- Do not use Compose defaults: `fadeIn()`, `expandVertically()`, plain `animateContentSize()` and similar use Material springs, so the timing would differ from screen to screen.
- Every non-spring animation honours the in-app animation speed (`UiMotion.speed`).
- Every animation honours the system "remove animations" setting (`LocalReduceMotion`) by jumping to the final state.

## 3. Navigation and screen transitions

- **Feature screens.** The previous screen fades out over 300 ms. The new screen is drawn in its start pose: 60 % opacity, 8 dp lower. Once two consecutive frames arrive within 20 ms of each other (at most 450 ms of waiting), it rises into place over 600 ms on the `Appear` curve.
  - Waiting for smooth frames means the first composition and layout of the new screen never coincide with the moving part of the animation.
  - The screen starts in its start pose on the very first frame, so content never flashes in fully and then animates again.
  - Implementation: `Modifier.liquidNav(this)` inside `AnimatedContent`, with `EnterTransition.None togetherWith ExitTransition.KeepUntilTransitionsFinished`.
- **Home** is kept composed under the feature screens and only placed while visible (`Modifier.liquidLayerNav`). Coming back does not rebuild every card, and the scroll position is kept.
- **Steps and tabs inside a screen or sheet** use the same idea: fade out, then rise in. Nothing slides sideways (`slideInHorizontally` is not allowed).
- **Sheets and the drawer** blur the screen behind them. The blur radius is read only in the draw phase (`graphicsLayer { renderEffect = BlurEffect(...) }`). Reading it during composition, as `Modifier.blur(value)` does, recomposes the whole app on every frame of the blur animation.

## 4. Smoothness rules (low-end devices included)

1. **Nothing redraws while the user is idle.**
   - Decorations that are always on screen move for 6 seconds after they appear, then settle. These are the goat ring and the idle ripple on the logo.
   - Illustrations use `artLoop` / `realTimeLoop`. They loop for `ART_PLAY_MS` (6 s), rounded up to whole cycles with at least two, then stop on their rest frame. The rest frame is the same one shown with reduced motion.
   - Only screens whose purpose is continuous motion may loop forever: standby clocks, ambient, the media panel and loading indicators. `MotionGuideTest` checks this.
2. **Animate only drawing properties.** Change alpha, translation, scale and rotation in `graphicsLayer { }` lambdas, and read animated values inside draw or layer lambdas, not in composition. That way a frame of animation does not recompose or relayout anything.
3. **Fade without an offscreen layer** where content does not overlap itself. Use `CompositingStrategy.ModulateAlpha`, as the navigation transitions do. A full-screen translucent layer makes the renderer draw the screen twice more per frame.
4. **Do not blur large areas while something moves.** Blur only what is static, or blur for a short, bounded animation.
5. **Keep heavy work out of the first frame.** Load data off the main thread, and show the screen's start pose first.
6. **Use real elapsed time** for physics and loops, so motion has the same speed at 60, 90 and 120 Hz.

## 5. How smoothness is measured

The measurement scripts live outside the repository. The method is:

- **Emulator conditions.**
  - The display runs at 15 Hz with software rendering, so gfxinfo's "janky frame" counts do not match a phone.
  - Instead, each frame's UI-thread work time (input + animation + composition + layout + record) and render time are read from `dumpsys gfxinfo <pkg> framestats`.
  - Low-end conditions are imitated by limiting the emulator container's CPU (normal: 2 CPUs; low-end: 0.5 CPU).
- **Idle redraw.** Open a screen, wait until the 6-second motion window has passed, and count frames over 4 seconds. The target is 0.
- **Transitions.** Home → a feature card → back, and opening/closing a sheet. Compare the longest UI-thread frame before and after a change.
- **Phones.** Software rendering makes render-thread numbers pessimistic. UI-thread numbers are the better guide, and the final check is on a real device.
