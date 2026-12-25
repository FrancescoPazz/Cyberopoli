# Cyberopoli graphic audit

This document describes the interface of Cyberopoli and the 3D models of the AR mode as they were before the restyling. The [visual directions](visual-directions.md) and the [roadmap](roadmap.md) start from here. No file of the app was changed during the audit.

It is a snapshot: “today” means 8 December 2026. Most of these problems were solved by the restyling, and many of the files named here have changed or are gone.

- **Date:** 8 December 2026, code from `develop` at commit `1308fa9`.
- **Paths:** Kotlin files start from `Cyberopoli/app/src/main/java/com/unibo/cyberopoli/`. Resources and models start from `Cyberopoli/app/src/main/`.
- **Screenshots:** the ones the README had at the time, taken on 3 December 2026 on a 1080×2400 emulator at 420 dpi. They are kept in [`audit/`](audit/); those of the new interface are in `docs/screenshots/`.

<p>
<img src="audit/login.webp" width="160" alt="Login, light theme">
<img src="audit/lobby.webp" width="160" alt="Lobby, light theme">
<img src="audit/board.webp" width="160" alt="Match, light theme">
<img src="audit/dark.webp" width="160" alt="Match, dark theme">
<img src="audit/chance.webp" width="160" alt="Chance question">
</p>

## In short

1. The code is healthy. Build, 93 tests, lint, ktlint and detekt pass. The problems are about looks: against Material 3 the app scores 36 points out of 100 (section 2.1).
2. There is a theme, but it doesn't lead the screens. The Nunito font is applied to a single text style. There are no shared shapes or spacing. Cards and buttons use Material 2 shadows, and the screens hold 14 hand-written colors.
3. Nine color pairs in use today are below the WCAG AA threshold, including the Logout button and the borders of the text fields. In the legend, in the light theme, the green and yellow dots of the players almost disappear (1.45:1 and 1.23:1). Purple and blue get mixed up with all three simulated types of color blindness.
4. During a match the state of the game can't be seen. The die comes out only as text in a dialog. The current turn doesn't appear anywhere: the state reaches the screen, but no component draws it. The pawns jump from one cell to another. The main action, “Roll Dice”, is a purple item in the bar at the bottom.
5. The AR pawns have to be redone. They are all the same chess pawn taken from Sketchfab, with 31,744 triangles against a budget of 5,000. Three files out of five also hold the pawns of the other colors, on top of each other: the yellow one has four, for 127,000 triangles. From the figures of the model they are 7–12 mm off center and sunk 8 mm into the board. To be confirmed on a phone with ARCore.
6. The 3D board is right and light: it follows `BoardConfig.kt` cell by cell and has 252 triangles. But it is a flat slab with the same mixed icons as the 2D board.
7. The APK holds files that are never read at runtime: two `.blend`, two unused models and the source textures, about 1.3 MB compressed. There are also six 2000×2000 px avatars (6.7 MB) shown at 80 dp at most.

## 1. Baseline

Command: `./gradlew testDebugUnitTest lintDebug ktlintCheck detekt assembleDebug`. Tests, lint and detekt were run again with `--rerun` to rule out cached results.

| Check | Result |
| --- | --- |
| `testDebugUnitTest` | 93 tests, no failures |
| `lintDebug` | 0 errors, 76 warnings: 50 unused resources (47 strings, 2 drawables, 1 mipmap), 7 `IconLocation` (the six avatars and the logo are in `drawable/`, without a density), 5 `IconDuplicates`, 5 `LocalContextResourcesRead`, 3 `NewerVersionAvailable`, 2 `ConfigurationScreenWidthHeight`, 1 `OldTargetApi`, 1 `ObsoleteSdkInt`, 1 `MonochromeLauncherIcon`, 1 `CredentialManagerMisuse` |
| `ktlintCheck` | ok |
| `detekt` | ok, baseline unchanged (43 entries) |
| `assembleDebug` | ok, 103 MB debug APK |

The debug APK says nothing about the size in the store, because it holds 4 architectures and code that is not minified. It does show what weighs the most:

| Part | MB, compressed |
| --- | --- |
| Native libraries (SceneView, Filament, ARCore; 4 architectures) | 50.4 |
| Code (debug dex) | ≈34 |
| `res/`, of which 6.7 MB for the avatars alone | 7.7 |
| `assets/models/` | 4.4 |
| SceneView materials and environments | 2.9 |

## 2. Theme and visual identity

### 2.1 Material 3 score

Measured with the audit procedure of the `material-3` skill, on 10 categories.

