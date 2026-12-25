# Cyberopoli design system

This document sets the visual rules of the app. It starts from the Arcade direction, chosen on 8 December 2026 among the three of [visual-directions.md](visual-directions.md), with pictograms in place of the logos of the apps. The code takes its values from here: if a value has to change, this document is updated first. The game logic is not part of it.

- **References:** the [audit](audit.md) for the starting problems, and the mockups of the Arcade direction (`SalaGiochi`) for the look, which remain [in the git history](https://github.com/FrancescoPazz/Cyberopoli/tree/01004da/Cyberopoli/app/src/debug/java/com/unibo/cyberopoli/design). The milestones M0–M6 named here are those of the [roadmap](roadmap.md).
- **Paths:** Kotlin files start from `Cyberopoli/app/src/main/java/com/unibo/cyberopoli/`, resources and models from `Cyberopoli/app/src/main/`.
- **Scope:** the app is portrait only and designed for phones.

![Arcade: Home and Match, dark and light theme (mockups, in Italian)](directions/arcade-screens.webp)

## Principles

1. **The board is the cabinet.** Bulbs, glows, bases and the tilted die stay only on the game surfaces: board, die, main button and opening panel of the Home. Lists, ranking, profile and settings use the normal Material 3 components, with the colors and the fonts of this document.
2. **One arcade button per screen at most**, for the main action of the moment.
3. **Never color alone.** Every player has a color and a shape. Win, loss, right answer and wrong answer have an icon and a text.
4. **Two equal themes.** In the dark theme the neon lights up with glows; in the light theme it becomes colored borders and dark ink. Every element exists in both themes.
5. **Motion tells the game.** Bounces and lights go with what happens in the match: the die, the pawns, the turn. Nothing spins just for decoration, except the bulbs while it is your turn.

## Color

### Palettes

The tonal palettes start from four seed colors and two neutrals. Each tone has the exact lightness of the Material 3 tone (L\* of CIELAB) and the hue and chroma of the seed in OKLCH; the chroma goes down only where the color would leave sRGB.

| Palette | Seed | Role in the game |
| --- | --- | --- |
| primary | `#FF3EA5`, neon pink | main action, the player themselves, wordmark |
| secondary | `#1FE5FF`, cyan | points and data, social cells |
| tertiary | `#B4FF39`, lime | chance cells, positive outcomes |
| error | `#FF6A3D`, orange | errors, danger cells, negative outcomes |
| neutral | OKLCH, hue 305°, chroma 0.03 | surfaces and texts |
| neutral variant | OKLCH, hue 305°, chroma 0.05 | outlines and secondary texts |

The roles follow the standard tone map of Material 3, with three exceptions in the dark theme to keep the neon lit: primary at tone 68 instead of 80 (onPrimary 10), secondary at 85 (onSecondary 15) and tertiary at 90 (onTertiary 15).

### Color scheme

These are the 48 roles of `ColorScheme`. The `*Fixed` roles are the same in both themes, as Material 3 requires.

| Role | Light | Dark |
| --- | --- | --- |
| primary | `#B70070` | `#FF78B6` |
| onPrimary | `#FFFFFF` | `#3E0022` |
| primaryContainer | `#FFD8E7` | `#8C0055` |
| onPrimaryContainer | `#3E0022` | `#FFD8E7` |
| inversePrimary | `#FFB0D0` | `#B70070` |
| primaryFixed | `#FFD8E7` | `#FFD8E7` |
| primaryFixedDim | `#FFB0D0` | `#FFB0D0` |
| onPrimaryFixed | `#3E0022` | `#3E0022` |
| onPrimaryFixedVariant | `#8C0055` | `#8C0055` |
| secondary | `#006875` | `#4AE7FF` |
| onSecondary | `#FFFFFF` | `#002A31` |
| secondaryContainer | `#99F0FF` | `#004F59` |
| onSecondaryContainer | `#001F24` | `#99F0FF` |
| secondaryFixed | `#99F0FF` | `#99F0FF` |
| secondaryFixedDim | `#00DAF4` | `#00DAF4` |
| onSecondaryFixed | `#001F24` | `#001F24` |
| onSecondaryFixedVariant | `#004F59` | `#004F59` |
| tertiary | `#456800` | `#AEF82D` |
| onTertiary | `#FFFFFF` | `#1A2B00` |
| tertiaryContainer | `#AEF82D` | `#334F00` |
| onTertiaryContainer | `#121F00` | `#AEF82D` |
| tertiaryFixed | `#AEF82D` | `#AEF82D` |
| tertiaryFixedDim | `#95DA00` | `#95DA00` |
| onTertiaryFixed | `#121F00` | `#121F00` |
| onTertiaryFixedVariant | `#334F00` | `#334F00` |
| error | `#AE3200` | `#FFB59F` |
| onError | `#FFFFFF` | `#5E1700` |
| errorContainer | `#FFDBD0` | `#852400` |
| onErrorContainer | `#3A0A00` | `#FFDBD0` |
| background | `#FBF8FF` | `#17101F` |
| onBackground | `#1F1928` | `#E8DFF4` |
| surface | `#FBF8FF` | `#17101F` |
| onSurface | `#1F1928` | `#E8DFF4` |
| surfaceVariant | `#EBDCFF` | `#4E415E` |
| onSurfaceVariant | `#4E415E` | `#CFC0E3` |
| surfaceTint | `#B70070` | `#FF78B6` |
| surfaceDim | `#DFD6EB` | `#17101F` |
| surfaceBright | `#FBF8FF` | `#3D3647` |
| surfaceContainerLowest | `#FFFFFF` | `#120B19` |
| surfaceContainerLow | `#F7F1FF` | `#1F1928` |
| surfaceContainer | `#F3EAFF` | `#241D2C` |
| surfaceContainerHigh | `#EEE4FA` | `#2E2737` |
| surfaceContainerHighest | `#E8DFF4` | `#393242` |
| inverseSurface | `#352D3D` | `#E8DFF4` |
| inverseOnSurface | `#F5EEFF` | `#352D3D` |
| outline | `#7F7191` | `#998BAB` |
| outlineVariant | `#CFC0E3` | `#4E415E` |
| scrim | `#000000` | `#000000` |

### Game colors

These colors are not part of `ColorScheme`. They live in a `GameColors` class, provided with a `CompositionLocal` next to the theme. The colors of the players are the exception, the same in both themes: they are in `util/PlayerColorUtils.kt`, together with the shape and the 3D model of each player.

| Color | Light | Dark | Use |
| --- | --- | --- | --- |
| Purple player | `#6D00C0` | same | hexagon pawn |
| Red player | `#E50019` | same | triangle pawn |
| Green player | `#00D865` | same | circle pawn |
| Yellow player | `#FDD400` | same | diamond pawn |
| Blue player | `#008CDC` | same | square pawn |
| `ink` | `#14091F` | not used, primary takes its place | borders of the cabinet in the light theme: frame of the board, die, Home panel, cells of the path |
| `bulbOn` | `#E0A100` | `#FFE08A` | lit bulbs |
| `bulbOff` | onSurface at 14% | onSurface at 14% | unlit bulbs |
| `dieFace` | `#FFFFFF` | `#FFFFFF` | face of the die |

The bases have no token: they are the color of the face mixed with black (`lerp(color, Color.Black, f)`), with f = 0.45 for the arcade button and 0.5 for cells and die. The colors of the players are assigned in `util/PlayerColorUtils.kt` from the order of the user ids and are not saved, so changing them is safe.

### Cell categories

| Category | `GameTypeCell` | Color |
| --- | --- | --- |
| Start | `START` | primary |
| Social | `YOUTUBE`, `TIKTOK`, `WHATSAPP`, `INSTAGRAM`, `FACEBOOK`, `TELEGRAM`, `DISCORD`, `TWITCH` | secondary |
| Published content | `OCCUPIED` | secondary |
| Chance | `CHANCE` | tertiary |
| Danger | `HACKER`, `BLOCK_CONTENT`, `BLOCK_PLAYER`, `BROKEN_ROUTER` | error |
| Protection | `VPN` | primary |
| Empty | `COMMON` | not drawn |

Each category uses the four roles of its color: for example secondary, onSecondary, secondaryContainer and onSecondaryContainer.

### Contrast

For each theme 26 text pairs are checked, all at 4.5:1 or more, and 3 graphic pairs, all at 3:1 or more. The pairs introduced by this document are checked too: neon texts, icons of the cells in the dark theme and labels of the navigation, all above 5.5:1.

- In the dark theme the neon text (wordmark, points, turn message) is primary or secondary lightened with white (55% for primary, 25–30% for secondary), with a colored shadow. The shadow is decoration: the color of the text alone is above 4.5:1.
- `outlineVariant` is at about 1.5:1 on the surfaces and is only for decorative borders. The borders needed to recognize a control, such as those of text fields and outlined buttons, use `outline` or secondary.
- The colors of the players are never used for text. The pawns have a 2.5 dp `onSurface` outline, which guarantees 3:1 even to yellow on white (1.4:1 on its own).
- Bulbs and glows are decoration and carry no information.

## Typography

There are two families, both with the OFL license, in `Cyberopoli/app/src/main/res/font/` as a Latin subset with static weights (188 KB in all). The licenses are in `Cyberopoli/app/src/main/assets/licenses/`.

- **Bungee** (`bungee_regular.ttf`) is an all-capitals sign typeface. It is only for short texts, up to three words: wordmark, large numbers, lobby code, turn message in the center of the board. Never in buttons, lists, dialogs or paragraphs. A Material `AlertDialog` takes its title from headlineSmall, which here is Bungee, so the title has to be set to titleLarge explicitly. A code with lowercase letters stays in Rubik Bold, because Bungee draws them as capitals and the lobby tells them apart.
- **Rubik** (`rubik_regular.ttf`, `rubik_medium.ttf`, `rubik_semibold.ttf`, `rubik_bold.ttf`) is for everything else.

| Style | Font | Weight | Size / line height (sp) | Letter spacing |
| --- | --- | --- | --- | --- |
| displayLarge | Bungee | Regular | 46 / 51 | 0.02 em |
| displayMedium | Bungee | Regular | 36 / 42 | 0.02 em |
| displaySmall | Bungee | Regular | 29 / 35 | 0.02 em |
| headlineLarge | Bungee | Regular | 26 / 32 | 0.02 em |
| headlineMedium | Bungee | Regular | 22 / 29 | 0.02 em |
| headlineSmall | Bungee | Regular | 19 / 26 | 0.02 em |
| titleLarge | Rubik | SemiBold | 22 / 28 | 0 |
| titleMedium | Rubik | SemiBold | 16 / 24 | 0.15 sp |
| titleSmall | Rubik | SemiBold | 14 / 20 | 0.1 sp |
| bodyLarge | Rubik | Regular | 16 / 24 | 0.5 sp |
| bodyMedium | Rubik | Regular | 14 / 20 | 0.25 sp |
| bodySmall | Rubik | Regular | 12 / 16 | 0.4 sp |
| labelLarge | Rubik | Bold | 14 / 20 | 0.1 sp |
| labelMedium | Rubik | Medium | 12 / 16 | 0.5 sp |
| labelSmall | Rubik | Medium | 11 / 16 | 0.5 sp |

The Bungee styles are at 80% of the Material 3 sizes, rounded, because its capitals look larger than mixed text of the same size. Rubik uses the Material 3 sizes. The arcade button has its own style: Rubik Bold 17/24.

- Strings are written with only the first letter in capitals (“Your turn”), even when Bungee shows them all in capitals.
- Scores, rankings and times use the tabular figures of Rubik (`fontFeatureSettings = "tnum"`), so the numbers stay aligned.
- With the text enlarged up to 200% nothing is cut: Bungee titles wrap, and components have a minimum height, not a fixed one.

## Shapes, spacing and depth

### Shapes

| Token | Radius | Where |
| --- | --- | --- |
| extraSmall | 10 dp | badges and small elements |
| small | 16 dp | text fields, menus, answer rows |
| medium | 22 dp | player chips |
| large | 28 dp | sections |
| extraLarge | 36 dp | opening panel of the Home, dialogs |
| pill (`CircleShape`) | 50% | buttons, result chips, navigation indicator, bars |

The game has shapes of its own: the board has 30 dp corners, the cells 12 dp and the die 22% of its side; avatars and bulbs are round. The normal thickness of the borders is 2 dp; the frame of the board and the cells of the path have 3 dp, pawns and die 2.5 dp.

### Spacing

The grid is 4 dp, and the values in use are 4, 8, 12, 16, 20, 24 and 32 dp.

- The margin of the screen and the space between sections are 16 dp.
- Sections have 16 dp of inner padding (20 dp for the opening panel of the Home) and 12 dp between one row and the next.
- Every element that can be tapped is at least 48 × 48 dp.

### Depth

No Material 2 shadows. Depth comes from three elements:

1. **Tonal surfaces:** the `surfaceContainer*` levels, as in Material 3.
2. **Base:** a copy of the shape under the element, moved down by 6 dp for the arcade button and by 4 dp for cells and die. Only the elements of the cabinet have it.
3. **Glow:** only in the dark theme and only on lit elements: frame of the board, arcade button, neon text.
   - Shapes use `Modifier.shadow` with `ambientColor` and `spotColor` set to primary. The colored shadow works from Android 9 (API 28): below that version the glow is left out and the border remains.
   - Text uses `TextStyle.shadow` with blur 22–26, which works on every version.

Home and Match have a radial primary glow at the top of the background, at 22% in the dark theme and at 10% in the light one. The other screens use plain `surface`.

## Icons, mascot and wordmark

### Icons and pictograms

The app uses a single variant: Material Icons Filled, from `material-icons-core` and `material-icons-extended`, which were already dependencies. The normal size is 24 dp, 20–22 dp in the buttons, 16 dp in the result chips and 44% of the side in the cells.

| `GameTypeCell` | Pictogram | | `GameTypeCell` | Pictogram |
| --- | --- | --- | --- | --- |
| `START` | `Flag` | | `TWITCH` | `LiveTv` |
| `YOUTUBE` | `SmartDisplay` | | `OCCUPIED` | `Campaign` |
| `TIKTOK` | `MusicNote` | | `CHANCE` | `QuestionMark` |
| `WHATSAPP` | `Forum` | | `HACKER` | `BugReport` |
| `INSTAGRAM` | `PhotoCamera` | | `BLOCK_CONTENT` | `Block` |
| `FACEBOOK` | `Groups` | | `BLOCK_PLAYER` | `PersonOff` |
| `TELEGRAM` | `AutoMirrored.Filled.Send` | | `BROKEN_ROUTER` | `WifiOff` |
| `DISCORD` | `Headset` | | `VPN` | `VpnLock` |

| Action (`GameAction.id`) | Resource | Pictogram |
| --- | --- | --- |
| `roll_dice` | `ic_dice` | `Casino` |
| `move_on` | `ic_move_on` | `AutoMirrored.Filled.ArrowForward` |
| `subscribe` | `ic_subscribe` | `PersonAdd` |
| `make_content` | `ic_make_content` | `Campaign` |
| `turn_pass` | `ic_skip` | `SkipNext` |
| `wait_your_turn` | `ic_stop_hand` | `HourglassTop` |

The other icons are:
- **Navigation:** `Home`, `Leaderboard`, `QrCodeScanner`, `Person`, `Settings`.
- **Top bar:** `AutoMirrored.Filled.ArrowBack`, and `ViewInAr` for the AR.
- **Dialogs and results:** `AutoMirrored.Filled.HelpOutline` for the help, `Check` and `Close` for the outcomes, `PlayArrow` for the new game.

The resources of cells and actions kept their names (`res/drawable/ic_youtube.xml`, `ic_dice.xml` and so on). Only the content changed: it is the Material path, imported from Android Studio with Vector Asset and Clip Art. This way `GameTypeCell.kt` and `GameViewModel.kt` point to the same resources and didn't change. They are drawn with `Icon` and the color of the category, never with `Image` and `ContentScale.Crop`. Every pictogram has a description for TalkBack in Italian and in English: the name of the app for the social cells and the name of the category for the others (“Chance”, “Hacker”).

### Mascot

The mascot is `res/drawable-nodpi/logo.png`, shown as a sticker:
- **Look:** it stays in color, with a 2.5 dp primary outline in both themes. In the dark theme it also has a primary glow at 10%, 7.5 dp wide. The image is neither recolored nor cropped.
- **Sizes:** 132 dp in the Home panel, 160 dp in the loading and sign-in screens, 96 dp in the empty states.
- **Drawing:** the outline is drawn once and cached with `drawWithCache`, not at every frame.

### Wordmark

“Cyberopoli” is text, not an image: Bungee headlineSmall, which shows it in capitals. In the light theme it is primary with a primary shadow at 35% (blur 8); in the dark one it is primary lightened by 55% with a primary shadow at 95% (blur 26). It appears in the bar of the Home, in the sign-in and in the loading screen.

### App icon

![The old icon, the new one and its themed version](icon.webp)

It is the only place where the mascot is cropped: at 48 dp the whole figure becomes a blot.

- **Icon:** the bust of the mascot on the primaryContainer of the dark theme (`#8C0055`). The background doesn't follow the theme of the app, like every icon. It is in `res/mipmap-anydpi/ic_launcher.xml`, and the foreground is a single image, `res/drawable-nodpi/ic_launcher_foreground.webp`.
- **Themed icon** (Android 13): top hat, mask and bow tie in a single color, chosen by the system. It is the vector `res/drawable/ic_launcher_monochrome.xml`.

## Motion

`MaterialTheme` receives `MotionScheme.expressive()`, available in Material3 1.5.0. These are the springs of the scheme:

| Spec | Damping | Stiffness | Use |
| --- | --- | --- | --- |
| `fastSpatialSpec` | 0.6 | 800 | press of the button, hop of the pawn |
| `defaultSpatialSpec` | 0.8 | 380 | landing die, dialogs, chips |
| `slowSpatialSpec` | 0.8 | 200 | large elements: board, screens |
| `fastEffectsSpec`, `defaultEffectsSpec`, `slowEffectsSpec` | 1.0 | 3800, 1600, 800 | colors and opacity, without bounce |

| Moment | What you see | How |
| --- | --- | --- |
| Roll of the die | the die spins in the center of the board, lands with a bounce and shows the number | rotation of about 600 ms, landing with `defaultSpatialSpec` |
| Movement | the pawn goes forward cell by cell with a small hop, and the cells of the path light up as it passes | one hop per cell, the last with `fastSpatialSpec`; 1.5 s in all at most |
| Arrival | the destination cell fills with its color | `defaultEffectsSpec` |
| Arcade button | the face goes down 4 dp into the base when you press it | `fastSpatialSpec` |
| Your turn | the bulbs chase each other in pairs until you roll the die | `rememberInfiniteTransition`, one step every 120 ms: each bulb flashes about two times a second, under the WCAG limit of three |
| Change of turn | the chip of the player whose turn it is lights up | `defaultEffectsSpec` |
| Dialog | it comes in growing from 0.9 with a fade | `defaultSpatialSpec` and `defaultEffectsSpec` |

With the system setting “Remove animations” (animation scale at 0) the animations go straight to the final state. This holds for all the Compose animation APIs: `animate*AsState`, `Animatable`, `updateTransition`, `AnimatedContent` and `rememberInfiniteTransition` (checked in the code of animation-core 1.13.1). Three rules follow:

- No loops written with `delay`.
- Every final state has to be enough on its own: the die shows the number, the pawn is on the destination, every other bulb is lit.
- No information goes through motion alone: the turn is written too.

## Components

### Arcade button

- **Shape:** primary pill face with a 2 dp border of primary lightened by 35%. Under it there is a pill base of primary darkened by 45%, moved down by 6 dp. Minimum height 64 dp, full width inside the margins.
- **Content:** Rubik Bold 17/24 text in onPrimary; 22 dp icon on the left, 10 dp from the text.
- **States:**
  - pressed: the face goes down 4 dp;
  - disabled: surfaceContainerHighest face, text and icon onSurface at 38%, no base and no glow;
  - keyboard focus: 3 dp ring in secondary around the face;
  - dark theme: 18 dp glow.
- **In the Match:**
  - with a single allowed action (`actionsPermitted`), the button shows that one;
  - when it isn't your turn, it stays disabled with “Wait for your turn”;
  - when there are two actions (an offer such as “Subscribe” or “Post content”, plus “End turn”), two tonal buttons of the same weight stand side by side in place of the arcade button. The game is about conscious choices, and the interface must not push towards either of the two.

### Other buttons

| Type | Component | Colors | When |
| --- | --- | --- | --- |
| Filled | `Button` | primary, onPrimary | confirm in the dialogs |
| Tonal | `FilledTonalButton` | secondaryContainer, onSecondaryContainer | alternative actions, answers to the questions |
| Outlined | `OutlinedButton` | 2 dp secondary border, secondary text | decline, cancel |
| Destructive | `Button` | error, onError | leave the match, delete the account |
| Text | `TextButton` | primary | minor actions |

All of them are pills, at least 48 dp tall, with 24 dp of horizontal padding: 16 dp if they have an icon or if two of them share a row.

### Top bar and icon buttons

- Icon buttons are 48 dp, with a 24 dp icon. The AR button is a secondaryContainer `FilledTonalIconButton` on the right of the bar, with the description “AR Mode” and its state.
- The top bar is transparent over the background:
  - **Home:** wordmark and avatar;
  - **Match:** back, the name of the app in titleLarge with the lobby code below in labelMedium onSurfaceVariant, and the AR button;
  - **other screens:** title in titleLarge.

### Navigation bar

- **Look:** surfaceContainer container without elevation, primary pill indicator with the icon in onPrimary. The label of the selected item is primary, the others onSurfaceVariant (labelMedium).
- **Items:** there are five: Home, Ranking, Scan, Profile, Settings. In Italian “Impostazioni” doesn't fit in the 82 dp of an item and becomes “Opzioni”, also as the title of the screen. In English it stays “Settings”.
- **Large text:** from 130% up the five labels don't fit in the bar. Only that of the active item is shown, and it may end with an ellipsis; the others stay in the semantics, so TalkBack still reads the name of every item.

### Sections and opening panel

- **Section:**
  - large shape, surfaceContainer, 2 dp outlineVariant border;
  - 16 dp padding, title in titleMedium, rows 12 dp apart.
- **Opening panel of the Home:**
  - extraLarge shape, surfaceContainer;
  - 2 dp border, primary in the dark theme and `ink` in the light one, 20 dp padding;
  - it holds the 132 dp mascot on the left, the greeting in titleLarge, “Internet points” in labelMedium onSurfaceVariant and the points in displaySmall secondary (neon in the dark theme, tabular figures);
  - below, the arcade button “New game” at full width.
- **Rows:** main text in bodyLarge onSurface, secondary text in bodyMedium onSurfaceVariant, chip or value on the right.
- The section took the place of `CyberopoliCard` and `CyberopoliGradientCard` (`ui/components/`): gradients are not part of the system.

### Result chips and most used apps

- **Result chip:** a pill with a 16 dp icon and text in labelLarge, padding 8 dp on the left, 12 dp on the right and 4 dp above and below. “Win” is on tertiaryContainer with `Check`; “Loss” is on errorContainer with `Close`.
- **Most used apps:** these are the apps of the phone, so no pictograms. Every row has the name in bodyLarge and the hours in labelLarge with tabular figures. Below there is a 14 dp tall pill bar, with a surfaceContainerHighest track and a secondary fill.

### Player row

- **Chips:** one per player, up to five in a single row, all of the same width. Medium shape, surfaceContainerHigh, 2 dp outlineVariant border. The player whose turn it is has primaryContainer and a 2 dp primary border.
- **Content:** round 40 dp avatar with the 20 dp pawn at the bottom right; name in labelLarge, points in labelMedium with tabular figures.
- **Enlarged text:** from 130% the chips are two per row, with the avatar next to the name and the points.
- **TalkBack:** a single description per chip, for example “Ada, points: 120, their turn”.

### 2D pawn

- **Look:** the shape of the player (hexagon, triangle, circle, diamond, square), with a 2.5 dp onSurface outline and a white highlight at 60% at the top left.
- **Size:** 40% of the side of the cell for the player whose turn it is, 34% for the others.
- **Position:** in the corners of the cell, with a 2 dp margin, and in the center for the fifth player. Everyone always keeps the same place.
- **Player whose turn it is:** they also have a glow of their color at 30%.

### 2D board

- **Container:** a square with 30 dp corners on surfaceContainerLowest. The frame is 3 dp: primary with a glow in the dark theme, `ink` in the light one.
- **Bulbs:**
  - 12 per side, with a 3.5 dp radius, in the middle of the outer ring of cells;
  - every other one is lit: the lit ones are `bulbOn` and have a glow in the dark theme; the unlit ones are `bulbOff`;
  - in the light theme the lit bulbs have an `ink` ring at 50%.
- **Cells:**
  - a tile with 12 dp corners, 4 dp from the edge of the cell; the face takes 90% of the height, and under it there is a 4 dp base in the color of the category darkened by 50%;
  - normal face: in the dark theme surfaceContainerHigh with a 2 dp border and the icon in the color of the category; in the light one the container of the category, with a 2 dp border in the color of the category and the icon in its onContainer;
  - cells of the path: the border becomes 3 dp, primary in the dark theme and `ink` in the light one;
  - destination: a face filled with the color of the category and the icon in its “on” color.
- **Center (3 × 3 cells):**
  - the die, 1.25 cells wide;
  - below, “Your turn” or “Bea's turn”, in Bungee headlineSmall secondary (neon in the dark theme), on three lines at most: the text shrinks to fit, so a long name isn't cut;
  - during your turn, when the die stops, “You rolled 4” in bodyMedium onSurfaceVariant;
  - the turn message is a live region, so TalkBack announces every change.

### Die

- **Face:** white, with corners at 22% of the side and a 2.5 dp `ink` border, tilted by −8°.
- **Base:** primary darkened by 50%.
- **Dots:** primary in the light theme, primaryContainer in the dark one.

### Game dialogs

The rules apply to `ui/screens/game/view/composables/GameDialog.kt` and `QuestionResultDialog.kt`.

- **Surface:** extraLarge shape, surfaceContainerHigh, 24 dp padding, maximum width 560 dp. If the content doesn't fit on the screen, for example with the text at 200%, the dialog scrolls instead of squeezing the answers.
- **Header:**
  - if the dialog comes from a cell, its pictogram is at the top, in a 48 dp tile with the container of the category;
  - then the title in titleLarge onSurface, centered, and the text in bodyMedium onSurfaceVariant.
- **Help:** 48 dp icon button with `HelpOutline` at the top right and a translated description.
- **Options:**
  - for a choice (accept or decline), the first option is a filled button and the second an outlined one, side by side if they fit on a row;
  - for the answers to a question, every answer is a tonal button at full width, with the text on the left, at least 56 dp tall and free to wrap;
  - the closing button is a translated string, “OK”.
- **Result of the question:**
  - the right answer is on tertiaryContainer, with `Check` and the words “Right answer”;
  - the chosen answer, if it is wrong, is on errorContainer, with `Close` and the words “Your answer”;
  - the others are on surfaceContainerHighest;
  - the rows have the small shape, and the dialog closes with a filled button.

### Other components

- **Text fields:** `OutlinedTextField` with the small shape, 1 dp outline border (2 dp primary with the focus), label in bodyLarge, errors in error with an icon. `CyberOutlinedTextField` applies this style.
- **Snackbar and indicators:** the snackbar is on inverseSurface with the small shape. Progress indicators are primary on a surfaceContainerHighest track.
- **Loading:** 160 dp mascot sticker, wordmark and linear indicator.
- **Empty states:** 96 dp mascot, a sentence that says what to do and a button to do it.

## 3D models in AR

In AR the board is the cabinet at night, and it doesn't change with the theme of the app.

### Sizes and axes

- The models are glTF, Y-up, with the transforms applied.
- **Board:**
  - it measures 7 × 7 units, one per cell, with the origin in the middle;
  - `ArBoard.kt` scales it to 0.2 m on the largest dimension, so nothing may go outside the 7 × 7 or above 7 units of height: frame and bulbs are in the outer ring, that is rows and columns 0 and 6;
  - the base stands at y = 0 and the top of the cells is at 0.4 units, that is 11.4 mm. The pawns stand there: before, they were at y = 0 and sank by 8 mm.
- **Center of the cells:** the center of the cell at row r and column c is at x = c − 3 and z = r − 3, in units of the board. `util/ARHelper.kt` uses this formula, and the pawns are children of the board: they follow it when it is moved, turned or resized.
- **Pawns:**
  - the origin is in the center of the base, and on the board they are scaled by 0.7, so 1 unit is 20 mm;
  - they are 1 unit tall (20 mm) and have a base of 0.6 units (12 mm), so four pawns fit in a 28.6 mm cell.

### Materials

The materials are glTF PBR, without textures. `baseColorFactor` takes the linear values: before, the files had sRGB values in linear fields, and the pawns came out lighter than the color of the player.

The emissive parts need two measures in the models, both in `design/blender/scripts/kit.py`:

- **The emission is not the color of the table.** In AR, SceneView applies the Filmic tone mapping, one channel at a time and in the Rec. 2020 space. With the values of the table and the emission at 2, the lime of the chance cells becomes the yellow of a player; at 1 the colors come out pastel. The script does the calculation backwards, so the color of the palette reaches the screen at 80% of its brightness. That 80% is `NEON_BRIGHTNESS`, checked on a phone by the light of a lamp.
- **The base color is a rough black metal,** which reflects nothing: otherwise the light of the room adds to the neon and washes it out.

`ARBox.kt` needs a setting too, `emissiveFollowsLightEstimate = false`: by default SceneView lowers the emission along with the light of the room, down to a fifth, and in the evening the pink of the board turned burgundy. A neon sign does the opposite.

For the same reason base and cells are almost fully metallic (metallic 0.8): as dielectrics, the reflections of the room turn them gray.

| Part | Material | sRGB color | Linear |
| --- | --- | --- | --- |
| Base of the board | metallic 0.8, roughness 0.6 | `#120B19` | (0.006, 0.003, 0.010) |
| Cells and unlit bulbs | metallic 0.8, roughness 0.5; the cells have a bevel and a base | `#2E2737` | (0.027, 0.020, 0.038) |
| Frames of start and protection, edge of the board, wordmark | emissive | `#FF3EA5` | (1.000, 0.048, 0.376) |
| Frames: social | emissive | `#1FE5FF` | (0.014, 0.784, 1.000) |
| Frames: chance | emissive | `#B4FF39` | (0.456, 1.000, 0.041) |
| Frames: danger | emissive | `#FF6A3D` | (1.000, 0.144, 0.047) |
| Bulbs, every other one | emissive | `#FFE08A` | (1.000, 0.745, 0.254) |
| Pictograms | emissive | color of the category; they are geometry, taken from the paths of `res/drawable` | |

The pawns are glossy plastic (metallic 0, roughness 0.25). They stand on an `ink` disc with an emissive ring, which has the hue of the player at full brightness.

| Player | sRGB | Linear | Head |
| --- | --- | --- | --- |
| Purple | `#6D00C0` | (0.153, 0.000, 0.527) | hexagonal prism, low and wide: from the side it must not look like the cube |
| Red | `#E50019` | (0.784, 0.000, 0.010) | cone with a triangular base |
| Green | `#00D865` | (0.000, 0.687, 0.130) | sphere |
| Yellow | `#FDD400` | (0.982, 0.658, 0.000) | stretched octahedron |
| Blue | `#008CDC` | (0.000, 0.262, 0.716) | beveled cube |

| Before | After |
| --- | --- |
| ![The old board: a white slab, with the pawns outside the cells](models/board-before.webp) | ![The new board: the cabinet at night, with the pawns in the center of the cells](models/board-after.webp) |
| ![The old pawns, all the same: those of red and yellow look purple](models/pawns-before.webp) | ![The new pawns, each with its own shape](models/pawns-after.webp) |

The images come from the emulator, with the engine and the tone mapping that SceneView uses in AR.

### Limits

- Each pawn has 5,000 triangles at most and weighs 300 KB at most, with a single mesh per file. Before, some files also held the pawns of the other colors, and yellow looked red or purple.
- The board weighs 1.5 MB at most.
- The files keep the same names, `models/{purple,red,green,yellow,blue}_pawn.glb` and `models/board2.glb`, so the paths in `PlayerColorUtils.kt` and `ArBoard.kt` don't change.

## Texts

- Sentences have only the first letter in capitals, and every new text exists in Italian and in English (`values/` and `values-it/`), including the descriptions for TalkBack.
- An action has the same name on the button, in the dialog and in the confirmation. The strings of the actions have the same name as the id (`GameBottomBar.kt` looks them up this way):

| Id | Italian | English |
| --- | --- | --- |
| `roll_dice` | Lancia il dado | Roll the dice |
| `move_on` | Spostati | Move |
| `subscribe` | Iscriviti | Subscribe |
| `make_content` | Pubblica un contenuto | Post content |
| `turn_pass` | Passa il turno | End turn |
| `wait_your_turn` | Aspetta il tuo turno | Wait for your turn |
| `new_game_button` | Nuova partita | New game |

- Error messages say what happened and how to fix it, without apologies.

## Accessibility

Every PR that touches the interface checks these points:

- Texts are at 4.5:1 or more, large text (from 24 sp, or 18.66 sp in bold) and the graphic elements that are needed at 3:1 or more.
- Every element that can be tapped is at least 48 × 48 dp.
- Icons without text, cells, pawns and die have a description in Italian and in English.
- The change of turn is announced by TalkBack (live region).
- With the text at 200% nothing is cut.
- With “Remove animations” on, every screen reaches the right final state.
- No information is left to color alone.

## How it entered the code (M1)

- `ui/theme/Color.kt`: the 48 roles of this document in place of the old colors. The medium and high contrast schemes and the `dynamicColor` parameter were removed: they existed, but `ui/navigation/Navigation.kt` didn't use them.
- `ui/theme/Type.kt`: the Bungee and Rubik families and the type scale.
  - The fonts moved from `app/src/debug/res/font/` to `app/src/main/res/font/`, and `ic_font.ttf` and `ic_font_bold.ttf` (258 KB) were deleted.
  - The OFL licenses are in `app/src/main/assets/licenses/`, so they go with the fonts in the APK, as the license asks.
- `ui/theme/Shape.kt`, a new file, with the shapes.
- `ui/theme/Theme.kt`: `MaterialTheme(colorScheme, motionScheme = MotionScheme.expressive(), shapes, typography)` and the `CompositionLocal` of `GameColors`.
- `util/PlayerColorUtils.kt`: the new colors of the players.
- The debug mockups stayed as a reference until the polish (M6), which deleted them.

## Differences from the mockups

- “Win” uses tertiaryContainer (lime) instead of primaryContainer: positive outcomes are lime and primary stays for the actions.
- Every social app has its own pictogram, while in the mockups some shared it.
- The arcade button has a minimum height, not a fixed one, to hold enlarged text.
- With two possible actions, two tonal buttons of the same weight appear.
- In Italian “Impostazioni” becomes “Opzioni”.
