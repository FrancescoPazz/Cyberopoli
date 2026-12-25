# Cyberopoli graphic roadmap

**Status: finished.** All seven milestones were merged into `develop` between 8 and 10 December 2026, and the new interface is in version 1.1. The document is kept as the record of the plan: “today” means the app before the restyling, the versions are those of that time, and some names have changed in the code since then.

This roadmap splits the restyling into seven milestones, from M0 to M6. Each milestone is a branch that starts from an updated `develop` and becomes a PR towards `develop`. The values (colors, fonts, sizes, texts) come from the [design system](design-system.md), which remains the source: if a value has to change during the work, that document is updated first. The starting problems are described in the [audit](audit.md), and the split into milestones follows its section 8.

- **Goal:** bring the whole app to the Arcade direction, in the light and dark themes, without changing the rules of the game.
- **How:** the theme (M1) brings colors, fonts, shapes and motion to the whole app. The components (M2) use the theme, the screens (M3) and the match (M4) use the components, the AR models (M5) follow the same colors. M0 photographs the screens before any change, M6 closes the work.
- **Technologies:** Kotlin 2.4.21, AGP 9.5.3, Compose BOM 2026.12.00 with Material3 1.5.0, Material Icons 1.7.8, Robolectric 4.18.1, Roborazzi 1.81.0 (the only new dependency), Blender 5.3 in the background.
- **Paths:** as in the design system. The tests are in `Cyberopoli/app/src/test/java/com/unibo/cyberopoli/`, and the Gradle commands are run from `Cyberopoli/`.

## Overview