| Category | Points | State | Main reason |
| --- | --- | --- | --- |
| Color | 4/10 | warning | Complete scheme, but 14 hand-written colors, accents used without a rule and contrast below AA |
| Typography | 2/10 | poor | A single custom style, Nunito and Roboto mixed, fixed sizes outside the scale |
| Shape | 3/10 | poor | No `Shapes` in the theme, five different radii written by hand |
| Elevation | 3/10 | poor | Material 2 shadows on cards and buttons |
| Components | 5/10 | warning | M3 components, but `NavigationBar` used for actions, duplicated buttons and cards inside cards |
| Layout | 4/10 | warning | Portrait only, no spacing scale, a lot of empty space |
| Navigation | 5/10 | warning | Titles not translated, Settings in two bars, wrong icon for Scan |
| Motion | 1/10 | poor | No animation beyond the default ones of the components |
| Accessibility | 4/10 | warning | Contrast below AA, players told apart only by color, texts not translated |
| Theme | 5/10 | warning | Working light/dark/system choice, but contrast schemes never used, white flash at launch, icon without a themed version |
| **Total** | **36/100** | | |

### 2.2 Color

The dark scheme uses green `#00FF00`, cyan `#00FFFF` and magenta `#FF00FF` on black `#0A0A0A`, with gray surfaces from `#1A1A1A` to `#2C2C2C`. The light scheme uses `#008000`, `#008080` and `#800080` on the grays `#F5F5F5` and `#E0E0E0`.

- The light theme is a dull copy of the dark one. The surfaces are mid gray and the brand can hardly be seen, as the login screenshot shows.
- The accents have no fixed roles. Magenta (`tertiary`) marks the selected item of the bottom bar, the section titles of the Home, the text of the main buttons (`AuthButton`, `ProfileButton`) and the game actions. Green (`primary`) is used for other titles and other buttons.
- The screens hold 14 hand-written colors: `Color.Red` for the asterisk of the required fields and for the AR reticle, `Color.Green`/`Color.Red` for the answers, `Color.Gray` for the borders of the cells, `Color.White`/`Color.Black` and the three colors of the podium (`Top3RankingSection.kt:21-23`).
- In the dark theme `inverseOnSurface` is the same as `inverseSurface` (contrast 1:1, `ui/theme/Theme.kt:35`). It doesn't show today because the app uses Toasts, but the text of a Snackbar would be invisible.
- In the dark theme `surfaceContainerHigh` and `surfaceContainerHighest` have the same value (`ui/theme/Color.kt:47-48`).
- The medium and high contrast schemes take about 300 lines between `Color.kt` and `Theme.kt`, but are never used: `contrastLevel` isn't passed anywhere (`ui/navigation/Navigation.kt:60`). The high contrast light scheme also lacks `onTertiaryContainer`.
- The dynamic color branch returns the fixed schemes anyway (`Theme.kt:258`). Keeping dynamic color off is right, because it preserves the colors of the brand; but the branch is dead code.
- The background of the board uses `secondaryContainer`, a blue-green (`#B0E0E0` light, `#005B5B` dark) that appears nowhere else.
- The XML theme is `Theme.AppCompat.Light.NoActionBar` without a window background (`res/values/themes.xml`). A white flash shows at launch in the dark theme too. The SplashScreen API is missing.
- The background of the app icon (`#051726`, midnight blue) is not in the palette.

### 2.3 Contrast (WCAG AA)

The thresholds are 4.5:1 for text and 3:1 for borders and graphic elements. The surfaces of the dialogs are computed with the tonal elevation formula of Material 3 (8 dp).

| Theme | Where | Colors | Contrast | Result |
| --- | --- | --- | --- | --- |
| light | Logout button | `#F5F5F5` on `#FF4000` | 3.22:1 | below |
| light | “Loss” text in the history | `#FF4000` on `#D6D6D6` | 2.41:1 | below |
| light | Border of the text fields | `#A0A0A0` on `#F5F5F5` | 2.40:1 | below |
| light | Title of the game dialogs | `#008000` on `#C5D5C5` | 3.35:1 | below |
| light | Border of the cells | `#888888` on `#B0E0E0` | 2.46:1 | below |
| dark | Logout button | `#F5F5F5` on `#FF4000` | 3.22:1 | below |
| dark | Border of the text fields | `#404040` on `#0A0A0A` | 1.91:1 | below |
| dark | “My rank” card | `#B0FFB0` on `#008000` | 4.35:1 | below (and there is a gradient on top) |
| dark | Border of the cells | `#888888` on `#005B5B` | 2.24:1 | below |
| dark | Snackbar (not used today) | `#F5F5F5` on `#F5F5F5` | 1.00:1 | latent |
| light | Text of the green buttons | `#F5F5F5` on `#008000` | 4.71:1 | ok, just |
| light | Game actions in magenta | `#800080` on `#E0E0E0` | 7.14:1 | ok |
| dark | Green titles | `#00FF00` on `#0A0A0A` | 14.43:1 | ok |
| dark | Game actions in magenta | `#FF00FF` on `#232323` | 5.01:1 | ok |

