<p align="center">
  <img src="docs/logo.png" alt="Cyberopoli app icon: a masked gentleman in a top hat and tuxedo in front of a digital city" width="128">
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
  <img src="https://img.shields.io/badge/Android-8.0%2B-008000?style=flat&labelColor=0a0a0a" alt="Android 8.0 or later">
  <img src="https://img.shields.io/badge/Kotlin-2.4-008000?style=flat&labelColor=0a0a0a" alt="Kotlin 2.4">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-008000?style=flat&labelColor=0a0a0a" alt="Jetpack Compose with Material 3">
  <img src="https://img.shields.io/badge/backend-Supabase-008000?style=flat&labelColor=0a0a0a" alt="Supabase backend">
  <img src="https://img.shields.io/badge/AR-ARCore%20%C2%B7%20SceneView-008000?style=flat&labelColor=0a0a0a" alt="Augmented reality with ARCore and SceneView">
  <img src="https://img.shields.io/badge/languages-EN%20%C2%B7%20IT-008000?style=flat&labelColor=0a0a0a" alt="Languages: English and Italian">
  <img src="https://img.shields.io/badge/license-MIT-008000?style=flat&labelColor=0a0a0a" alt="MIT license">
</p>

## Start here

| You want to | Go to |
|---|---|
| **Know what the game is about** | [How to play](#how-to-play): the board, the cells and how a match ends. |
| **See it first** | [What you get](#what-you-get): screenshots of the main screens. |
| **Run it on your phone** | [Build and run](#build-and-run): Android Studio or two Gradle commands. |
| **Set up the hacker generator** | [LLM server](#llm-server): the Ollama model that writes events from your usage data. |
| **Change the code** | [Development](#development): tests, checks and where things live. |
| **Something went wrong** | [Questions](#questions-people-ask): usage access, AR, the LLM server, guest names. |

[How to play](#how-to-play) · [What you get](#what-you-get) · [Build and run](#build-and-run) · [LLM server](#llm-server) ·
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
| <img src="docs/screenshots/en/login.png" alt="Login screen with the Cyberopoli mascot and the Login, Sign Up and Guest tabs" width="270"> | <img src="docs/screenshots/en/lobby.png" alt="Lobby with its code, one player marked Ready and the Not ready, Exit and Start buttons" width="270"> |
| *Sign in with email or Google, or play as a guest* | *Lobby: share the code, get ready, start* |
| <img src="docs/screenshots/en/board.png" alt="Game board with the 16 cells, the player's avatar on Start, the player legend and the Roll Dice button" width="270"> | <img src="docs/screenshots/en/subscribe.png" alt="Dialog offering to subscribe to Facebook for 9 Internet points" width="270"> |
| *The board, the players and your points* | *A free social: subscribe, then publish content there* |
| <img src="docs/screenshots/en/chance.png" alt="Chance question: why can smartphones at night be harmful, with four answers" width="270"> | <img src="docs/screenshots/en/hacker.png" alt="Hacker event: Distracted Conversation, lose 3 points" width="270"> |
| *Chance: answer and win or lose points* | *Hacker: an event that costs you points* |
| <img src="docs/screenshots/en/instructions.png" alt="Game instructions dialog on its first page" width="270"> | <img src="docs/screenshots/en/dark.png" alt="Game board in the dark theme" width="270"> |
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

Each player has the same color on every phone, in the legend, on the board and as an AR pawn.

## Build and run

There is no published APK: build it from the source.

| You need | Notes |
|---|---|
| **JDK 17** | Gradle 9.9 and AGP 9.5 run on 17 or later. Android Studio ships one. |
| **Android SDK** | Platform 37.1 is downloaded by Gradle the first time. |
| **`Cyberopoli/app/google-services.json`** | Not in the repository. The Google services plugin needs it to build. |
| **A phone with Android 8.0 or later** | AR mode needs a device [supported by ARCore](https://developers.google.com/ar/devices). |

```bash
cd Cyberopoli
./gradlew installDebug        # builds and installs on the connected phone or emulator
```

Or open the `Cyberopoli` folder in Android Studio and press Run ▶.

Before you join a lobby the app asks for **usage access**, in Android's settings: it reads how long you used your apps
this week to compute your starting points and to write the hacker events. Nothing else is read.

## LLM server

At the start of a match the app sends a summary of your usage (top apps, weekly hours, sessions, unlocks) to an
[Ollama](https://ollama.com) server and gets back up to five hacker events written for you. The model is in
[`cyberopoli_model`](cyberopoli_model): Llama 3 with a system prompt that asks for short, ironic penalties as JSON.

```bash
ollama create cyberopoli_model -f cyberopoli_model
ollama serve                  # listens on port 11434 by default
```

The server address is `baseUrl` in [`LLMService.kt`](Cyberopoli/app/src/main/java/com/unibo/cyberopoli/data/services/LLMService.kt).
It is plain HTTP, which is why the manifest allows cleartext traffic. If the server can't be reached, the match uses
only the built-in events.

## Development

```bash
cd Cyberopoli
./gradlew testDebugUnitTest   # unit, ViewModel, repository and Compose tests on the JVM
./gradlew lintDebug ktlintCheck detekt
./gradlew koverLogDebug       # line coverage
```

| Check | What it covers |
|---|---|
| **Unit tests** | The game rules (`GameRules`), scoring, the board, the question catalogs, the LLM client, model serialization. |
| **ViewModel tests** | Sign-in, lobby and game flows with fake repositories, including turns, rounds and blocks. |
| **Repository tests** | Game, lobby and ranking queries against a fake Supabase that answers like PostgREST. |
| **Compose tests** | Password change and match history, rendered with Robolectric. |
| **Lint, ktlint, detekt** | Android lint, formatting, and code smells; detekt's existing findings are listed in `config/detekt/baseline.xml`. |
| **On a device** | What can't be automated (AR, camera, two phones): [`docs/manual-test-checklist.md`](docs/manual-test-checklist.md). |

Every push runs all of them on GitHub ([`ci.yml`](.github/workflows/ci.yml)); the workflow reads
`google-services.json` from the `GOOGLE_SERVICES_JSON` repository secret. Dependabot opens a weekly pull request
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
| `.../ui/screens/` | One folder per screen, with its `view` and `viewmodel` |
| `.../ui/screens/ar/` | AR mode |
| `.../util/` | Usage stats, player colors, avatars, timestamps |
| `Cyberopoli/app/src/main/assets/models/` | Board and pawn models for AR |
| `Cyberopoli/app/src/test/` | Tests; fakes and fixtures in `testing/` |
| `Cyberopoli/config/detekt/` | detekt configuration and baseline |
| `cyberopoli_model` | Ollama model file for the hacker events |
| `docs/` | Logo, screenshots, database schema (`Cyberopoli.ddl`), manual test checklist |

</details>

<details>
<summary><b>Where to change things</b></summary>

| You want to change | Look at |
|---|---|
| A rule, the number of rounds, the points for a lap | `GameRules.kt` |
| Which cell is where | `BoardConfig.kt` |
| Questions and events | `questions/ChanceQuestions.kt`, `questions/HackerStatements.kt`, with their text in `res/values/strings.xml` and `res/values-it/strings.xml` |
| The prompt sent to the LLM | `generateDigitalWellBeingStatements()` in `GameRepository.kt` |
| Colors and theme | `ui/theme/Color.kt`, `ui/theme/Theme.kt` |
| The Supabase project | `SupabaseModule.kt` |

</details>

## Questions people ask

<details>
<summary><b>Why does the app want usage access?</b></summary>

Your starting points depend on how much you used the phone in the last week, and the hacker events written by the LLM
quote your most used apps. The app reads only usage times, sessions and unlocks, and sends that summary only to the LLM
server. Without the permission you can't join a match.

</details>

<details>
<summary><b>AR mode doesn't start.</b></summary>

It needs a phone supported by ARCore with Google Play Services for AR installed (the Play Store installs it the first
time). Move the phone slowly over a table until the surface is detected, then press **Place the board**.

</details>

<details>
<summary><b>The hacker events are always the same ones.</b></summary>

The LLM server didn't answer, so the match uses only the 40 built-in events. Check that the server in `LLMService.kt`
is running and reachable from the phone.

</details>

<details>
<summary><b>I entered as a guest and the lobby stays on "Loading".</b></summary>

The name you chose is already used by another player. Guest names must be unique, and at the moment the app doesn't
say so. Clear the app's data, or reinstall it, and enter with another name.

</details>

<details>
<summary><b>I was taken out of the lobby.</b></summary>

Leaving the app for more than a minute during a lobby or a match removes you from it, so the others aren't left waiting.

</details>

Cyberopoli is the thesis project for the Engineering and Computer Science degree at the University of Bologna.

Released under the [MIT license](LICENSE).
