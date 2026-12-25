<p align="center">
  <img src="docs/logo.png" alt="Cyberopoli app icon: a masked gentleman in a black top hat on a magenta background" width="128">
</p>

<h1 align="center">Cyberopoli</h1>

<p align="center">
  A multiplayer board game for Android about digital well-being, in the spirit of Monopoly.<br>
  Your real phone usage sets your starting points; social networks, quiz questions and hackers decide the rest.
</p>

<p align="center">
  Read in: English · <a href="README.it.md">Italiano</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-B70070?style=flat&labelColor=17101F" alt="Android 8.0 or later">
  <img src="https://img.shields.io/badge/Kotlin-2.5-B70070?style=flat&labelColor=17101F" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-B70070?style=flat&labelColor=17101F" alt="Jetpack Compose with Material 3">
  <img src="https://img.shields.io/badge/backend-Supabase-B70070?style=flat&labelColor=17101F" alt="Supabase backend">
  <img src="https://img.shields.io/badge/AR-ARCore%20%C2%B7%20SceneView-B70070?style=flat&labelColor=17101F" alt="Augmented reality with ARCore and SceneView">
  <img src="https://img.shields.io/badge/languages-EN%20%C2%B7%20IT-B70070?style=flat&labelColor=17101F" alt="Languages: English and Italian">
  <img src="https://img.shields.io/badge/license-MIT-B70070?style=flat&labelColor=17101F" alt="MIT license">
</p>

## Start here