### 2.4 Typography, shape, elevation, motion

- **Typography.** `Typography` customizes only `bodyLarge`, with Nunito SemiBold (`res/font/ic_font.ttf`); Nunito ExtraBold (`ic_font_bold.ttf`) comes in only when that text is bold. All the other styles stay in Roboto, so the same screen mixes two fonts: in the login the fields are in Nunito, tabs and buttons in Roboto. Outside the type scale there are five fixed sizes (from 15 to 24 sp), plus the 3D text at 48 sp. The names `ic_font*` don't say that this is Nunito.
- **Shape.** The theme has no `Shapes`. There are 16 `RoundedCornerShape` written by hand with five different radii (8, 10, 12, 16 and 20 dp), plus the default pills of the buttons.
- **Elevation.** Cards have shadows from 1 to 6 dp and buttons from 4 to 8 dp, as in Material 2. Tonal elevation appears only in the dialogs, where the green tint lowers the contrast of the title to 3.35:1.
- **Motion.** The UI code has no animation at all (`animate*AsState`, `AnimatedVisibility`, `AnimatedContent`, `Crossfade` or infinite transitions); only the Material components move, on their own. The system setting “Remove animations” is respected today because there is nothing to remove. M4 will have to keep respecting it.
- **Spacing.** There is no scale. Paddings go from 1 to 32 dp, with cases like `padding(bottom = 140.dp)` in `ARBox.kt:168`.

### 2.5 Identity: mascot, logo, icon

- The mascot is a photorealistic image: a gentleman with a top hat, a white mask and a mustache (`res/drawable/logo.png`, 500×500). The login shows it at 250 dp, about 656 px at 420 dpi, so it is enlarged and looks soft. The photographic style clashes both with the flat neon UI and with the clip-art icons of the board.
- There is no wordmark. “CYBEROPOLI” is a `Text3D` (`ui/screens/auth/view/composables/Text3D.kt`) in the bold system font, green with an offset magenta shadow, and it covers the legs of the mascot.
- The Figma mockup (`docs/mockups/Cyberopoli.fig`, grayscale wireframes) followed a different and more consistent idea: the mascot on a printed circuit pattern, stencil lettering, midnight blue buttons. It is a good starting point for Phase 3.
- The app icon is the photo of the mascot on a very busy science fiction background: at the size of an icon it can't be read. The monochrome layer for the themed icons of Android 13+ is missing (lint warning `MonochromeLauncherIcon`).
- To keep in mind for Phase 3: the mascot recalls both the Monopoly man and the Guy Fawkes mask, and the board uses the real logos of the social networks. Evolving the mascot is the chance to make it more recognizable as a character of Cyberopoli. Whether to keep the real logos or move to pictograms of its own is a choice to make together with the visual directions.

## 3. Screens

### Launch and loading

`MainActivity.kt`, `ui/screens/loading/view/LoadingScreen.kt`

- At launch the window is white in the dark theme too (section 2.2).
- `LoadingScreen` shows a spinner with the word “Loading”, with nothing of the brand. It is also placed inside other screens (Home, Profile, Lobby, Match), so the loading states look different from each other. The Ranking has its own spinner and, if the list is empty, shows it forever (`RankingScreen.kt:44-60`).
- Immersive mode is on in every screen (`MainActivity.kt:37-56`): status bar and navigation bar stay hidden in forms and settings too.

### Sign in (login, sign-up, guest)

`ui/screens/auth/view/`, screenshot [login](audit/login.webp)

- The title in the top bar is “Auth”. `TopBar` looks for a string with the same name as the route, but no string is called “Auth”, “Home” and so on (`ui/components/AppBar.kt:55-68`). So every screen shows the English name of the route, in Italian too. The special color meant for Auth never comes on either, because the full route is compared with the string “Auth” (`AppBar.kt:79`).
- The main button, “LOGIN”, looks secondary: `AuthButton` has an almost white background in the light theme (almost black in the dark one), magenta text and an 8 dp shadow (`AuthButton.kt:29-38`). The same component is used for the actions of the Lobby.
- The 3D text covers the mascot, and the mascot is enlarged beyond its resolution.
- The fonts are mixed: fields in Nunito, tabs and buttons in Roboto. The asterisk of the required fields is `Color.Red` (`ui/components/CyberOutlinedTextField.kt:44`). Errors appear as Toasts (`AuthScreen.kt:78`), which disappear and are not tied to the wrong field.
- On tall screens the lower half stays empty.