| Milestone | Branch | Content | PR |
| --- | --- | --- | --- |
| M0 | `feature/ui-screenshot-tests` | screenshot tests of the screens of today | [#4](https://github.com/FrancescoPazz/Cyberopoli/pull/4) |
| M1 | `feature/ui-design-tokens` | theme: colors, fonts, shapes, motion, game colors, launch window | [#5](https://github.com/FrancescoPazz/Cyberopoli/pull/5) |
| M2 | `feature/ui-components` | shared components, bars, pictograms, game dialogs | [#6](https://github.com/FrancescoPazz/Cyberopoli/pull/6) |
| M3 | `feature/ui-screens` | sign-in, home, lobby, ranking, profile, settings, scan, loading | [#7](https://github.com/FrancescoPazz/Cyberopoli/pull/7) |
| M4 | `feature/ui-game-board` | match: 2D board, die, pawns, animations, interface over the AR | [#8](https://github.com/FrancescoPazz/Cyberopoli/pull/8) |
| M5 | `feature/ar-models` | 3D models, position of the pawns in AR, cleanup of the assets | [#9](https://github.com/FrancescoPazz/Cyberopoli/pull/9) |
| M6 | `feature/ui-polish` | icon, unused resources, removal of the mockups, accessibility, README EN and IT | [#10](https://github.com/FrancescoPazz/Cyberopoli/pull/10) |

The milestones are done in this order, one at a time. The match is in M4 and not in M3 because its restyling is the same work as the 2D board. M5 depends only on M1 (colors) and M2 (pictograms), so it can be moved earlier if needed.

## Common constraints

They apply to every milestone and are part of its acceptance criteria.

- **`main` is not touched.** No checkout to change it, no commit, push, merge, rebase, cherry-pick, reset or force-push on `main`, no PR towards `main` and no change to its settings. If a command or a script suggests it, stop and ask.
- **PRs only towards `develop`,** always with `gh pr create --base develop`, because the default branch of the repository is `main`. The merge is not part of the milestone: it waits for approval.
- **The logic doesn't change:** `data/models/game/GameRules.kt`, `data/models/game/BoardConfig.kt`, the repositories, the ViewModels, Supabase and the LLM service. The only exception allowed is purely visual state in a ViewModel, to be pointed out in the PR. Only one case is planned today, in M3.
- **Checks before every commit:** `./gradlew testDebugUnitTest lintDebug ktlintCheck detekt`, all green. No new entry in the detekt baseline.
- **Minimum quality:** light and dark theme; strings in `values/` and `values-it/`; WCAG AA contrast; elements that can be tapped at least 48 × 48 dp; with “Remove animations” on, every screen reaches the final state. It is the checklist of the Accessibility section of the design system.
- **Dependencies:** none beyond Roborazzi. Icons from Material Icons, animations from the Compose APIs.
- **Commits and PRs:** small commits, each described by one English sentence that starts with a verb. Every PR has the before and after screenshots.

## Points to check in every review

These are cases that the design system implies but that are easy to miss. Each has a check in the milestone given.

1. **Long names and large text.** A 22-character username and text at 200% must not cut anything without an ellipsis: player chips, lobby, ranking, bars. The sample data of M0 includes “Bartolomeo_Cyberpunk99”, and every screen has the variant with text at 200%.
2. **Pawns on the same cell, and moves that don't come from the die**, such as blocks and danger cells. In M4 one image puts two pawns on the same cell, and `MoveStepsTest` covers the moves without the die.
3. **“Remove animations” on.** Die, pawns and bulbs show the final state. It is checked on the emulator in M4, and in review the UI is checked for loops written with `delay`.
4. **App theme different from the system one.** The launch window follows the system, the content follows the setting of the app. It is checked on the emulator in M1.
5. **Android 8 (API 26 and 27).** Below Android 9 there are no colored glows, and the avatars must not run out of memory. In M3 there is a screenshot of the Home at API 26.

## How a milestone is worked on

1. `git fetch && git checkout develop && git pull`, then `git checkout -b <branch>`.
2. The tasks are done in order, with at least one commit per task; in M3 at least one per screen.
3. From M1 on, every task that changes the look records the screenshots with `./gradlew recordRoborazziDebug`, and all the changed images are looked at before the commit. The images are committed only once, in the last task of the milestone: this way the git history doesn't pile up a complete set (about 2.5 MB) for every task.
4. Push and `gh pr create --base develop`. The description says what changes and why, puts the before and after of the main screens side by side (the images of `develop` and those of the branch) and reports the result of the checks. The “Files changed” tab of GitHub shows the comparison of the images too.
5. The corrections asked for in review go on the same branch. The next milestone starts from an updated `develop`, after the merge.

## M0: screenshot tests

**Branch:** `feature/ui-screenshot-tests`

**Goal:** photograph the screens of today before any change, in the light theme, in the dark theme and with text at 200%. From here on every PR shows the before and the after, and a screen that changes by mistake appears in the diff.

**Files**

- `Cyberopoli/gradle/libs.versions.toml`: version `roborazzi = "1.81.0"`, libraries `io.github.takahirom.roborazzi:roborazzi` and `roborazzi-compose`, plugin `io.github.takahirom.roborazzi`.
- `Cyberopoli/app/build.gradle.kts`: the plugin, and the two libraries as `testImplementation`.
- New `screenshots/ScreenshotTest.kt` and `screenshots/SampleData.kt` among the tests.
- New folder `Cyberopoli/app/src/test/screenshots/` with the recorded images.

**Interfaces**

- `enum class Variant(val dark: Boolean, val fontScale: Float)`, with `Light(false, 1f)`, `Dark(true, 1f)` and `LargeText(false, 2f)`.
- `class ScreenshotTest(private val variant: Variant)`, with `@RunWith(ParameterizedRobolectricTestRunner::class)`, `@GraphicsMode(GraphicsMode.Mode.NATIVE)` and `@Config(qualifiers = "it-w411dp-h914dp-xxhdpi")`: a common phone, in Italian because it is the language with the longest texts.
- `private fun snap(name: String, content: @Composable () -> Unit)`: sets the text scale with `RuntimeEnvironment.setFontScale` before starting the activity, so it applies to the dialogs too, which have a window of their own. Then it shows `content` inside `CyberopoliTheme(darkTheme = variant.dark)` and saves the whole screen, dialogs included, with `captureScreenRoboImage` in `src/test/screenshots/<name>_<variant>.png`, with `resizeScale = 0.5`. Times are in UTC, so the images don't change with daylight saving time.
- Every screen runs on its real route inside a `NavHost`, so the top bar shows the same title as the app.
- One test per image: `auth`, `home`, `lobby`, `game`, `gameDialog` (Chance question), `questionResult`, `ranking`, `profile`, `settings`, `scan` and `loading`. With the three variants they are 33 images.
- The sample data reuses `testing/Fixtures.kt` (`user`, `lobby`, `member`, `game`, `player`) and the cells of `BoardConfig.kt`, which are only read. One of the players is called “Bartolomeo_Cyberpunk99”. The `State` values of the Params are `mutableStateOf`, the functions do nothing.

**Tasks**

- [x] Add Roborazzi to the build. Check: `./gradlew :app:tasks --all` lists `recordRoborazziDebug` and `verifyRoborazziDebug`.
- [x] Write `ScreenshotTest`. Check: `./gradlew testDebugUnitTest` passes and `git status` shows no new images, because without the Roborazzi options the tests compose the screens but save nothing.
- [x] Record with `./gradlew recordRoborazziDebug` and open the 33 images: each shows the screen with the sample data, not a loading state or an empty screen.
- [x] Check that `./gradlew verifyRoborazziDebug` passes right after, on the same machine.
- [x] Checks, commit, PR with some images and the total size of the folder.

**Acceptance criteria**

- The 33 images are in `app/src/test/screenshots/`.
- `testDebugUnitTest` passes locally and in CI and writes no images; `verifyRoborazziDebug` passes locally.
- No file of `src/main` changes.

**Risks**

- The plugin might not work with AGP 9.5.3. In that case only the library remains, and recording is turned on by passing the property `roborazzi.test.record` to the tests from the Gradle configuration (`testOptions.unitTests.all`). In M0 the plugin worked.
- Robolectric draws text slightly differently on Windows and on Linux. For this reason the CI doesn't compare the images: they are recorded and compared locally, always on the same machine.
- The 2000 px avatars weigh a lot in the tests too. If the memory isn't enough, the tests get `maxHeapSize = "2g"`; M3 makes the avatars smaller.
- AR and the camera preview don't work in Robolectric. AR stays out, and the scan screen is photographed without the camera permission.
- Every new recording adds images to the git history. If the 33 images go over 3 MB, `resizeScale` goes down to 0.35.

## M1: theme tokens

**Branch:** `feature/ui-design-tokens`

**Goal:** the theme holds the values of the design system and brings them to the whole app. Layout and components stay those of today: what changes is colors, fonts, shapes of the Material components, motion and player colors. In the dark theme the launch no longer shows a white window.

**Files**

- `ui/theme/Color.kt`: the 48 light and dark roles of the “Color scheme” table. The medium and high contrast schemes disappear.
- `ui/theme/Theme.kt` and `ui/theme/Type.kt`; new `ui/theme/Shape.kt` and `ui/theme/GameColors.kt`.
- `util/PlayerColorUtils.kt`: the five colors of the “Game colors” table.
- `ui/components/UserAvatarInfo.kt`: the greeting of the Home moves to `titleLarge`, because it contains the username.
- `ui/screens/game/view/composables/PlayerLegend.kt`: the name takes the space that is left and wraps, so with Rubik at 200% the score stays whole.
- Fonts: `bungee_regular.ttf`, `rubik_regular.ttf`, `rubik_medium.ttf`, `rubik_semibold.ttf` and `rubik_bold.ttf` move from `app/src/debug/res/font/` to `app/src/main/res/font/`; `Bungee-OFL.txt` and `Rubik-OFL.txt` move from `app/src/debug/font-licenses/` to `app/src/main/assets/licenses/`; `res/font/ic_font.ttf` and `ic_font_bold.ttf` are deleted.
- `res/values/themes.xml`, `res/values/colors.xml` and the new `res/values-night/colors.xml`.
- New tests `ui/theme/ContrastTest.kt`, `ui/theme/GameColorsTest.kt` (the game colors of the two themes) and `ui/theme/WindowBackgroundTest.kt` (the launch window equal to surface, with and without `night`).

**Interfaces**

- `fun CyberopoliTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit)`. It loses `contrastLevel` and `dynamicColor`, which `ui/navigation/Navigation.kt` doesn't pass. Inside, it calls `MaterialTheme(colorScheme, motionScheme = MotionScheme.expressive(), shapes = CyberopoliShapes, typography = CyberopoliTypography)` and provides `LocalGameColors`.
- `@Immutable data class GameColors(val ink: Color, val bulbOn: Color, val bulbOff: Color, val dieFace: Color)`, with `LocalGameColors` (`staticCompositionLocalOf`) and `val MaterialTheme.gameColors: GameColors` (`@Composable @ReadOnlyComposable`). In the dark theme `ink` is primary, as the design system says, so the components of the cabinet use a single token for the borders. `bulbOff` is onSurface at 14% of its theme.
- `val CyberopoliShapes: Shapes`, with corners of 10, 16, 22, 28 and 36 dp, from extraSmall to extraLarge.
- `val Bungee: FontFamily`, `val Rubik: FontFamily` (Regular, Medium, SemiBold, Bold) and `val CyberopoliTypography: Typography`, with the 15 styles of the “Typography” table.

**Tasks**

- [x] Write `ContrastTest` first: in both schemes the WCAG ratio of 26 text pairs must be at least 4.5, and that of 3 graphic pairs at least 3. With the palette of today the test fails.
  - Text: every “on” role on its color, for primary, secondary, tertiary, error and their containers (8); onBackground on background; onSurface and onSurfaceVariant on surface and on surfaceContainerHighest (4); onSurfaceVariant on surfaceVariant; inverseOnSurface and inversePrimary on inverseSurface (2); primary on surface and on surfaceContainerHigh, secondary and tertiary on surface, error on surface and on surfaceContainerHigh (6); onPrimaryFixed and onPrimaryFixedVariant on primaryFixed, onSecondaryFixed on secondaryFixed, onTertiaryFixed on tertiaryFixed (4).
  - Graphics: outline on surface and on surfaceContainerHigh, primary on surfaceContainerHighest.
- [x] Colors and theme in `Color.kt` and `Theme.kt`. The test passes.
- [x] Fonts, licenses and `Type.kt`. Check: no reference to `ic_font` is left in the project.
- [x] Shapes, `GameColors` and `MotionScheme.expressive()`.
- [x] Player colors. `PlayerColorsTest` still passes.
- [x] Launch window: theme `Theme.AppCompat.DayNight.NoActionBar` and `android:windowBackground` equal to surface, that is `#FBF8FF` and `#17101F`. Check on the emulator with the system in light and the app forced to dark, and the other way round.
- [x] The three texts in `headlineMedium` and `headlineSmall` now come out in Bungee: those longer than three words move to `titleLarge`.
- [x] New screenshots, checks, PR.

**Acceptance criteria**

- `ContrastTest` passes, and the values of `Color.kt` match the table of the design system (checked line by line in review).
- In `src/main` the only fonts are Bungee and Rubik, and their licenses end up in the APK.
- In the dark theme the app opens without a white flash.
- In the screenshots with text at 200% no more texts are cut than in M0.

**Risks**

- The 14 hand-written colors in the screens stay until M2 and M3, and may clash next to the new palette. The PR lists them, each with the milestone in which it disappears.
- Rubik is wider than Nunito, so the labels already at the limit (navigation bar, game bar) may wrap. It shows in the screenshots and is fixed in M2.
- The window follows the theme of the system, while the app can force another one: in that case the color of the system shows for a moment at launch. It is an accepted limit, because avoiding it would mean reading the setting before `setContent`.

## M2: components

**Branch:** `feature/ui-components`

**Goal:** the shared components of the design system exist, each with its `@PreviewLightDark` previews and its tests. Bars, pictograms and game dialogs already change in the app; the other components enter the screens in M3 and M4.

**Files**

- New in `ui/components/`: `ArcadeButton.kt`, `Section.kt`, `ResultChip.kt`, `Mascot.kt` (sticker mascot and wordmark), `EmptyState.kt` and `PawnGlyph.kt`.
- `ui/components/AppBar.kt`: translated titles, icons and colors of the navigation bar, transparent top bar, no duplicated Settings icon. With large text the navigation bar shows only the label of the active item.
- `ui/screens/auth/view/AuthScreen.kt`, `ui/screens/scan/view/ScanScreen.kt`, `ui/screens/lobby/view/LobbyScreen.kt` and `ui/screens/game/view/composables/GameContent.kt`, only to tell `TopBar` whether to show the gear.
- `ui/theme/Theme.kt`: `ColorScheme.isDark`, which the components use to light the glows of the dark theme.
- `ui/components/CyberOutlinedTextField.kt`: the style of the text fields, with the asterisk in error in place of `Color.Red`.
- `ui/components/GameBottomBar.kt`: an arcade button or two tonal buttons in place of the `NavigationBar`.
- `ui/screens/game/view/composables/GameDialog.kt`, `QuestionResultDialog.kt` and `LoadingQuestionDialog.kt`, plus the new `CellColors.kt` and `DialogStyle.kt` in the same folder (detekt wants the enum in a file of its own).
- `ui/screens/game/view/GameScreen.kt`, only to pass the style and the cell to `GameDialog` and to replace the “OK” texts written in the code.
- `ui/screens/game/view/composables/GameCell.kt`, only to draw the pictogram with `Icon` in the color of the category. The rest of the board changes in M4.
- `util/PlayerColorUtils.kt`: color, shape and model of every player in a single place.
- `res/drawable/ic_*.xml` of cells and actions: the content becomes the Material path of the “Icons and pictograms” tables, the names stay. `ic_google.xml` doesn't change.
- `res/values/strings.xml` and `res/values-it/strings.xml`.
- New test `ui/ComponentsTest.kt`, with the seven tests of the tasks plus `bottomBarKeepsHiddenLabelsForTalkBack` and `secondTapBeforeTheBarRedrawsIsIgnored`; `PlayerColorsTest` adds a test for `lookFor`; `ScreenshotTest` adds the image `components`.
- `app/build.gradle.kts`: the tests get `maxHeapSize = "2g"`, the solution planned in M0, because once the full-screen screenshots ran out of the default 512 MB.

**Interfaces**

- `fun TopBar(navController: NavController, showSettings: Boolean = false, onBackPressed: (() -> Unit)? = null)`. The gear appears only where the navigation bar is missing (sign-in and scan without an account, lobby as a guest) and in the match, until M4 redoes that bar.
- `fun ArcadeButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Painter? = null, enabled: Boolean = true)`: shape, states and sizes of the “Arcade button” section. The press uses `MaterialTheme.motionScheme.fastSpatialSpec()`.
- `fun Section(modifier: Modifier = Modifier, title: String? = null, content: @Composable ColumnScope.() -> Unit)`. It takes the place of `CyberopoliCard` and `CyberopoliGradientCard`, which are deleted in M3 when nothing uses them any more.
- `fun ResultChip(won: Boolean, modifier: Modifier = Modifier)`.
- `fun MascotSticker(size: Dp, modifier: Modifier = Modifier)` and `fun Wordmark(modifier: Modifier = Modifier)`. The outline of the mascot is drawn with `drawWithCache`, as in `MascotArt` of the mockups.
- `fun EmptyState(message: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier = Modifier)`.
- `fun PawnGlyph(color: Color, shape: PawnShape, modifier: Modifier = Modifier, isCurrent: Boolean = false)`.
- In `util/PlayerColorUtils.kt`: `enum class PawnShape { Hexagon, Triangle, Circle, Diamond, Square }`, `data class PlayerLook(val color: Color, val shape: PawnShape, val model: String)` and `fun lookFor(userId: String, userIds: List<String>): PlayerLook`, with the calculation of today (position of the id among the sorted ids). `getPlayerColor` and `getPawnModelForPlayer` stay and call `lookFor`. The lobby (M3) calls it with the ids of the members, before the `GamePlayer` objects exist.
- `data class CellColors(val color: Color, val onColor: Color, val container: Color, val onContainer: Color)` and `@Composable @ReadOnlyComposable fun cellColors(type: GameTypeCell): CellColors`, following the “Cell categories” table.
- `enum class DialogStyle { Choice, Answers }` and `GameDialog(title, message, options, style: DialogStyle = DialogStyle.Choice, cellType: GameTypeCell? = null, helpTitle, helpMessage, onOptionSelected, onDismiss)`. In `GameScreen` the style and the cell depend on the type of `GameDialogData`:

  | `GameDialogData` | Style | Cell |
  | --- | --- | --- |
  | `ChanceQuestion` | `Answers` | `CHANCE` |
  | `BlockChoice` (choice of a player) | `Answers` | `blockType` |
  | `HackerStatement` | `Choice` | `HACKER` |
  | `SubscribeChoice`, `MakeContentChoice` | `Choice` | the cell of the player, `cells[player.cellPosition].type` |
  | `Alert` and end of the match | `Choice` | none |

  With `Choice` the first option is a filled `Button` and the others are `OutlinedButton`, side by side with `FlowRow` when they fit. With `Answers` every option is a `FilledTonalButton` at full width, at least 56 dp tall, with the text aligned to the left.
- `QuestionResultDialog(data, onDismiss)` and `GameBottomBar(actions, isActionInProgress)` keep their signature. The bar shows the arcade button when there is a single action, the same button disabled for `wait_your_turn`, and two tonal buttons with `Modifier.weight(1f)` when there are two actions.

**Tasks**

- [x] Write the tests of `ComponentsTest` first, with Robolectric and `createComposeRule`:
  - `arcadeButtonIsTallAndClickable`: height of at least 64 dp, and one click calls `onClick` once;
  - `disabledArcadeButtonIgnoresClicks`: `assertIsNotEnabled()`, and no call;
  - `answersAreTallFullWidthButtons`: with `Answers` and four options there are four buttons at least 56 dp tall;
  - `helpButtonIsLargeAndTranslated`, in Italian: the “Aiuto” (Help) button is at least 48 × 48 dp;
  - `questionResultLabelsAnswersWithText`, in Italian: if the chosen answer is wrong, “Risposta giusta” (Right answer) and “La tua risposta” (Your answer) appear once each; if it is right, “La tua risposta” doesn't appear;
  - `twoActionsGetEqualButtons`: with two actions the two buttons have the same width;
  - `bottomBarSaysOpzioniInItalian`: the settings item is called “Opzioni”.
- [x] `ArcadeButton`, `Section`, `ResultChip`, `MascotSticker`, `Wordmark`, `EmptyState` and `PawnGlyph`, with the light and dark previews.
- [x] Pictograms: the Material paths in the `res/drawable/ic_*.xml` files, with `android:fillColor="#FF000000"` and without `android:tint`, because `Icon` decides the color. Every use of these resources moves from `Image` to `Icon` (checked with grep).
- [x] Bars: `AppBar.kt` and `GameBottomBar.kt`. The `settings` string becomes “Opzioni” in Italian.
- [x] Text fields.
- [x] Game dialogs, `CellColors` and the map in `GameScreen`, with the previews of `GameDialog` in the two styles and of `QuestionResultDialog`. The dialogs come in growing from 0.9 with a fade, as in the “Motion” table. The fixed texts “OK” and “Help” become strings.
- [x] `PawnShape`, `PlayerLook` and `lookFor` in `PlayerColorUtils`.
- [x] Image `components` with all the new components, updated screenshots, checks, PR.

**Acceptance criteria**

- The tests pass, and every new component has its previews in the light and dark themes, including `GameDialog` and `QuestionResultDialog`.
- In the match the actions are no longer in a `NavigationBar`, and no `Color.Green`, `Color.Red`, “OK” or “Help” written in the code is left in the dialogs.
- The pictograms of cells and actions are all Material Icons Filled.

**Risks**

- Detekt might report the private previews as unused. In that case they become `internal`; the detekt configuration doesn't change.
- Android Studio saves the paths with `android:tint="?attr/colorControlNormal"`, which depends on the theme of the Views and can give the wrong color in Compose. For this reason the color is removed from the file.
- Until M4 the new pictograms sit on the old board. It is a passing state, visible in the screenshots of the PR.

## M3: screens

**Branch:** `feature/ui-screens`

**Goal:** the eight screens outside the match use the components of M2 and the rules of the design system, in this order: sign-in, home, lobby, ranking, profile, settings, scan, loading. Gradients, Material 2 shadows, and colors and texts written in the code disappear.

**Rules for every screen**

- One commit per screen, with its updated screenshots.
- The texts written in the code (listed in section 4 of the audit) become EN and IT strings, including the descriptions for TalkBack.
- The cards become `Section`. `AuthButton` and `ProfileButton` give way to the buttons of the “Other buttons” table.
- The background is plain `surface`, except in the Home.
- Every screen is walked through with TalkBack on the emulator and looked at with text at 200% in the screenshots.

**Tasks**

- [x] **Avatars and logo.** The six avatars go from 2000 × 2000 PNG in `drawable/` to 512 × 512 WebP in `drawable-nodpi/`, with the same names, so `util/AvatarUtils.kt` doesn't change. `logo.png` goes to `drawable-nodpi/` too. The 7 `IconLocation` warnings disappear.
- [x] **Sign-in** (`ui/screens/auth/view/`). At the top, the 160 dp sticker mascot and the wordmark take the place of `Text3D` and of the 250 dp mascot; `AuthButton.kt` and `Text3D.kt` are deleted with the last screens that use them, the lobby and the scan. The button to log in is a filled `Button`, the other actions are outlined or text buttons. Errors move from the Toast to a Snackbar. The content is centered vertically. From 130% text the tabs scroll, because the Italian “Registrati” (Sign up) would wrap in the middle of the word.
- [x] **Home** (`ui/screens/home/view/`). `PlayerWelcomeCard` and `PlayActionsCard` become the opening panel described in “Sections and opening panel”, with the arcade button “New game”. The history shows rows with `ResultChip` in place of “Result: Win”, and when it is empty `EmptyState` appears. The most used apps follow the section “Result chips and most used apps”. The top bar shows the wordmark and the avatar, and behind it there is the radial primary glow. The strings of the actions of the “Texts” table change here too.
- [x] **Lobby** (`ui/screens/lobby/view/`). The lobby code stands out, in Bungee (in Rubik Bold if it has lowercase letters), with an icon button to copy it. Every player has the avatar, the `PawnGlyph` with the color and the shape they will have in the match (`lookFor` on the ids of the members) and a status chip with an icon: “Ready” with `Check`, “Waiting” with `HourglassTop`. “Start” is the arcade button, “Ready” and “Not ready” are a tonal button, “Exit” is outlined. The number of players is counted on the same list without duplicates that is shown.
- [x] **Ranking** (`ui/screens/ranking/view/`). The podium loses emoji and hand-written colors: the number of the position is in Bungee and the three places use primary, secondary and tertiary. The rows are in a `LazyColumn`, without cards inside cards, and the row of the user is on primaryContainer. “Top 3”, “pt” and “5#” become strings, and the points use the tabular figures. To tell loading from the empty list, `RankingParams` receives `isLoading: State<Boolean>`, which `RankingViewModel` sets around the read it already does: it is the purely visual state allowed by the constraints. With an empty list `EmptyState` appears.
- [x] **Profile** (`ui/screens/profile/view/`). The header loses the gradient. “Change avatar” uses the `Autorenew` icon, because it moves to the next avatar and doesn't open the camera. The profile editing is a single `Section`. The statistics stay in a 2 × 2 grid, with the numbers in Bungee. “N/A” and the English descriptions of the icons become strings, and `ProfileButton.kt` is deleted.
- [x] **Settings** (`ui/screens/settings/view/`). The Italian title is “Opzioni”. The language rows become like those of the theme: the whole row can be tapped, 56 dp tall, with `Role.RadioButton`. “Log out” is the destructive button, without a shadow. Theme and language are two `Section`, so the dividers are no longer needed. The dialog of the rules loses the emoji in the titles: the text scrolls, the back and next buttons stay visible.
- [x] **Scan** (`ui/screens/scan/view/`). The repeated title disappears. The preview has large corners and four secondary corner marks that guide the aim. There is a single filled button: the random code is outlined, the camera permission is tonal. When “Enter” is disabled because of the usage access permission, a text below explains why.
- [x] **Loading** (`ui/screens/loading/view/LoadingScreen.kt`). 160 dp sticker mascot, wordmark and linear indicator. `LoadingScreen` is also used inside other screens, so all the loading states become the same.
- [x] Delete `CyberopoliCard.kt` and `CyberopoliGradientCard.kt`. Add to `ScreenshotTest` the Home at API 26 in the dark theme (`@Config(sdk = [26])`). Checks, PR.

**Acceptance criteria**

- In the screens of M3 there are no `Brush` gradients left (except the glow of the Home), no `Modifier.shadow` (except the glows), no `Color(0x…)` or fixed colors such as `Color.Red`, and no visible text written in the code.
- Every screen has its three updated screenshots, without cut texts at 200%.
- The ranking scrolls in a lazy list, and with an empty list no endless spinner is left.
- Every screen was walked through with TalkBack, and the PR reports it.

**Risks**

- It is the largest PR. The commits and the screenshots by screen make it possible to review it a piece at a time; if needed, it is split into two PRs, one from the sign-in to the lobby and one from the ranking to the loading.
- The change to `RankingViewModel` is the only one in a ViewModel and has to be looked at in review.
- The 512 px WebP files must stay sharp at 80 dp on xxxhdpi screens, that is about 320 px. If they lose quality they are saved lossless.

## M4: match

**Branch:** `feature/ui-game-board`

**Goal:** the state of the game can be seen during the match. The board is the cabinet of the design system, with the die, the turn message and pawns that can be told apart by shape as well as by color; the moves follow the “Motion” table. The interface over the AR follows the system too. The animations start from the values that `GameParams` already exposes (`diceRoll`, `currentTurnIndex`, `game`, `players`, `isActionInProgress`), so logic and ViewModel don't change.

**Files**

- `ui/screens/game/view/composables/GameContent.kt`: top bar, board, player row, action bar and background glow. `ScoreAndManageRow.kt` is deleted: the points are in the player chips and the AR button is in the top bar.
- `GameMap.kt`, `GameCell.kt` and `PlayerLegend.kt` in the same folder; `CellOccupants.kt` becomes `BoardPawns.kt`. `Die.kt`, `BoardFrame.kt` (frame and bulbs) and `BoardMotion.kt` (the animations) are new.
- `ui/components/AppBar.kt`: `TopBar` receives `subtitle: String? = null` and `actions: @Composable RowScope.() -> Unit = {}`, for the lobby code and the AR button. The code reaches the match with the new `GameParams.lobbyCode`.
- `ui/screens/ar/view/ARBox.kt`, only the interface part, `ui/screens/ar/view/composables/Reticle.kt` and the new `ArControls.kt` in the same folder.
- `res/values/strings.xml` and `res/values-it/strings.xml`.
- New tests `game/MoveStepsTest.kt`, `ui/GameBoardTest.kt`, `ui/BoardMotionTest.kt` and `ui/ArControlsTest.kt`; new images in `ScreenshotTest`.

**Interfaces**

- The board is a 7 × 7 grid drawn with `BoxWithConstraints`, with the side of the cell equal to a seventh of the side. It is no longer a `LazyVerticalGrid`, because the 3 × 3 center is a single area for the die. The pawns are in a layer above the cells, so they can go from one cell to another.
- `internal fun stepsBetween(borderPath: List<Int>, from: Int, to: Int): List<Int>`, in `GameMap.kt`, returns the cells crossed going forward along `borderPath` from `from` (excluded) to `to` (included), starting again from the beginning when the path ends. It returns an empty list if `from == to`, and `listOf(to)` if the distance is over 6 or if one of the two cells is not on the path: a move that doesn't come from the die is a single hop.
- The drawn position of every pawn is state of the UI. When `cellPosition` changes, the pawn goes through `stepsBetween` with one hop per cell (the last with `fastSpatialSpec`, those before it 150 ms each), and the crossed cells take the border of the path. This state is in `BoardMotion`, which `GameScreen` creates with `rememberBoardMotion`: it goes on in AR too, when the board can't be seen, so a postponed dialog never gets stuck.
- `fun Die(value: Int?, modifier: Modifier = Modifier, spin: () -> Float)`: `spin` is how far the die has turned, in quarter turns, read in the draw phase. When a number comes out, `BoardMotion` spins it for about 600 ms and lands it with `defaultSpatialSpec`; with `value` at `null` the face has no dots.
- `fun PlayerLegend(players: List<GamePlayer>, currentPlayerId: String?, modifier: Modifier = Modifier)`: the player row of the design system, with the turn read from `game.turn`.
- The continuous animations, that is the bulbs, read the state in the draw phase, inside `drawBehind` or `Canvas`, so the board doesn't recompose at every step.

**Tasks**

- [x] Write `MoveStepsTest` first, on a sample path `p`:
  - forward without a lap, from `p[0]` to `p[3]` the result is `[p[1], p[2], p[3]]`;
  - with the lap, from the second-to-last element to `p[1]` the result is `[last, p[0], p[1]]`;
  - with `from == to` the result is an empty list;
  - with a distance of 7 the result is `[to]`;
  - with a cell outside the path the result is `[to]`.
- [x] Still board: frame, bulbs, cells with a base and faces by theme, center with die and messages, pawns in the corners. Every cell has a translated description for TalkBack (the name of the app or of the category) in place of the English title of `BoardConfig`, and TalkBack reads the cells in the order of the path (`traversalIndex`).
- [x] `GameBoardTest`: the turn message is a live region (`SemanticsProperties.LiveRegion` is `Polite`), and the chip of a player has a single description, for example “Ada, points: 120, their turn”.
- [x] Animations: die, hops, arrival, bulbs that chase each other only during your turn, change of turn. The dialog of the cell waits for the arrival of the pawn: `GameScreen` shows it when the animation is over, without touching the ViewModel. The same goes for the dialog of the die, and meanwhile the buttons at the bottom stay disabled: before, the dialog covered them at once, so “Move” couldn't be tapped too early.
- [x] Player row, top bar, removal of `ScoreAndManageRow`.
- [x] AR interface: a translated message for every `TrackingFailureReason`, the reticle in secondary in place of the red cross, “Place the board” as a filled button above the system bar (without `padding(bottom = 140.dp)`), and the translated description “Close AR”. The board is placed where the reticle points: before, the center of the screen was used, which is lower because the action bar shortens the view.
- [x] Images: the match in the three variants, the turn of another player, two pawns on the same cell, and two frames halfway through an animation (the die spinning and a pawn halfway along the path) taken with `mainClock.autoAdvance = false`. On the emulator, a match with “Remove animations” on (`adb shell settings put global animator_duration_scale 0`). Checks, PR.

**Acceptance criteria**

- The die, the number rolled and the turn can be seen on the board, and TalkBack announces the change of turn.
- The pawns can be told apart in black and white too, because they have different shapes.
- A move lasts 1.5 s at most, and with the animations off everything goes straight to the final state.
- The dialog of the cell appears after the arrival of the pawn.

**Risks**

- Springs have no fixed duration, so six `fastSpatialSpec` hops could go over 1.5 s. Measured: with the intermediate hops at 150 ms, six cells take about 1.2 s.
- Postponing the dialog to the end of the animation must not block it: if the pawn doesn't move or the animations are off, the dialog appears at once.
- The AR scene can't be seen in Robolectric or on the emulator, which doesn't have ARCore: the controls over the camera have their own tests, but the reticle and the placement of the board are checked on a phone.

## M5: 3D models

**Branch:** `feature/ar-models`

**Goal:** new pawns and board, generated by reproducible Blender scripts, with the sizes, the colors and the limits of the “3D models in AR” section. The pawns stand in the center of the cells and rest on the tiles. Only the files that the app reads are left in the assets.

**Files**

- New `design/blender/scripts/board.py` and `design/blender/scripts/pawns.py`, for Blender 5.3 in the background, and `kit.py`, with the shapes, the materials and the export they have in common. The command to run them is at the top of the two scripts.
- Replaced, with the same names: `assets/models/board2.glb` and `assets/models/{purple,red,green,yellow,blue}_pawn.glb`.
- `assets/models/board.blend` and `assets/models/cells_img/` move together to `design/blender/legacy/`, so the `.blend` finds its textures. `board.blend1`, `board.glb` and `chess_pawn.glb` are deleted.
- `util/ARHelper.kt`, `ui/screens/ar/view/ARBox.kt` and the new `ui/screens/ar/view/composables/ArBoard.kt`, with the board and the pawns.
- New tests `ar/ARHelperTest.kt` and `ar/ModelAssetsTest.kt`.

**Interfaces**

- `blender -b --factory-startup -P design/blender/scripts/board.py`, and the same command with `pawns.py`, write the GLB files straight into `assets/models/`. The export is binary glTF, Y-up and with transforms and modifiers applied. With the same scripts and the same version of Blender the files come out identical byte by byte.
- The cells of the board are nodes `cell_<index>_<TYPE>`, so the test can compare them with `BoardConfig.kt`.
- The pictograms of the board come from the `pathData` of `res/drawable/ic_*.xml` (M2): the script imports them as SVG and turns them into geometry. In place of the planned PNG atlas there is no texture at all: the edges stay sharp even from a low angle and no GPU memory is used.
- In `ARHelper.kt`, `fun cellCenter(cellIndex: Int): Pair<Float, Float>` returns (c − 3, r − 3), with r = index / 7 and c = index % 7: the distances are in cells, the unit of the model. `fun pawnPosition(player: GamePlayer, players: List<GamePlayer>): Pair<Float, Float>` is the place of a pawn: the center of its cell if it is alone, otherwise one of the four places at (±0.25, ±0.25) from the center, in the order of the ids; a fifth pawn stands in the center. The two functions replace `getOffsetForPerimeterIndex` and the table measured by hand.
- In `ArBoard.kt`, `fun SceneScope.ArBoard(players: List<GamePlayer>)` is the board with the pawns, and `internal const val BOARD_TILE_TOP` is the height of the top of the tiles chosen in `board.py`. The pawns are children of the node of the board and no longer of the anchor: before, when the board was turned or resized with the fingers, they stayed where they were. Being on a `SceneScope`, `ArBoard` can be tried in a normal `SceneView`, on the emulator and without ARCore.

**Tasks**

- [x] Write `ARHelperTest` first: cell 24, in the middle, is at (0, 0); cell 8 is at (−2, −2) and cell 40 at (2, 2); four pawns on the same cell stay inside the cell and don't touch; the order in which a phone receives the players doesn't change the places.
- [x] `ARHelper.kt`, `ARBox.kt` and `ArBoard.kt`. The test passes.
- [x] Cleanup of the assets.
- [x] Write `ModelAssetsTest`, which reads header and JSON of the GLB files in `src/main/assets/models/` with kotlinx.serialization, already in the project. With the models of today the test fails. It checks:
  - pawns: files under 300 KB, a single mesh, 5,000 triangles at most, base 0.6 wide and height 1, base color equal to the linear value of the table with a tolerance of 0.002, one emissive material;
  - board: file under 1.5 MB, extent within ±3.5 units in x and z and between 0 and 7 in y, base at y = 0, nodes of the cells equal to `BoardConfig.kt`, every tile centered in `cellCenter` and with its top at `BOARD_TILE_TOP`;
  - all: no node with transforms other than the identity, no image, and no model in the assets that the app doesn't read.
- [x] `pawns.py`: glossy plastic body (metallic 0, roughness 0.25), heads of the table of the players, emissive ring at the base, linear colors.
- [x] `board.py`: base, beveled tiles with their own base, emissive frames by category, every other bulb lit, pictograms, and the wordmark in the center.
- [x] Control renders in Blender, from above and from a low angle like those of the audit, and then `ArBoard` on the emulator inside a temporary `SceneView` with the view of the AR (`rememberARView`): it is the same engine as on the phone, so the real colors show. The pawns stand in the center of the cells and rest on the tiles. The images go in the PR.
- [x] Checks, PR. The PR asks for a check on a phone with ARCore: position of the pawns, colors compared with the chips of the UI, brightness of the emission, no flicker.

**Acceptance criteria**

- `ModelAssetsTest` and `ARHelperTest` pass, in CI too.
- Running the scripts again gives the models back without manual steps.
- `assets/models/` goes from about 9.3 MB on disk to 3 MB at most.
- On the phone the pawns stand in the center of the cells, resting on them, with the colors of the UI.

**Risks**

- During the development of M5 there was no phone with ARCore: the check came with M6.
- SceneView scales the model on its largest dimension: an element that goes outside the 7 × 7 makes everything smaller and moves the centers of the cells. `ModelAssetsTest` prevents it.
- The brightness of the neon is set by eye: it is `NEON_BRIGHTNESS`, in `kit.py`.
- Blender works with linear colors in the nodes but shows sRGB in its interface. The scripts write the linear values of the table, and the test checks them.

## M6: polish and README

**Branch:** `feature/ui-polish`

**Goal:** close the restyling: a new icon with the monochrome layer, debug mockups and useless resources removed, a last accessibility pass, README in English and in Italian with the new screenshots.

**Files**

- Icon: `res/mipmap-anydpi/ic_launcher.xml` with the `<monochrome>` layer, a single foreground image in `drawable-nodpi` and the primaryContainer background. These files are deleted: `ic_launcher_round.xml`, which the manifest doesn't use, the icons by density of the `mipmap-*` folders, which are never read from Android 8 (the minimum of the app) on, and `res/drawable/ic_launcher_background.xml` and `ic_launcher_foreground.xml`, left over from the Android Studio project template.
- Mockups: `app/src/debug/java/com/unibo/cyberopoli/design/`, their activity in the debug manifest, and the fonts and licenses left in `app/src/debug/` are deleted.
- The resources that lint reports as unused.
- `README.md`, `README.it.md`, `docs/screenshots/{en,it}/` and `docs/manual-test-checklist.md`.

**Tasks**

- [x] Adaptive icon: head of the mascot on primaryContainer and monochrome silhouette for the themed icons of Android 13. The `MonochromeLauncherIcon` and `IconDuplicates` warnings disappear.
- [x] Removal of the debug mockups.
- [x] Corrections that came up trying the AR on a phone, a Galaxy S22: the neon no longer goes out with the light of the room (`emissiveFollowsLightEstimate = false`), and the dots on the surfaces disappear once the board is placed. In 2D the fifth pawn of a cell goes in the center, instead of hiding under the first.
- [x] Unused resources. Before deleting a string its name is also searched as text, because some are read with `getIdentifier` and lint doesn't see them: those stay, marked with `tools:ignore` and a comment.
- [x] Final pass on the emulator: a match with TalkBack, text at 200%, animations off, the two themes. The result goes in the PR.
- [x] `docs/manual-test-checklist.md`: a “Graphics” section with the checks that stay manual, that is TalkBack, animations off and AR on a phone.
- [x] README EN and IT: new screenshots in the same places, plus Home and Ranking; badges with the colors of the new palette; a section on the design that points to `docs/design/`; the credits of the OFL fonts. The screenshots come from the emulator, with the real screens and sample data: no account is needed and no user is created in the database.
- [x] Checks, PR.

**Acceptance criteria**

- Lint no longer reports `MonochromeLauncherIcon`, `IconLocation` and `IconDuplicates`, and the PR says how many unused resources are left.
- On Android 13 the themed icon shows the silhouette of the mascot.
- The two READMEs have the same screenshots, each in its own language, and the links work.

**Risks**

- The cleanup of the resources is the delicate point, because of the strings read by name: they are searched with grep one by one.

## Outside this roadmap

These are things noticed in the audit that the design system doesn't cover. They stay as they are, unless decided otherwise:

- the rules of the game in a nine-page dialog instead of a screen;
- the torch in the scan screen and sharing the lobby code;
- landscape orientation and tablets.

## Choices made in this roadmap

The design system didn't settle them. They were made while writing the roadmap, and could be changed in review.

- The match is in M4 together with the board, not in M3.
- M0 photographs the screens only in Italian, and the CI doesn't compare the images.
- The player colors stay in `PlayerColorUtils`, together with the shape and the model (`PlayerLook`), and don't enter `GameColors`. In the dark theme the `ink` token is primary.
- `PawnGlyph` arrives in M2, because the lobby already uses it in M3.
- In the dialogs, the choice of the player to block uses the style of the answers, at full width.
- The ranking receives `isLoading` from the ViewModel, so it doesn't show an endless spinner.
- In the podium primary, secondary and tertiary take the place of gold, silver and bronze.
- Sign-in errors move to a Snackbar, and in the lobby the code can be copied.
- The dialog of the cell waits for the end of the move.
- In AR up to four pawns on the same cell stand in a 2 × 2 grid, and a fifth stands in the center.
- In AR the pictograms are geometry and not a texture, and the wordmark is in the center of the board.
- The old `board.blend` stays in `design/blender/legacy/` as a reference.
- The debug mockups are deleted in M6 and not at the end of M3, because the match needs them too. The design system is updated accordingly.
