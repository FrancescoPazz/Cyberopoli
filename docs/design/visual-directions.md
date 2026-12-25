# Visual directions for the restyling

This document proposes three visual directions for Cyberopoli. All of them stay in the cyber and digital world, keep the mascot and answer the problems found in the [audit](audit.md). To make them easy to compare, each direction is applied to the same two screens, Home and Match, with the same sample data and in both the light and the dark theme.

The choice was made on 8 December 2026: **Arcade, with pictograms** in place of the logos of the apps. The [design system](design-system.md) comes from it and sets the values for the [roadmap](roadmap.md). The rest of the document is as it was before the choice, so “today” means the app before the restyling.

- **Date:** 8 December 2026, branch `docs/ui-restyling`, started from `develop` at commit `1308fa9`.
- **Mockups:** they were written in Compose, only in the debug build. They were deleted at the end of the restyling and remain [in the git history](https://github.com/FrancescoPazz/Cyberopoli/tree/01004da/Cyberopoli/app/src/debug/java/com/unibo/cyberopoli/design), where Circuit, Arcade and Screen have their Italian names: `Circuito`, `SalaGiochi` and `Schermo`.
- **Screenshots:** 1080×2400 emulator at 420 dpi. The images show the app in Italian.

## The three directions in short

| Direction | Idea | Main color | Fonts |
| --- | --- | --- | --- |
| Circuit | The board is a printed circuit and every move is a signal along its tracks. | LED green | Chakra Petch and IBM Plex Sans |
| Arcade | The game is an arcade cabinet lit by neon signs. | neon pink | Bungee and Rubik |
| Screen | The game lives inside a phone: every cell is an app. | teal | Sora and Nunito |

## What they have in common

### Structure of the screens

In the **Match** the players stand in a row at the top, each with avatar, pawn and points, and the one whose turn it is stands out. The center of the board, empty today, shows the die and the turn (“Your turn”, “You rolled 4”). The path of the move is drawn on the cells up to the destination. At the bottom there is a single button with the action of the moment, “Move” in the mockups. The green “AR Mode” button, which today competes with the main action, becomes an icon in the top bar. These are the answers to the problems in section 3 of the audit: today the die and the turn can't be seen, and the main action is an item of the bottom bar.

In the **Home** the opening panel gathers greeting, mascot, Internet points and “New game”. The most used apps and the latest matches follow, with the result written out and paired with an icon, not left to color alone.

### Player colors and pawn shapes

The five colors are still purple, red, green, yellow and blue, but they change a little: each has a different lightness, so they can be told apart even without seeing the hue. Each color also has a shape, used for the 2D pawn, for the mark on the avatar and for the head of the 3D pawn. These colors are the same in all three directions.

| Player | Today (`PlayerColorUtils.kt`) | Proposal | Shape |
| --- | --- | --- | --- |
| Purple | `#6200EA` | `#6D00C0` | hexagon |
| Red | `#D50000` | `#E50019` | triangle |
| Green | `#00C853` | `#00D865` | circle |
| Yellow | `#FFAB00` | `#FDD400` | diamond |
| Blue | `#2962FF` | `#008CDC` | square |

The next table gives, for each simulated type of color blindness, the distance between the two most similar colors (ΔE: the higher it is, the easier they are to tell apart).

| Simulation | Today | Proposal |
| --- | --- | --- |
| Protanopia | 17 (green and yellow) | 30 (green and yellow) |
| Deuteranopia | 12 (purple and blue) | 28 (purple and blue) |
| Tritanopia | 23 (purple and blue) | 28 (blue and green) |

Yellow and green are still light colors and have little contrast on white (1.4:1 and 1.9:1). For this reason every pawn has an outline in the color of the text, dark in the light theme and light in the dark one. The new values go into `PlayerColorUtils.kt` with the tokens (M1). The colors of the 3D pawns change when the models are redone (M5).

### Colors, contrast and icons

The palettes are built from Material 3 tones. Each color has the exact lightness of its tone, so the M3 pairs keep their contrast with any hue. All six schemes (three directions, light and dark theme) define the 48 roles of `ColorScheme` and were checked: 26 text pairs at 4.5:1 or more, and 3 pairs of graphic elements, outlines included, at 3:1 or more. The tables below list only the main roles; the complete schemes are in `DirectionColors.kt`.

All the icons come from Material Icons, the library the app already has (`material-icons-extended`). Each direction uses a single variant, so the drawing style is consistent. In the mockups the social cells use pictograms in place of the logos: this choice is one of the questions at the end.

### Fonts, motion and accessibility

- **Fonts.** They are Google Fonts with the OFL license, included as files in `res/font`, without new dependencies. Only the chosen pair goes into production. Today the app includes `ic_font.ttf` and `ic_font_bold.ttf`, 258 KB in all. The licenses of the mockup fonts were next to the mockups, in `Cyberopoli/app/src/debug/font-licenses/`.
- **Motion.** The Compose animation APIs follow the system animation scale: with “Remove animations” on, they go straight to the final state. We will use them for everything, continuous effects included, without animations written by hand with `delay`. Material3 1.5.0 already has the two M3 motion schemes, standard and expressive (`MotionScheme`), which are passed to `MaterialTheme`. In M4 the behavior has to be checked with the setting on.
- **Accessibility.** Buttons and items that can be tapped are at least 48 dp tall, and every text of the mockups exists in Italian and in English.

## Circuit

*The board is a printed circuit and every move is a signal along its tracks.*

![Circuit: Home and Match, dark and light theme](directions/circuit-screens.webp)

<p>
<img src="directions/circuit-style.webp" width="300" alt="Circuit: style sheet with light and dark palette, texts, buttons and pawns">
<img src="directions/circuit-3d.webp" width="520" alt="Circuit: 3D draft, dark green board with copper tracks and dark pawns with a colored head and a glowing ring">
</p>

It is the direction closest to the “cyber” theme: the board becomes a circuit board, and LED green carries on the neon of today.

| Role | Light | Dark |
| --- | --- | --- |
| primary | `#006D36` | `#36FC8C` |
| primaryContainer | `#5FFF9A` | `#004520` |
| secondary (copper) | `#8F4E00` | `#EF9E5B` |
| tertiary (cyan) | `#006971` | `#32E0EF` |
| surface | `#F1FBFF` | `#07151A` |
| onSurface | `#0F1E23` | `#D3E6ED` |
| error | `#BE0B14` | `#FFB4AA` |

- **Fonts.** Chakra Petch for titles and buttons, with squared letters like a technical display; IBM Plex Sans for the texts. Size: 61 KB plus 525 KB.
- **Shapes.** Corners cut on two opposite vertices, like the pads of a circuit: 8, 12, 18 and 24 dp.
- **Icons and mascot.** Material Sharp icons. The mascot is in two tones, in the greens of the palette, with the copper tracks running behind it.
- **Board.** A copper track joins all the cells, and from each cell a pin goes out to the edge. The move lights the track up to the destination. The die is a chip with dots made of LEDs.
- **Motion.** Standard scheme, precise and almost without bounces. When you move, a pulse of light runs along the track from the pawn to the destination. When you roll the die, the LEDs light up one at a time.
- **3D.** A board like a matte green circuit board, with metallic copper tracks and golden pads. The pawns have a dark body, like an electronic component, a head in the color of the player and a glowing ring at the base.

Strengths: it is the idea most tied to the theme, and the circuit board is recognizable. The two tones give the mascot a more graphic look.

Risks: the character of this direction is mostly in the dark theme, while the light one is plainer. It is cold and technical, and feels less like a game. IBM Plex Sans weighs 525 KB: the file can be cut down, but the license reserves the name “Plex” and the smaller version would have to be renamed. In AR, dark pawns on a dark board can be read only thanks to the glowing ring.

## Arcade

*The game is an arcade cabinet lit by neon signs.*

![Arcade: Home and Match, dark and light theme](directions/arcade-screens.webp)

<p>
<img src="directions/arcade-style.webp" width="300" alt="Arcade: style sheet with light and dark palette, texts, buttons and pawns">
<img src="directions/arcade-3d.webp" width="520" alt="Arcade: 3D draft, cells with neon frames, bulbs along the edge and glossy plastic pawns">
</p>

It is the most playful direction: the neon of today becomes the neon of the signs, and the board becomes a cabinet.

| Role | Light | Dark |
| --- | --- | --- |
| primary | `#B70070` | `#FF78B6` |
| primaryContainer | `#FFD8E7` | `#8C0055` |
| secondary (cyan) | `#006875` | `#4AE7FF` |
| tertiary (lime) | `#456800` | `#AEF82D` |
| surface | `#FBF8FF` | `#17101F` |
| onSurface | `#1F1928` | `#E8DFF4` |
| error | `#AE3200` | `#FFB59F` |

- **Fonts.** Bungee, a sign typeface, only for the wordmark and for short titles such as “YOUR TURN”. Rubik for everything else. Size: 22 KB plus 165 KB.
- **Shapes.** Very rounded (10, 16, 22, 28 and 36 dp), pill buttons and thick 2–3 dp borders.
- **Icons and mascot.** Material Filled icons. The mascot stays in color and becomes a sticker with a pink border; in the dark theme it has a neon glow.
- **Board.** Bulbs along the edge, like the signs of the cabinets. The cells have a base that makes them look like keys. The die is a real die, white and tilted. The main action is an arcade button with its own base.
- **Motion.** Expressive scheme, with springs that bounce a little. The die rolls and lands, the button sinks into its base when you press it, and the pawns hop forward one cell at a time. The bulbs chase each other only when it is your turn.
- **3D.** Glossy plastic pawns, with the body of a classic pawn and a head in the shape of the player. Cells with neon frames and bulbs around the board.

Strengths: it looks like a game more than the other two and suits a match played in a group. It carries the neon identity on in both themes: in the light one it lives in the colored frames and the pink button. The mascot stays as it is, in color.

Risks: it needs more custom components (arcade button, cells with a base, sticker), so more work in M2. Pink, cyan and lime together can become noisy: bulbs and glows have to stay on the board and on the Home panel. Bungee exists only in capitals and can't carry long texts. In AR, glossy and glowing materials depend a lot on the estimate of the ambient light.

## Screen

*The game lives inside a phone: every cell is an app.*

![Screen: Home and Match, dark and light theme](directions/screen-screens.webp)

<p>
<img src="directions/screen-style.webp" width="300" alt="Screen: style sheet with light and dark palette, texts, buttons and pawns">
<img src="directions/screen-3d.webp" width="520" alt="Screen: 3D draft, white board with cells like app icons and rounded pawns on white bases">
</p>

It is the direction closest to the subject of the game, digital well-being: the cells are the apps people spend their time on.

| Role | Light | Dark |
| --- | --- | --- |
| primary | `#006B5C` | `#43DDC3` |
| primaryContainer | `#67FADE` | `#005045` |
| secondary (purple) | `#5B44D5` | `#C0C1FF` |
| tertiary (lime) | `#456800` | `#97DA20` |
| surface | `#F6FAFF` | `#111417` |
| onSurface | `#191C20` | `#DEE3E8` |
| error | `#C0000D` | `#FFB4A9` |

- **Fonts.** Sora for the titles and Nunito, which the app already uses, for the texts. Size: 82 KB plus 121 KB.
- **Shapes.** Rounded as in Material 3 (8, 12, 20, 28 and 32 dp), pill buttons and squircle cells like the icons of the apps.
- **Icons and mascot.** Material Rounded icons. The mascot stays in color, and in the top bar it becomes the icon of an app.
- **Board.** The cells are app icons on a home screen, the background is a gradient like a wallpaper and the path is a line of dots. The center of the board is a widget with the die.
- **Motion.** Standard scheme, like that of the phone. The pawns slide along the dots; a cell opens into the dialog the way an app opens, growing from its place.
- **3D.** White board with rounded corners, like a phone, and matte cells like icons. The pawns are soft shapes standing on a white base, like notification badges.

Strengths: it is the closest to Material 3, so it needs less custom code and is the easiest to make accessible. The metaphor speaks directly about the subject of the game. Nunito is already in the app.

Risks: it is the least neon of the three and may look like any other app; what remains of the identity of today is mostly the gradients of the dark theme. With cells shaped like apps, the question of the real logos matters more than in the others. In AR, a white board may look burnt out in a very bright room.

## Comparison

| | Circuit | Arcade | Screen |
| --- | --- | --- | --- |
| Link with the theme | cyber, technology | game, neon | digital well-being, apps |
| Continuity with the neon of today | good, above all in the dark theme | the strongest, in both themes | weak |
| Mascot | two tones | color sticker | in color and as app icon |
| Custom components (M2) | some: cut shapes, chip die | many: arcade button, bases, sticker | few |
| 3D models (M5) | medium: copper and pads | medium: bulbs and glossy materials | simple |
| Size of the fonts | 586 KB | 188 KB | 203 KB |
| Main risk | cold, plain light theme | visual noise | hard to recognize |

## Notes on the mockups

These points apply to any direction and are solved with the screens (M3).

- In a navigation bar with five items the Italian label of Settings, “Impostazioni”, doesn't fit: in Arcade it is cut and in the other two it touches the edge. The label can be shortened, or the text can be shown only on the selected item.
- In the Match there is empty space above and below the board. It can hold a larger board or the latest event of the match.
- In the mockups some apps share the same pictogram: Facebook, Instagram, Discord and Telegram have the same one, and Twitch uses that of YouTube. If pictograms are chosen, each app will have its own.
- The 3D drafts are there to show materials and shapes. They are simple shapes put together in Blender; the real models come with M5.

## Decisions to make

**1. Which direction?** One of the three can be taken as it is, or they can be combined, for example the palette of one with the board of another.

The recommendation is Arcade: Cyberopoli is a board game to play in a group, and this is the direction that looks most like a game and best carries on the neon and the mascot of today. Its risk, visual noise, is kept in check with one rule: bulbs, glows and bases only on the board, the die, the main button and the Home panel, while lists, settings and profile use the normal Material 3 components with the colors and the fonts of the direction.

**2. Real logos or pictograms for the social cells?** Today the game uses the real logos (`ic_youtube`, `ic_tiktok` and the others in `GameTypeCell.kt`); the mockups use pictograms.

- *Real logos:* they are recognized at once. But they have their own colors, and brand guidelines usually don't allow recoloring them or adding effects such as the neon glow, so they follow neither the palette nor the light and dark themes. The same goes for the textures of the 3D board.
- *Pictograms:* they follow palette and themes, and each app would have its own (a musical note for TikTok, a play sign for YouTube, a speech bubble for WhatsApp, a camera for Instagram and so on). The name of the app stays in the dialog of the cell and in the label for screen readers.

The recommendation is pictograms, with the name of the app always present in the dialog.