### Home

`ui/screens/home/view/`. There is no screenshot, because the Home needs a registered account.

- The welcome card has a green → cyan → magenta gradient at 60/40/20% under `onSurface` text (`ui/components/CyberopoliGradientCard.kt:25-30`), so the contrast changes along the card. The same gradient comes back in the Profile.
- The “Play Now” card holds a single button (`PlayActionsCard.kt`). It is the main action of the app, but it has the same visual weight as the other cards.
- The section titles are magenta and the cards have shadows. The items of the match history read like a form to fill in: “Matches – date”, “Internet points: N”, “Result: Win” (`MatchHistoryItem.kt`).
- The bars of the most used apps are the default `LinearProgressIndicator`: they work, but have no character.

### Scan

`ui/screens/scan/view/`

- The title is repeated: in the top bar (“Scan”, not translated) and right below as a `Text3D`.
- The camera preview is a fixed 300 dp square with a green border (`QRCodeScanner.kt:95-98`). There is no frame to guide the aim and no torch.
- “Enter” and “Enter with random code” are two filled buttons with the same weight. “Enter” is disabled when the usage access permission is missing, without saying why (`ScanScreen.kt:189`).

### Lobby

`ui/screens/lobby/view/`, screenshot [lobby](audit/lobby.webp)

- The lobby code, which is what the other players need, is the least visible thing: a line of normal text (“Lobby code: AS03PH”), with no way to copy or share it.
- For each player there is only the name and a small “Ready” or “Waiting”. Neither the avatar nor the color the player will have in the match is shown.
- The three buttons “Not ready”, “Exit” and “Start” are identical (`LobbyActions.kt:34-51`): leaving and starting look the same.
- The middle of the screen stays empty.
- The count uses `members.size` while the list removes duplicates (`LobbyContent.kt:36,43`), so the two numbers may differ.

### Match: 2D board

`ui/screens/game/view/`, `ui/components/GameBottomBar.kt`, screenshots [board](audit/board.webp), [dark](audit/dark.webp), [subscribe](audit/subscribe.webp)

- The main action is hidden. “Roll Dice” and “Pass turn” are items of a `NavigationBar` (`GameBottomBar.kt:40-79`), a component made to move between screens. The text is magenta and long labels are cut (“Subscribe to the so…”).
- The die doesn't appear on screen: the number comes as text in a dialog.
- Nobody can see whose turn it is. `currentTurnIndex`, `diceRoll` and `startAnimation` reach `GameParams`, but no component reads them (`ui/screens/game/viewmodel/GameParams.kt:20-28`).
- The pawns are 20 dp avatars inside a colored 24 dp circle in the corner of the cell (`CellOccupants.kt:37-56`). Those 2 dp of color are the only way to tell the players apart. When they move, the pawns jump straight to the new cell.
- The board is a blue-green square with a 12 dp margin and gray 2 dp borders (`Color.Gray`, contrast 2.46:1 and 2.24:1). The 3×3 square in the middle is empty. The icons have different styles: real logos (TikTok, Facebook, YouTube, WhatsApp), a clip-art star, a spy hat, a no-entry sign, a router, a VPN monitor, a checkered flag. They are also cropped with `ContentScale.Crop`.
- The score appears twice: in the legend (“60 pts”, not translated) and in the row “Internet points: 60”. The filled green “AR Mode” button competes with the main action.
- In the dark theme the neon green AR button and the magenta actions on gray clash.

### Game dialogs

`GameDialog.kt`, `QuestionResultDialog.kt`, `LoadingQuestionDialog.kt`, screenshots [chance](audit/chance.webp), [subscribe](audit/subscribe.webp), [hacker](audit/hacker.webp)

- Every option is a filled green button: “Accept” and “Decline” are identical. The answers of the quiz are four filled pills with centered text on several lines (`GameDialog.kt:100-109`).
- The title is centered with a 32 dp margin on each side, to leave room for the help icon. The result is odd line breaks, like the indented “Distracted / Conversation” in the [hacker](audit/hacker.webp) screenshot (`GameDialog.kt:70-78`).
- The surface has a green tint and the title is green: in the light theme the contrast is 3.35:1.
- The dialog doesn't show the icon or a picture of the event (hacker, chance, VPN…), even though the icons already exist.
- In `QuestionResultDialog` right and wrong answers differ only by `Color.Green` and `Color.Red` (`QuestionResultDialog.kt:61-72`), without a tick or a cross. To those who can't tell red from green the two answers look the same.
- “OK” and “Help” are written in the code. The help button is 24 dp wide (`GameDialog.kt:80-90`).