| You want to | Go to |
|---|---|
| **Know what the game is about** | [How to play](#how-to-play): the board, the cells and how a match ends. |
| **See it first** | [What you get](#what-you-get): screenshots of the main screens. |
| **Know why it looks like this** | [Design](#design): the arcade, the fonts and the documents behind them. |
| **Run it on your phone** | [Build and run](#build-and-run): Android Studio or two Gradle commands. |
| **Set up the hacker generator** | [LLM server](#llm-server): the Ollama model that writes events from your usage data. |
| **Change the code** | [Development](#development): tests, checks and where things live. |
| **Something went wrong** | [Questions](#questions-people-ask): usage access, AR, the LLM server, guest names. |

[How to play](#how-to-play) · [What you get](#what-you-get) · [Design](#design) · [Build and run](#build-and-run) · [LLM server](#llm-server) ·
[Development](#development) · [Questions](#questions-people-ask)

## How to play

Two or more players meet in a lobby, by scanning its QR code or typing its six-character code. Everyone starts with
**Internet points** computed from their own phone: 60, minus one point for every two hours of use in the last week,
never below 40. Then you take turns rolling a die and moving around a 16-cell board.

| Cell | What happens when you stop there |
|---|---|
| **Start** | Passing it completes a round and gives you 10 points. |
| **TikTok, Facebook, YouTube, WhatsApp** | Free: subscribe to the social for the price shown. Already subscribed: publish content for one, two or three of your laps (10–15 points, 5 more for each extra lap). Someone else's content: pay its owner, up to the points you have. |
| **Chance** (×4) | A multiple-choice question on digital well-being: the right answer wins its points, a wrong one loses them. 50 questions, none repeated in a match. |
| **Hacker** (×3) | An event that costs you points, like "you check your phone while someone is talking to you". 40 are built in; up to 5 more are written by an LLM from your own usage data. |
| **VPN** | Until the end of your round you don't pay for other players' content. |
| **Block player** | Pick a player: they skip their next turn. |
| **Block content** | Pick a player: you no longer pay for their content. |
| **Broken router** | You skip your next turn. |

The match ends for everyone when a player completes the fifth round. Each score is added to the player's profile, and
the highest score counts as a win.

## What you get

| | |
|---|---|
| <img src="docs/screenshots/en/login.webp" alt="Login screen in the dark theme, with the Cyberopoli mascot outlined in neon and the Log in, Sign up and Guest tabs" width="270"> | <img src="docs/screenshots/en/home.webp" alt="Home screen in the dark theme: welcome card with 120 Internet points and the New game button, most used apps of the week, latest matches" width="270"> |
| *Sign in with email or Google, or play as a guest* | *Home: your points, your most used apps and your latest matches* |
| <img src="docs/screenshots/en/lobby.webp" alt="Lobby with its code, two players marked Ready and the Exit, Not ready and Start buttons" width="270"> | <img src="docs/screenshots/en/board.webp" alt="Game board in the light theme: the 16 cells, the pawns of four players, the die in the middle and the Roll the dice button" width="270"> |
| *Lobby: share the code, get ready, start* | *The board, the players and your points* |
| <img src="docs/screenshots/en/subscribe.webp" alt="Dialog offering to subscribe to Facebook for 9 Internet points" width="270"> | <img src="docs/screenshots/en/chance.webp" alt="Chance question: what is a good practice to maintain balanced smartphone use, with four answers" width="270"> |
| *A free social: subscribe, then publish content there* | *Chance: answer and win or lose points* |
| <img src="docs/screenshots/en/hacker.webp" alt="Hacker event: Distracted Conversation, lose 3 points" width="270"> | <img src="docs/screenshots/en/ranking.webp" alt="Ranking with your position, the podium of the top three and the other players" width="270"> |
| *Hacker: an event that costs you points* | *Ranking: your position and the podium* |
| <img src="docs/screenshots/en/instructions.webp" alt="Game instructions dialog on its first page" width="270"> | <img src="docs/screenshots/en/dark.webp" alt="Game board in the dark theme, with neon cells and light bulbs" width="270"> |
| *Game instructions, page by page* | *Dark theme* |

| Screen | What is on it |
|---|---|
| **Sign in** | Email and password, Google, or guest with just a name. Password reset by email with a one-time code. |
| **Home** | Your welcome card, the buttons to play, your most used apps of the week and your latest matches. Registered users only. |
| **Scan** | The camera reads a lobby's QR code; you can also type the code or create a lobby with a random one. |
| **Lobby** | The players and who is ready. The host starts the match. Leaving the app for more than a minute takes you out. |
| **Game** | The board, the players with their color and points, your actions (roll, move, subscribe, publish, pass) and the dialogs of each cell. **AR Mode** shows the same board and pawns on a table through the camera. |
| **Profile** | Avatar, name, total score, matches and wins; edit name or password. Registered users only. |
| **Ranking** | The podium, your position and the full list by total score. Registered users only. |
| **Settings** | Theme (light, dark, system), language (English, Italian), game instructions; for registered users also change password and sign out. |

Each player has the same color and shape on every phone, in the legend, on the board and as an AR pawn.

## Design

The game is an arcade cabinet: lit by neon signs in the dark theme, in daylight in the light one. Nothing is told by
color alone: every player has a color and a shape, every result an icon and a word.

| | |
|---|---|
| <img src="docs/design/models/board-after.webp" alt="The AR board: a dark cabinet with neon cells, light bulbs and pawns" width="400"> | <img src="docs/design/models/pawns-after.webp" alt="Three AR pawns: a red one with a triangular head, a green one with a round head, a yellow one with a diamond head" width="400"> |
| *The board in AR* | *A shape for every player* |

| Document | What is in it |
|---|---|
| [Design system](docs/design/design-system.md) | Colors, type, spacing, motion, every component and the 3D models. |
| [Visual directions](docs/design/visual-directions.md) | The three looks that were compared, and why this one won. |
| [Audit](docs/design/audit.md) | What was wrong with the old interface. |
| [Roadmap](docs/design/roadmap.md) | How the work was split, from screenshot tests to the last polish. |

The fonts are [Bungee](https://fonts.google.com/specimen/Bungee) and [Rubik](https://fonts.google.com/specimen/Rubik),
under the SIL Open Font License; their licenses ship with the app, in
[`assets/licenses`](Cyberopoli/app/src/main/assets/licenses).

## Build and run

There is no published APK: build it from the source.

| You need | Notes |
|---|---|
| **JDK 17** | Gradle 9.9 and AGP 9.5 run on 17 or later. Android Studio ships one. |
| **Android SDK** | Platform 37.1 is downloaded by Gradle the first time. |
| **A phone with Android 8.0 or later** | AR mode needs a device [supported by ARCore](https://developers.google.com/ar/devices). |

```bash
cd Cyberopoli
./gradlew installDebug        # builds and installs on the connected phone or emulator
```

Or open the `Cyberopoli` folder in Android Studio and press Run ▶.

Before you join a lobby the app asks for **usage access**, in Android's settings: it reads how long you used your apps
this week to compute your starting points and to write the hacker events. Nothing else is read.

## LLM server

The LLM server is optional. At the start of a match the app sends a summary of your usage (top apps, weekly hours,
sessions, unlocks) to an [Ollama](https://ollama.com) server and gets back up to five hacker events written for you. The
model is in [`cyberopoli_model`](cyberopoli_model): Llama 3 with a system prompt that asks for short, ironic penalties
as JSON.

```bash
ollama create cyberopoli_model -f cyberopoli_model
ollama serve                  # listens on port 11434 by default
```

Then put the server's address in `Cyberopoli/local.properties`, which stays out of git, and build the app again:

```properties
llm.url=http://192.168.1.10:11434
```

Without that line the app sends nothing and the match uses only the built-in events, as it does when the server can't
be reached. With an `http://` address the usage data travels unencrypted, so use one only on your own network; anywhere
else the server needs `https://`.

## Development

```bash
cd Cyberopoli
./gradlew testDebugUnitTest   # unit, ViewModel, repository and Compose tests on the JVM
./gradlew lintDebug ktlintCheck detekt
./gradlew koverLogDebug       # line coverage
./gradlew recordRoborazziDebug   # redraws the screenshots in app/src/test/screenshots
```

| Check | What it covers |
|---|---|
| **Unit tests** | The game rules (`GameRules`), scoring, the board, the question catalogs, the LLM client, model serialization. |
| **ViewModel tests** | Sign-in, lobby and game flows with fake repositories, including turns, rounds and blocks. |
| **Repository tests** | Game, lobby and ranking queries against a fake Supabase that answers like PostgREST. |
| **Compose tests** | Components, screens and the board, rendered with Robolectric. |
| **Screenshots** | Every screen in light, dark and with 200% text, recorded with Roborazzi. |
| **AR models** | The `.glb` files against the board and the colors of the game. |
| **Lint, ktlint, detekt** | Android lint, formatting, and code smells; detekt's existing findings are listed in `config/detekt/baseline.xml`. |
| **On a device** | What can't be automated (AR, camera, two phones): [`docs/manual-test-checklist.md`](docs/manual-test-checklist.md). |

Every push runs all of them on GitHub ([`ci.yml`](.github/workflows/ci.yml)). Dependabot opens a weekly pull request
when a library has a new version.

<details>
<summary><b>Tech stack</b></summary>

| Area | Libraries |
|---|---|
| **UI** | Jetpack Compose, Material 3, Navigation Compose, Koin for dependency injection |
| **Backend** | Supabase: Auth (email, Google, anonymous), Postgrest, Realtime for lobby and game updates |
| **Network** | Ktor client with OkHttp, kotlinx.serialization |
| **Camera and QR** | CameraX, ML Kit barcode scanning |
| **Augmented reality** | ARCore and SceneView, with the board and pawns as `.glb` models |
| **Storage** | DataStore for theme and language; per-app language through AppCompat |

</details>

<details>
<summary><b>Project layout</b></summary>

| Path | Contents |
|---|---|
| `Cyberopoli/app/src/main/java/.../data/models/game/GameRules.kt` | The rules: movement, rounds, turns, what happens on each cell, payments, scores |
| `.../data/models/game/BoardConfig.kt` | The 16 cells of the board and their order |
| `.../data/models/game/questions/` | The 50 chance questions and 40 hacker events |
| `.../data/repositories/` | Supabase access, one repository per area, each behind an interface |
| `.../data/services/LLMService.kt` | Client of the Ollama server |
| `.../ui/theme/`, `.../ui/components/` | Colors, type, shapes and the shared components |
| `.../ui/screens/` | One folder per screen, with its `view` and `viewmodel` |
| `.../ui/screens/ar/` | AR mode |
| `.../util/` | Usage stats, player colors, avatars, timestamps |
| `Cyberopoli/app/src/main/assets/models/` | Board and pawn models for AR |
| `Cyberopoli/app/src/test/` | Tests; fakes and fixtures in `testing/`, screenshots in `screenshots/` |
| `Cyberopoli/config/detekt/` | detekt configuration and baseline |
| `cyberopoli_model` | Ollama model file for the hacker events |
| `design/blender/` | Scripts that generate the AR models with Blender |
| `docs/` | Logo, screenshots, design documents, manual test checklist, database schema (`Cyberopoli.ddl`) and the scripts that changed it over time (`db/`) |

</details>

<details>
<summary><b>Where to change things</b></summary>

| You want to change | Look at |
|---|---|
| A rule, the number of rounds, the points for a lap | `GameRules.kt` |
| Which cell is where | `BoardConfig.kt` |
| Questions and events | `questions/ChanceQuestions.kt`, `questions/HackerStatements.kt`, with their text in `res/values/strings.xml` and `res/values-it/strings.xml` |
| The prompt sent to the LLM | `generateDigitalWellBeingStatements()` in `GameRepository.kt` |
| Colors and theme | `ui/theme/`, after [`docs/design/design-system.md`](docs/design/design-system.md) |
| The AR board and pawns | `design/blender/scripts/`, then run them with Blender 5.3 |
| The Supabase project | `SupabaseModule.kt`; [`docs/Cyberopoli.ddl`](docs/Cyberopoli.ddl) creates the database on a new one |

</details>

## Questions people ask

<details>
<summary><b>Why does the app want usage access?</b></summary>

Your starting points depend on how much you used the phone in the last week, and the hacker events written by the LLM
quote your most used apps. The app reads only usage times, sessions and unlocks, and sends that summary only to the LLM
server, if you set one up. Without the permission you can't join a match.

</details>

<details>
<summary><b>AR mode doesn't start.</b></summary>

It needs a phone supported by ARCore with Google Play Services for AR installed (the Play Store installs it the first
time). Move the phone slowly over a table until the surface is detected, then press **Place the board**.

</details>

<details>
<summary><b>The hacker events are always the same ones.</b></summary>

No [LLM server](#llm-server) is set up, or it didn't answer, so the match uses only the 40 built-in events. Check that
`llm.url` is in `local.properties` and that the server is running and reachable from the phone.

</details>

<details>
<summary><b>"This name is already used by another player".</b></summary>

Names are unique across all players, guests included, so a guest can't take a name that someone already has. Choose
another one; a name you used as a guest before is taken by that old guest too.

</details>

<details>
<summary><b>I was taken out of the lobby.</b></summary>

Leaving the app for more than a minute during a lobby or a match removes you from it, so the others aren't left waiting.

</details>

Cyberopoli is the thesis project for the Engineering and Computer Science degree at the University of Bologna.

Released under the [MIT license](LICENSE).