### AR mode

`ui/screens/ar/view/ARBox.kt`, `Reticle.kt`, `GameContent.kt:63-100`. There are no screenshots, because the emulator doesn't have ARCore.

- There is no guidance. `ARBox` records `trackingFailure` but never shows it (`ARBox.kt:61,109`), so the user never sees messages like “move the phone”.
- The reticle is a red cross written by hand (`Reticle.kt:30-36`). “Place the board” is a FAB with text inside and `padding(bottom = 140.dp)` (`ARBox.kt:163-174`). The arrow to close is white and has the English description “Close AR Mode” (`GameContent.kt:81-85`).
- To leave AR you press a button called “AR Mode”, because the same row is reused (`GameContent.kt:94-97`).
- Pawns on the same cell overlap in the same spot, and they don't move with an animation. The problems of the models are in section 5.

### Ranking

`ui/screens/ranking/view/`. There is no screenshot.

- The podium uses the system emoji (🥇👑, 🥈, 🥉) and hand-written gold, silver and bronze with black text (`Top3RankingSection.kt:21-23`, `PodiumSlot.kt:114`). “Top 3”, “pt” and the “5#” format are written in the code.
- Every row is a card inside a card, with dividers between one card and the next (`RankingListCard.kt`, `RankingListItem.kt`): three frames one inside the other.
- All the rows are in a scrolling `Column` instead of a lazy list, and each one loads a 2000 px avatar (section 6).
- With an empty list the spinner stays forever.

### Profile

`ui/screens/profile/view/`

- At the top there is the same rainbow gradient as in the Home. “Change avatar” has the camera icon, but it actually moves to the next of the six built-in avatars (`ProfileHeader.kt:57-67`, `util/AvatarUtils.kt:46-51`).
- The edit section puts a card inside another card with double padding (32 dp in all), and it opens and closes with the buttons “Edit Profile” / “Hide” (`EditProfileSection.kt:78-118`). The icons of the result dialogs have English descriptions. “N/A” is written in the code (`GameStatisticsSection.kt:62`).
- The 2×2 grid of the statistics is well structured, but looks generic.

### Settings

`ui/screens/settings/view/`, screenshot [instructions](audit/instructions.webp)

- The theme rows are well made: 56 dp tall, selectable as a whole, with `Role.RadioButton`. They can be the model for the other lists. In the language section, instead, only the circle can be tapped, not the label (`LanguageSection.kt:32-41`).
- The rules of the game are in a nine-page `AlertDialog`, with emoji in the titles: a lot of text for a dialog.
- The Logout button is red with an 8 dp shadow and a contrast of 3.22:1.
- The dividers use `outline` instead of `outlineVariant`.

### Navigation and bars

`ui/components/AppBar.kt`

- Settings appears twice: in the bottom bar and as an icon in the top bar.
- The Scan icon is `Icons.Filled.Image` (a photograph), the Ranking one is `AutoGraph`.
- The selected item is magenta with an indicator at 20%. The others use `onBackground`.
- The top bar is gray (`surfaceContainerHighest`) on every screen.

## 4. Accessibility and languages

### Player colors

The colors come from `util/PlayerColorUtils.kt`. In the legend they are 16 dp dots and, being graphic elements, they need at least 3:1 against the background.

| Player | On the light legend `#D0D0D0` | On the dark legend `#202020` |
| --- | --- | --- |
| purple `#6200EA` | 5.03:1 | 2.10:1 |
| red `#D50000` | 3.56:1 | 2.97:1 |
| green `#00C853` | 1.45:1 | 7.28:1 |
| yellow `#FFAB00` | 1.23:1 | 8.59:1 |
| blue `#2962FF` | 3.18:1 | 3.32:1 |

Simulating color blindness (Machado et al. 2009, full severity), these pairs become hard to tell apart (ΔE < 25): purple/blue for all three types, green/yellow for protanopia, red/green for deuteranopia. Today color is the only thing that tells the players apart, both in 2D and in AR.

### Texts not translated

The EN and IT strings are aligned (577 keys each, none missing). But some texts are still written in the code, and show in English in the Italian app:

- the titles of the top bar (names of the routes, `AppBar.kt:55-68`);
- “OK” in six places (`GameDialog.kt:49,116`, `QuestionResultDialog.kt:94`, `GameScreen.kt:71,112,181`, `SettingsScreen.kt:159`);
- “pts” and “pt” (`PlayerLegend.kt:70`, `MyRankingPositionCard.kt:102`, `PodiumSlot.kt:96`, `RankingListItem.kt:108`), “Top 3”, “N/A”;
- the TalkBack descriptions “Logo”, “Close AR Mode”, “Help”, “Error Icon”, “Success Icon”;
- the names of the cells read by TalkBack, which come from the English titles of `BoardConfig.kt` (`GameCell.kt:35`).

### Other

- Text size: the buttons have fixed text at 18 sp, the 3D text is at 48 sp and the labels of the game bar are on a single line and already cut. With a larger system text (1.3×–2×) something will probably be cut or overflow. To be checked with screenshots in M3.
- Touch targets: fine overall. Material components respect the 48 dp and Compose widens the area of small targets by itself. But the help icon of the dialogs still looks 24 dp wide.
- Errors shown with Toasts: TalkBack announces them, but they disappear and are not tied to the field that caused the error.

## 5. 3D models

### 5.1 Statistics

Data from `npx @gltf-transform/cli@4.5.1 inspect`. Structure and materials were read straight from the JSON of the files. All the models are Y-up, without animations and without compression extensions.

| File | Size | Triangles | Vertices | Materials | Textures | Extent (units) | Used |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `board2.glb` | 172 KB | 252 | 256 | 12, 11 of them textured | 11 PNG 512×512: 150 KB on disk, about 15 MB on the GPU | 7 × 0.22 × 7, origin in the middle | yes (`ARBox.kt:47`) |
| `board.glb` | 436 KB | 252 | 256 | 15 | 14 PNG | as above | no |
| `chess_pawn.glb` | 771 KB | 31,744 | 16,164 | 1 | none | 0.79 × 1.58 × 0.79 | no |
| `blue_pawn.glb` | 771 KB | 31,744 | 16,164 | 1 | none | as above | yes |
| `green_pawn.glb` | 580 KB | 31,744 | 16,164 | 1 | none | as above | yes |
| `purple_pawn.glb` | 969 KB | 63,488 | 32,328 | 2 | none | as above | yes |
| `red_pawn.glb` | 1.36 MB | 95,232 | 48,492 | 3 | none | as above | yes |
| `yellow_pawn.glb` | 1.75 MB | 126,976 | 64,656 | 4 | none | as above | yes |

### 5.2 Pawns

![The five pawns: same shape, only the color changes](audit/pawn-lineup.webp)

- Every color uses the same chess pawn taken from Sketchfab (“Pawn.stl”). Color is the only difference between the players, with the color blindness problems of section 4.
- Three files also hold the pawns of the other colors. `purple_pawn.glb` holds green and purple, `red_pawn.glb` green, purple and red, `yellow_pawn.glb` all four. The copies have the same transform, so the surfaces match pixel by pixel. The color you see depends on the order Filament draws them in: the wrong color or some flicker may show, to be checked on a phone. In any case the cost doubles or quadruples. A five-player match draws 11 pawns, that is 349,184 triangles, against a budget of 25,000 for M5 (5 × 5,000).
- The colors were written as sRGB values in the `baseColorFactor` field, which is linear. So Filament shows them lighter than the colors of the UI. Yellow has a different hue too: `#FACC2E` instead of `#FFAB00`.

  | Player | Color in the UI | Color shown in AR (about) |
  | --- | --- | --- |
  | green | `#00C853` | `#00E59B` |
  | purple | `#6200EA` | `#A700F6` |
  | red | `#D50000` | `#EC0000` |
  | yellow | `#FFAB00` | `#FDE776` |
  | blue | `#2962FF` | `#70A7FF` |

- The materials don't match each other. Green has metallic 0.70 and roughness 1.0 (dull metal), the others metallic 0.42 and roughness 0.22 (shiny). None has an emissive part.
- `blue_pawn.glb` was edited with gltfeditor.com: it holds a matrix with values around 1e-9 and the extension `KHR_node_visibility`, which it doesn't need.
- The base of the pawn is 1.7 mm below the origin, at the scale used in AR.

### 5.3 Board

- `board2.glb` matches `data/models/game/BoardConfig.kt` on all 16 cells of the path. The check was made triangle by triangle, assigning every tile to its cell of the 7×7 grid.
- The origin is in the middle and the vertical axis is Y. Each cell measures 1 unit and the top of the tiles is at 0.217 units, that is 6.2 mm in AR.
- It looks like a flat slab. The light gray base (`Material.001`) has no texture. The black ring of the path carries the same mixed icons as the 2D board. The 3×3 center and the outer edge are empty. There are no bevels, no lights and nothing of the brand.
- The textures are 512×512 per tile. A 2.9 cm tile seen from 30–50 cm takes about 100–150 px on the screen, so 256×256 is enough. Putting the textures in a single atlas would turn the 11 textured materials into one.
- `board.glb` is an earlier version, with 15 materials including Twitch, Telegram, Discord and Instagram, and it isn't used.

### 5.4 Placement in AR (`util/ARHelper.kt`)

`ARBox` scales the board to 0.2 m. In the source of SceneView 4.79.0, `scaleToUnitCube` uses the largest dimension (7 units), so the scale is 0.2/7 per unit, and `centerOrigin` is `null`, so the model isn't centered again. The pawns are placed at the offsets of `ARHelper.kt`, with scale 0.02 and `y = 0`. From these data the center of the cell (row r, column c) is at x = (c − 3) · 28.57 mm and z = (r − 3) · 28.57 mm. The offsets written in the table are shifted from these centers:

| Cell | (row, col) | Center from the model (mm) | `ARHelper.kt` (mm) | Error x, z (mm) | Total error (mm) |
| --- | --- | --- | --- | --- | --- |
| 8 | (1,1) | −57.1, −57.1 | −66.0, −65.2 | −8.9, −8.1 | 12.0 |
| 9 | (1,2) | −28.6, −57.1 | −36.8, −65.2 | −8.2, −8.1 | 11.5 |
| 10 | (1,3) | 0.0, −57.1 | −7.5, −65.2 | −7.5, −8.1 | 11.0 |
| 11 | (1,4) | +28.6, −57.1 | +21.7, −65.2 | −6.8, −8.1 | 10.6 |
| 12 | (1,5) | +57.1, −57.1 | +51.0, −65.2 | −6.2, −8.1 | 10.1 |
| 15 | (2,1) | −57.1, −28.6 | −66.0, −36.0 | −8.9, −7.4 | 11.5 |
| 19 | (2,5) | +57.1, −28.6 | +51.0, −36.0 | −6.2, −7.4 | 9.6 |
| 22 | (3,1) | −57.1, 0.0 | −66.0, −3.0 | −8.9, −3.0 | 9.4 |
| 26 | (3,5) | +57.1, 0.0 | +51.0, −3.0 | −6.2, −3.0 | 6.9 |
| 29 | (4,1) | −57.1, +28.6 | −66.0, +24.0 | −8.9, −4.6 | 10.0 |
| 33 | (4,5) | +57.1, +28.6 | +51.0, +24.0 | −6.2, −4.6 | 7.7 |
| 36 | (5,1) | −57.1, +57.1 | −66.0, +51.0 | −8.9, −6.2 | 10.8 |
| 37 | (5,2) | −28.6, +57.1 | −36.8, +51.0 | −8.2, −6.2 | 10.2 |
| 38 | (5,3) | 0.0, +57.1 | −7.5, +51.0 | −7.5, −6.2 | 9.7 |
| 39 | (5,4) | +28.6, +57.1 | +21.7, +51.0 | −6.8, −6.2 | 9.2 |
| 40 | (5,5) | +57.1, +57.1 | +51.0, +51.0 | −6.2, −6.2 | 8.7 |

- The shift goes from 6.9 to 12.0 mm, that is from 24 to 42% of a cell, and it is always towards −x and −z. The step is wrong too: 29.25 mm in x instead of 28.57.
- The pawns sink into the board. The top of the board is at 6.2 mm and the base of the pawn at −1.7 mm, so 7.9 mm of the pawn (a quarter of its 31.6 mm) stay inside the slab.
- These numbers come from the model and the code, not from a measure on a phone. To see them, the scene was rebuilt in Blender with the same scales and the same offsets. The white dots mark the computed centers:

![From above: the pawns stand towards the top left corner from the center of the cells (white dots)](audit/ar-replica-top.webp)

![From a low angle: the bases of the pawns end up inside the slab of the board](audit/ar-replica-low.webp)

### 5.5 `.blend` files in `assets/models/`

- `board.blend` (1.18 MB, saved with Blender 5.1) is the source of `board2.glb`: it holds a single `Plane` mesh of 252 triangles and 15 material slots, 12 of them used. It takes the textures from the relative folder `//cells_img/`, which is why `cells_img/` is in the assets. Six more images point to a personal Download folder and are missing.
- `board.blend1` is the backup copy that Blender makes by itself, from an earlier save.
- The pawns have no `.blend` source.
- Both `.blend` files and `cells_img/` end up in the APK without being read at runtime.

## 6. Unused files and size

| File | Size on disk | Size in the APK | State |
| --- | --- | --- | --- |
| `assets/models/board.glb` | 436 KB | 380 KB | not used |
| `assets/models/chess_pawn.glb` | 771 KB | 360 KB | not used |
| `assets/models/board.blend` | 1.18 MB | 210 KB | source, not read at runtime |
| `assets/models/board.blend1` | 1.18 MB | 210 KB | Blender backup |
| `assets/models/cells_img/` (11 PNG) | 151 KB | ≈150 KB | textures of the `.blend`, not read at runtime |

Taking them out of the assets saves about 1.3 MB compressed. The new pawns planned for M5 (300 KB each at most, without duplicated copies) take away another 2 MB or so.

- **Avatars.** They are six 2000×2000 px PNG, 6.7 MB in all in the APK, shown at 80 dp at most (about 210 px at 420 dpi). From Android 9 on, each takes 2000×2000×4 bytes ≈ 15 MiB in memory, and the Ranking, where all six can appear, reaches about 92 MiB. On Android 8.0–8.1, which `minSdk 26` includes, images in `drawable/` without a density are enlarged while decoding: at 420 dpi they become 5250 px, that is 105 MiB. That is over the 100 MiB that Android agrees to draw, so it may crash. To be checked. The solution is to save them in `drawable-nodpi/` as 512 px WebP. Lint already reports it with `IconLocation`.
- **Logo.** `logo.png` (500×500) is in `drawable/` too, and is shown enlarged at 250 dp.
- **Unused resources reported by lint:** 47 strings, the two XML drawables of the icon template (`ic_launcher_background`, `ic_launcher_foreground`) and the mipmap `ic_launcher_round`.

## 7. What already works

- Build and checks are green, and the EN/IT strings are aligned.
- The base is Material 3: `MaterialTheme` with complete light and dark schemes and a Light/Dark/System choice in the settings. Dynamic color is off, so the colors of the brand stay.
- Edge-to-edge is on and every screen uses `Scaffold`.
- The theme rows of the settings have the right semantics and can be a model.
- `board2.glb` has the right layout, is light, centered and Y-up.
- `PlayerColorUtils` gives the same colors on every device, because it sorts the players by id.
- There are no custom animations to correct: when they come, they can be made the right way from the start.

## 8. Priorities for the roadmap

This is a proposal: the final split is decided in Phase 4.

| Problem | Suggested milestone |
| --- | --- |
| A real theme: complete typography, shapes, spacing scale, fixed roles for the accents, AA contrast, fix of `inverseOnSurface`, decision on the contrast schemes, window background and splash | M1 |
| Components: a single set of buttons (main, secondary, destructive) in place of `AuthButton` and `ProfileButton`, cards without shadows, game dialogs with a hierarchy between the options and the icon of the event, a bar for the game actions in place of `NavigationBar`, translated titles in the top bar | M2 |
| Screens: login (wordmark and main button), home, lobby (prominent code, player colors), ranking (lazy list, podium), profile, settings, scan, loading. Optimized avatars and logo and untranslated texts, screen by screen | M3 |
| 2D board: visible die, current turn, pawns recognizable without color too, animated moves, consistent icons. AR interface: tracking guidance, reticle, buttons | M4 |
| Models: new pawns (≤5k triangles, ≤300 KB, a different shape for each color, correct linear colors, an emissive accent), a board with an identity, offsets computed from the grid, `.blend` and unused files out of the assets | M5 |
| Adaptive icon with a monochrome layer, polish, README EN/IT | M6 |

## Method and limits

- **Code:** every file of `ui/` and `util/` was read, plus `MainActivity.kt`, the resources and the manifest.
- **Screenshots:** the ones of the README, which cover what a guest sees. Home, Profile and Ranking need a registered account and were judged from the code alone. AR was judged from the code and the models, because the emulator doesn't have ARCore.
- **Models:**
  - `gltf-transform inspect` for the statistics;
  - JSON and buffers of the GLB files read directly for structure, colors and layout of the cells;
  - renders made with Blender 5.3 in the background, importing the GLB files with the same scales and offsets as `ARBox.kt` and `ARHelper.kt`;
  - behavior of SceneView checked on the source of the tag `v4.79.0` (`ModelNode.scaleToUnitCube`, `centerOrigin`).
- **Contrast:** WCAG 2.x formula. Color blindness was simulated with Machado et al. 2009 at full severity, taking pairs with ΔE76 < 25 as hard to tell apart.
- **To be checked on a phone:** the position of the pawns in AR and the flicker of the overlapping copies, the crash risk of the avatars on Android 8.0–8.1 and the behavior with a larger system text.
