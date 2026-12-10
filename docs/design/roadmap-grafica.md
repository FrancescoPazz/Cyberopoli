# Roadmap grafica di Cyberopoli

Questa roadmap divide il restyling in sette milestone, da M0 a M6. Ogni milestone è un branch che parte da `develop` aggiornato e diventa una PR verso `develop`. I valori (colori, font, misure, testi) vengono dal [design system](design-system.md), che resta la fonte: se durante il lavoro un valore deve cambiare, si aggiorna prima quel documento. I problemi di partenza sono descritti nell'[audit](audit.md), e la divisione in milestone segue la sua sezione 8.

- **Obiettivo:** portare tutta l'app alla direzione Sala giochi, in tema chiaro e scuro, senza cambiare le regole del gioco.
- **Come:** il tema (M1) porta colori, font, forme e movimento in tutta l'app. I componenti (M2) usano il tema, le schermate (M3) e la partita (M4) usano i componenti, i modelli AR (M5) seguono gli stessi colori. M0 fotografa le schermate prima di ogni cambiamento, M6 chiude il lavoro.
- **Tecnologie:** Kotlin 2.4.21, AGP 9.5.3, Compose BOM 2026.12.00 con Material3 1.5.0, Material Icons 1.7.8, Robolectric 4.18.1, Roborazzi 1.81.0 (l'unica dipendenza nuova), Blender 5.3 in background.
- **Percorsi:** come nel design system. I test stanno in `Cyberopoli/app/src/test/java/com/unibo/cyberopoli/` e i comandi Gradle si lanciano da `Cyberopoli/`.

## Panoramica

| Milestone | Branch | Contenuto |
| --- | --- | --- |
| M0 | `feature/ui-screenshot-tests` | test con screenshot delle schermate di oggi |
| M1 | `feature/ui-design-tokens` | tema: colori, font, forme, movimento, colori di gioco, finestra di avvio |
| M2 | `feature/ui-components` | componenti condivisi, barre, pittogrammi, dialog di gioco |
| M3 | `feature/ui-screens` | accesso, home, lobby, classifica, profilo, impostazioni, scansione, caricamento |
| M4 | `feature/ui-game-board` | partita: tabellone 2D, dado, pedine, animazioni, interfaccia sopra l'AR |
| M5 | `feature/ar-models` | modelli 3D, posizione delle pedine in AR, pulizia degli assets |
| M6 | `feature/ui-polish` | icona, risorse inutilizzate, rimozione dei mockup, accessibilità, README EN e IT |

Le milestone si fanno in quest'ordine, una alla volta. La partita sta in M4 e non in M3 perché il suo restyling coincide con il tabellone 2D. M5 dipende solo da M1 (colori) e da M2 (pittogrammi), quindi si può anticipare se serve.

## Vincoli comuni

Valgono per ogni milestone e fanno parte dei suoi criteri di accettazione.

- **`main` non si tocca.** Niente checkout per modificarlo, commit, push, merge, rebase, cherry-pick, reset o force-push su `main`, niente PR verso `main` né modifiche alle sue impostazioni. Se un comando o uno script lo propone, ci si ferma e si chiede.
- **PR solo verso `develop`,** sempre con `gh pr create --base develop`, perché il branch predefinito del repository è `main`. Il merge non fa parte della milestone: si aspetta l'ok.
- **La logica non cambia:** `data/models/game/GameRules.kt`, `data/models/game/BoardConfig.kt`, i repository, i ViewModel, Supabase e il servizio LLM. L'unica eccezione ammessa è lo stato puramente visivo di un ViewModel, da segnalare nella PR. Oggi è previsto un solo caso, in M3.
- **Controlli prima di ogni commit:** `./gradlew testDebugUnitTest lintDebug ktlintCheck detekt`, tutti verdi. Nessuna voce nuova nella baseline di detekt.
- **Qualità minima:** tema chiaro e scuro; stringhe in `values/` e `values-it/`; contrasto WCAG AA; elementi toccabili da almeno 48 × 48 dp; con “Rimuovi animazioni” ogni schermata arriva allo stato finale. È la checklist della sezione Accessibilità del design system.
- **Dipendenze:** nessuna nuova oltre a Roborazzi. Icone da Material Icons, animazioni dalle API di Compose.
- **Commit e PR:** commit piccoli, ognuno descritto da una frase in inglese che inizia con un verbo. Ogni PR ha gli screenshot prima e dopo.

## Punti da controllare in ogni revisione

Sono casi che il design system implica ma che è facile non vedere. Ognuno ha un controllo nella milestone indicata.

1. **Nomi lunghi e testo grande.** Un nome utente da 22 caratteri e il testo al 200% non devono tagliare nulla senza ellissi: chip dei giocatori, lobby, classifica, barre. I dati di esempio di M0 contengono “Bartolomeo_Cyberpunk99”, e ogni schermata ha la variante con il testo al 200%.
2. **Pedine sulla stessa casella e spostamenti che non vengono dal dado**, come i blocchi e le caselle pericolo. In M4 un'immagine mette due pedine sulla stessa casella e `MoveStepsTest` copre gli spostamenti senza dado.
3. **“Rimuovi animazioni” attivo.** Dado, pedine e lampadine mostrano lo stato finale. Si controlla sull'emulatore in M4, e in revisione si verifica che la UI non abbia cicli scritti con `delay`.
4. **Tema dell'app diverso da quello del sistema.** La finestra di avvio segue il sistema, il contenuto segue l'impostazione dell'app. Si controlla sull'emulatore in M1.
5. **Android 8 (API 26 e 27).** Sotto Android 9 non ci sono aloni colorati, e gli avatar non devono esaurire la memoria. In M3 c'è uno screenshot della Home ad API 26.

## Come si lavora a una milestone

1. `git fetch && git checkout develop && git pull`, poi `git checkout -b <branch>`.
2. I compiti si fanno in ordine, con almeno un commit per compito; in M3 almeno uno per schermata.
3. Da M1 in poi, ogni compito che cambia l'aspetto registra gli screenshot con `./gradlew recordRoborazziDebug`, e prima del commit si guardano tutte le immagini cambiate. Le immagini si committano una volta sola, nell'ultimo compito della milestone: così la storia di git non accumula una serie completa (circa 2,5 MB) per ogni compito.
4. Push e `gh pr create --base develop`. La descrizione dice cosa cambia e perché, mette affiancati il prima e il dopo delle schermate principali (le immagini di `develop` e quelle del branch) e riporta l'esito dei controlli. Anche la scheda “Files changed” di GitHub mostra il confronto delle immagini.
5. Le correzioni chieste in revisione vanno sullo stesso branch. La milestone successiva parte da `develop` aggiornato, dopo il merge.

## M0: test con screenshot

**Branch:** `feature/ui-screenshot-tests`

**Obiettivo:** fotografare le schermate di oggi prima di qualsiasi cambiamento, in tema chiaro, in tema scuro e con il testo al 200%. Da qui in poi ogni PR mostra il prima e il dopo, e una schermata che cambia per sbaglio compare nel diff.

**File**

- `Cyberopoli/gradle/libs.versions.toml`: versione `roborazzi = "1.81.0"`, librerie `io.github.takahirom.roborazzi:roborazzi` e `roborazzi-compose`, plugin `io.github.takahirom.roborazzi`.
- `Cyberopoli/app/build.gradle.kts`: il plugin e le due librerie come `testImplementation`.
- Nuovi `screenshots/ScreenshotTest.kt` e `screenshots/SampleData.kt` fra i test.
- Nuova cartella `Cyberopoli/app/src/test/screenshots/` con le immagini registrate.

**Interfacce**

- `enum class Variant(val dark: Boolean, val fontScale: Float)`, con `Light(false, 1f)`, `Dark(true, 1f)` e `LargeText(false, 2f)`.
- `class ScreenshotTest(private val variant: Variant)`, con `@RunWith(ParameterizedRobolectricTestRunner::class)`, `@GraphicsMode(GraphicsMode.Mode.NATIVE)` e `@Config(qualifiers = "it-w411dp-h914dp-xxhdpi")`: un telefono comune, in italiano perché è la lingua con i testi più lunghi.
- `private fun snap(name: String, content: @Composable () -> Unit)`: imposta la scala del testo con `RuntimeEnvironment.setFontScale` prima di avviare l'activity, così vale anche per i dialog, che hanno una finestra loro. Poi mostra `content` dentro `CyberopoliTheme(darkTheme = variant.dark)` e salva tutto lo schermo, dialog compresi, con `captureScreenRoboImage` in `src/test/screenshots/<name>_<variant>.png`, con `resizeScale = 0.5`. Gli orari sono in UTC, così le immagini non cambiano con l'ora legale.
- Ogni schermata gira sulla sua rotta vera dentro un `NavHost`, così la barra in alto mostra lo stesso titolo dell'app.
- Un test per immagine: `auth`, `home`, `lobby`, `game`, `gameDialog` (domanda Chance), `questionResult`, `ranking`, `profile`, `settings`, `scan` e `loading`. Con le tre varianti sono 33 immagini.
- I dati di esempio riusano `testing/Fixtures.kt` (`user`, `lobby`, `member`, `game`, `player`) e le caselle di `BoardConfig.kt`, che si leggono soltanto. Uno dei giocatori si chiama “Bartolomeo_Cyberpunk99”. Gli `State` dei Params sono `mutableStateOf`, le funzioni non fanno nulla.

**Compiti**

- [ ] Aggiungere Roborazzi alla build. Controllo: `./gradlew :app:tasks --all` elenca `recordRoborazziDebug` e `verifyRoborazziDebug`.
- [ ] Scrivere `ScreenshotTest`. Controllo: `./gradlew testDebugUnitTest` passa e `git status` non mostra immagini nuove, perché senza le opzioni di Roborazzi i test compongono le schermate ma non salvano nulla.
- [ ] Registrare con `./gradlew recordRoborazziDebug` e aprire le 33 immagini: ognuna mostra la schermata con i dati di esempio, non un caricamento o uno schermo vuoto.
- [ ] Controllare che `./gradlew verifyRoborazziDebug` passi subito dopo, sulla stessa macchina.
- [ ] Controlli, commit, PR con alcune immagini e il peso totale della cartella.

**Criteri di accettazione**

- Le 33 immagini sono in `app/src/test/screenshots/`.
- `testDebugUnitTest` passa in locale e in CI e non scrive immagini; `verifyRoborazziDebug` passa in locale.
- Nessun file di `src/main` cambia.

**Rischi**

- Il plugin potrebbe non funzionare con AGP 9.5.3. In quel caso resta solo la libreria, e la registrazione si attiva passando la proprietà `roborazzi.test.record` ai test dalla configurazione di Gradle (`testOptions.unitTests.all`). In M0 il plugin ha funzionato.
- Robolectric disegna il testo in modo leggermente diverso su Windows e su Linux. Per questo la CI non confronta le immagini: si registrano e si confrontano in locale, sempre sulla stessa macchina.
- Gli avatar da 2000 px pesano molto anche nei test. Se la memoria non basta, i test ricevono `maxHeapSize = "2g"`; M3 riduce gli avatar.
- AR e anteprima della fotocamera non funzionano in Robolectric. L'AR resta fuori, e la scansione si fotografa nello stato senza permesso della fotocamera.
- Ogni nuova registrazione aggiunge immagini alla storia di git. Se le 33 immagini superano 3 MB, `resizeScale` scende a 0,35.

## M1: token del tema

**Branch:** `feature/ui-design-tokens`

**Obiettivo:** il tema contiene i valori del design system e li porta in tutta l'app. Layout e componenti restano quelli di oggi: cambiano colori, font, forme dei componenti Material, movimento e colori dei giocatori. In tema scuro l'avvio non mostra più una finestra bianca.

**File**

- `ui/theme/Color.kt`: i 48 ruoli chiari e scuri della tabella “Schema colori”. Spariscono gli schemi a contrasto medio e alto.
- `ui/theme/Theme.kt` e `ui/theme/Type.kt`; nuovi `ui/theme/Shape.kt` e `ui/theme/GameColors.kt`.
- `util/PlayerColorUtils.kt`: i cinque colori della tabella “Colori di gioco”.
- `ui/components/UserAvatarInfo.kt`: il saluto della Home passa a `titleLarge`, perché contiene il nome utente.
- `ui/screens/game/view/composables/PlayerLegend.kt`: il nome prende lo spazio rimasto e va a capo, così con Rubik al 200% il punteggio resta intero.
- Font: `bungee_regular.ttf`, `rubik_regular.ttf`, `rubik_medium.ttf`, `rubik_semibold.ttf` e `rubik_bold.ttf` passano da `app/src/debug/res/font/` a `app/src/main/res/font/`; `Bungee-OFL.txt` e `Rubik-OFL.txt` passano da `app/src/debug/font-licenses/` a `app/src/main/assets/licenses/`; `res/font/ic_font.ttf` e `ic_font_bold.ttf` si eliminano.
- `res/values/themes.xml`, `res/values/colors.xml` e il nuovo `res/values-night/colors.xml`.
- Nuovi test `ui/theme/ContrastTest.kt`, `ui/theme/GameColorsTest.kt` (i colori di gioco dei due temi) e `ui/theme/WindowBackgroundTest.kt` (la finestra di avvio uguale a surface, con e senza `night`).

**Interfacce**

- `fun CyberopoliTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit)`. Perde `contrastLevel` e `dynamicColor`, che `ui/navigation/Navigation.kt` non passa. Dentro chiama `MaterialTheme(colorScheme, motionScheme = MotionScheme.expressive(), shapes = CyberopoliShapes, typography = CyberopoliTypography)` e fornisce `LocalGameColors`.
- `@Immutable data class GameColors(val ink: Color, val bulbOn: Color, val bulbOff: Color, val dieFace: Color)`, con `LocalGameColors` (`staticCompositionLocalOf`) e `val MaterialTheme.gameColors: GameColors` (`@Composable @ReadOnlyComposable`). In tema scuro `ink` vale primary, come prevede il design system, così i componenti del cabinato usano un solo token per i bordi. `bulbOff` è onSurface al 14% del suo tema.
- `val CyberopoliShapes: Shapes`, con angoli da 10, 16, 22, 28 e 36 dp, da extraSmall a extraLarge.
- `val Bungee: FontFamily`, `val Rubik: FontFamily` (Regular, Medium, SemiBold, Bold) e `val CyberopoliTypography: Typography`, con i 15 stili della tabella “Tipografia”.

**Compiti**

- [ ] Scrivere per primo `ContrastTest`: in entrambi gli schemi il rapporto WCAG di 26 coppie di testo deve essere almeno 4,5, e quello di 3 coppie grafiche almeno 3. Con la palette di oggi il test fallisce.
  - Testo: ogni ruolo “on” sul suo colore, per primary, secondary, tertiary, error e i loro container (8); onBackground su background; onSurface e onSurfaceVariant su surface e su surfaceContainerHighest (4); onSurfaceVariant su surfaceVariant; inverseOnSurface e inversePrimary su inverseSurface (2); primary su surface e su surfaceContainerHigh, secondary e tertiary su surface, error su surface e su surfaceContainerHigh (6); onPrimaryFixed e onPrimaryFixedVariant su primaryFixed, onSecondaryFixed su secondaryFixed, onTertiaryFixed su tertiaryFixed (4).
  - Grafica: outline su surface e su surfaceContainerHigh, primary su surfaceContainerHighest.
- [ ] Colori e tema in `Color.kt` e `Theme.kt`. Il test passa.
- [ ] Font, licenze e `Type.kt`. Controllo: nel progetto non resta nessun riferimento a `ic_font`.
- [ ] Forme, `GameColors` e `MotionScheme.expressive()`.
- [ ] Colori dei giocatori. `PlayerColorsTest` continua a passare.
- [ ] Finestra di avvio: tema `Theme.AppCompat.DayNight.NoActionBar` e `android:windowBackground` uguale a surface, cioè `#FBF8FF` e `#17101F`. Controllo sull'emulatore con il sistema in chiaro e l'app forzata in scuro, e viceversa.
- [ ] I tre testi in `headlineMedium` e `headlineSmall` ora escono in Bungee: quelli più lunghi di tre parole passano a `titleLarge`.
- [ ] Screenshot nuovi, controlli, PR.

**Criteri di accettazione**

- `ContrastTest` passa, e i valori di `Color.kt` coincidono con la tabella del design system (si controlla riga per riga in revisione).
- In `src/main` gli unici font sono Bungee e Rubik, e le loro licenze finiscono nell'APK.
- In tema scuro l'app si apre senza lampo bianco.
- Negli screenshot con il testo al 200% non ci sono testi tagliati in più rispetto a M0.

**Rischi**

- I 14 colori scritti a mano nelle schermate restano fino a M2 e M3, e accanto alla palette nuova possono stonare. La PR li elenca, ognuno con la milestone in cui sparisce.
- Rubik è più largo di Nunito, quindi le etichette già al limite (barra di navigazione, barra di gioco) possono andare a capo. Si vede negli screenshot e si sistema in M2.
- La finestra segue il tema del sistema, mentre l'app può forzarne un altro: in quel caso all'avvio si vede per un attimo il colore del sistema. È un limite accettato, perché evitarlo vorrebbe dire leggere l'impostazione prima di `setContent`.

## M2: componenti

**Branch:** `feature/ui-components`

**Obiettivo:** esistono i componenti condivisi del design system, ognuno con le anteprime `@PreviewLightDark` e i suoi test. Barre, pittogrammi e dialog di gioco cambiano già nell'app; gli altri componenti entrano nelle schermate in M3 e M4.

**File**

- Nuovi in `ui/components/`: `ArcadeButton.kt`, `Section.kt`, `ResultChip.kt`, `Mascot.kt` (mascotte adesivo e logotipo), `EmptyState.kt` e `PawnGlyph.kt`.
- `ui/components/AppBar.kt`: titoli tradotti, icone e colori della barra di navigazione, barra in alto trasparente, niente icona Impostazioni doppia. Con il testo grande la barra di navigazione mostra solo l'etichetta della voce attiva.
- `ui/screens/auth/view/AuthScreen.kt`, `ui/screens/scan/view/ScanScreen.kt`, `ui/screens/lobby/view/LobbyScreen.kt` e `ui/screens/game/view/composables/GameContent.kt`, solo per dire a `TopBar` se mostrare l'ingranaggio.
- `ui/theme/Theme.kt`: `ColorScheme.isDark`, con cui i componenti accendono gli aloni del tema scuro.
- `ui/components/CyberOutlinedTextField.kt`: lo stile dei campi di testo, con l'asterisco in error al posto di `Color.Red`.
- `ui/components/GameBottomBar.kt`: pulsante arcade o due bottoni tonali al posto della `NavigationBar`.
- `ui/screens/game/view/composables/GameDialog.kt`, `QuestionResultDialog.kt` e `LoadingQuestionDialog.kt`, più i nuovi `CellColors.kt` e `DialogStyle.kt` nella stessa cartella (detekt vuole l'enum in un file suo).
- `ui/screens/game/view/GameScreen.kt`, solo per passare a `GameDialog` lo stile e la casella e per sostituire gli “OK” scritti nel codice.
- `ui/screens/game/view/composables/GameCell.kt`, solo per disegnare il pittogramma con `Icon` nel colore della categoria. Il resto del tabellone cambia in M4.
- `util/PlayerColorUtils.kt`: colore, forma e modello di ogni giocatore in un solo punto.
- `res/drawable/ic_*.xml` di caselle e azioni: il contenuto diventa il tracciato Material delle tabelle “Icone e pittogrammi”, i nomi restano. `ic_google.xml` non cambia.
- `res/values/strings.xml` e `res/values-it/strings.xml`.
- Nuovo test `ui/ComponentsTest.kt`, con i sette test dei compiti più `bottomBarKeepsHiddenLabelsForTalkBack` e `secondTapBeforeTheBarRedrawsIsIgnored`; `PlayerColorsTest` aggiunge un test per `lookFor`; `ScreenshotTest` aggiunge l'immagine `components`.
- `app/build.gradle.kts`: i test ricevono `maxHeapSize = "2g"`, la soluzione prevista in M0, perché una volta gli screenshot a schermo intero hanno esaurito i 512 MB di default.

**Interfacce**

- `fun TopBar(navController: NavController, showSettings: Boolean = false, onBackPressed: (() -> Unit)? = null)`. L'ingranaggio compare solo dove manca la barra di navigazione (accesso e scansione senza account, lobby da ospite) e in partita, finché M4 non rifà quella barra.
- `fun ArcadeButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Painter? = null, enabled: Boolean = true)`: forma, stati e misure della sezione “Pulsante arcade”. La pressione usa `MaterialTheme.motionScheme.fastSpatialSpec()`.
- `fun Section(modifier: Modifier = Modifier, title: String? = null, content: @Composable ColumnScope.() -> Unit)`. Prende il posto di `CyberopoliCard` e `CyberopoliGradientCard`, che si eliminano in M3 quando non hanno più usi.
- `fun ResultChip(won: Boolean, modifier: Modifier = Modifier)`.
- `fun MascotSticker(size: Dp, modifier: Modifier = Modifier)` e `fun Wordmark(modifier: Modifier = Modifier)`. Il contorno della mascotte si disegna con `drawWithCache`, come in `MascotArt` dei mockup.
- `fun EmptyState(message: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier = Modifier)`.
- `fun PawnGlyph(color: Color, shape: PawnShape, modifier: Modifier = Modifier, isCurrent: Boolean = false)`.
- In `util/PlayerColorUtils.kt`: `enum class PawnShape { Hexagon, Triangle, Circle, Diamond, Square }`, `data class PlayerLook(val color: Color, val shape: PawnShape, val model: String)` e `fun lookFor(userId: String, userIds: List<String>): PlayerLook`, con il calcolo di oggi (posizione dell'id fra gli id ordinati). `getPlayerColor` e `getPawnModelForPlayer` restano e chiamano `lookFor`. La lobby (M3) lo chiama con gli id dei membri, prima che esistano i `GamePlayer`.
- `data class CellColors(val color: Color, val onColor: Color, val container: Color, val onContainer: Color)` e `@Composable @ReadOnlyComposable fun cellColors(type: GameTypeCell): CellColors`, secondo la tabella “Categorie di casella”.
- `enum class DialogStyle { Choice, Answers }` e `GameDialog(title, message, options, style: DialogStyle = DialogStyle.Choice, cellType: GameTypeCell? = null, helpTitle, helpMessage, onOptionSelected, onDismiss)`. In `GameScreen` lo stile e la casella dipendono dal tipo di `GameDialogData`:

  | `GameDialogData` | Stile | Casella |
  | --- | --- | --- |
  | `ChanceQuestion` | `Answers` | `CHANCE` |
  | `BlockChoice` (scelta di un giocatore) | `Answers` | `blockType` |
  | `HackerStatement` | `Choice` | `HACKER` |
  | `SubscribeChoice`, `MakeContentChoice` | `Choice` | la casella del giocatore, `cells[player.cellPosition].type` |
  | `Alert` e fine partita | `Choice` | nessuna |

  Con `Choice` la prima opzione è un `Button` pieno e le altre sono `OutlinedButton`, affiancate con `FlowRow` quando ci stanno. Con `Answers` ogni opzione è un `FilledTonalButton` a tutta larghezza, alto almeno 56 dp, con il testo allineato a sinistra.
- `QuestionResultDialog(data, onDismiss)` e `GameBottomBar(actions, isActionInProgress)` mantengono la firma. La barra mostra il pulsante arcade quando c'è una sola azione, lo stesso pulsante disabilitato per `wait_your_turn`, e due bottoni tonali con `Modifier.weight(1f)` quando le azioni sono due.

**Compiti**

- [ ] Scrivere per primi i test di `ComponentsTest`, con Robolectric e `createComposeRule`:
  - `arcadeButtonIsTallAndClickable`: altezza di almeno 64 dp, e un clic chiama `onClick` una volta;
  - `disabledArcadeButtonIgnoresClicks`: `assertIsNotEnabled()`, e nessuna chiamata;
  - `answersAreTallFullWidthButtons`: con `Answers` e quattro opzioni ci sono quattro bottoni alti almeno 56 dp;
  - `helpButtonIsLargeAndTranslated`, in italiano: il bottone “Aiuto” misura almeno 48 × 48 dp;
  - `questionResultLabelsAnswersWithText`, in italiano: se la risposta scelta è sbagliata compaiono una volta “Risposta giusta” e una volta “La tua risposta”; se è giusta, “La tua risposta” non compare;
  - `twoActionsGetEqualButtons`: con due azioni i due bottoni hanno la stessa larghezza;
  - `bottomBarSaysOpzioniInItalian`: la voce delle impostazioni si chiama “Opzioni”.
- [ ] `ArcadeButton`, `Section`, `ResultChip`, `MascotSticker`, `Wordmark`, `EmptyState` e `PawnGlyph`, con le anteprime chiare e scure.
- [ ] Pittogrammi: i tracciati Material nei `res/drawable/ic_*.xml`, con `android:fillColor="#FF000000"` e senza `android:tint`, perché il colore lo decide `Icon`. Ogni uso di queste risorse passa da `Image` a `Icon` (controllo con grep).
- [ ] Barre: `AppBar.kt` e `GameBottomBar.kt`. La stringa `settings` in italiano diventa “Opzioni”.
- [ ] Campi di testo.
- [ ] Dialog di gioco, `CellColors` e la mappa in `GameScreen`, con le anteprime di `GameDialog` nei due stili e di `QuestionResultDialog`. I dialog entrano ingrandendosi da 0,9 con una dissolvenza, come nella tabella “Movimento”. I testi fissi “OK” e “Help” diventano stringhe.
- [ ] `PawnShape`, `PlayerLook` e `lookFor` in `PlayerColorUtils`.
- [ ] Immagine `components` con tutti i componenti nuovi, screenshot aggiornati, controlli, PR.

**Criteri di accettazione**

- I test passano, e ogni componente nuovo ha le anteprime in tema chiaro e scuro, compresi `GameDialog` e `QuestionResultDialog`.
- In partita le azioni non stanno più in una `NavigationBar`, e nei dialog non restano `Color.Green`, `Color.Red`, “OK” e “Help” scritti nel codice.
- I pittogrammi di caselle e azioni sono tutti Material Icons Filled.

**Rischi**

- Detekt potrebbe segnalare come inutilizzate le anteprime private. In quel caso diventano `internal`; la configurazione di detekt non cambia.
- Android Studio salva i tracciati con `android:tint="?attr/colorControlNormal"`, che dipende dal tema delle View e in Compose può dare il colore sbagliato. Per questo il colore si toglie dal file.
- Fino a M4 i pittogrammi nuovi stanno sul tabellone vecchio. È uno stato di passaggio, visibile negli screenshot della PR.

## M3: schermate

**Branch:** `feature/ui-screens`

**Obiettivo:** le otto schermate fuori dalla partita usano i componenti di M2 e le regole del design system, in quest'ordine: accesso, home, lobby, classifica, profilo, impostazioni, scansione, caricamento. Spariscono gradienti, ombre di Material 2, colori e testi scritti nel codice.

**Regole per ogni schermata**

- Un commit per schermata, con i suoi screenshot aggiornati.
- I testi scritti nel codice (elenco nella sezione 4 dell'audit) diventano stringhe EN e IT, comprese le descrizioni per TalkBack.
- Le card diventano `Section`. `AuthButton` e `ProfileButton` lasciano il posto ai bottoni della tabella “Altri bottoni”.
- Lo sfondo è `surface` pieno, tranne nella Home.
- Ogni schermata si percorre con TalkBack sull'emulatore e si guarda con il testo al 200% negli screenshot.

**Compiti**

- [ ] **Avatar e logo.** I sei avatar passano da PNG 2000 × 2000 in `drawable/` a WebP 512 × 512 in `drawable-nodpi/`, con gli stessi nomi, quindi `util/AvatarUtils.kt` non cambia. Anche `logo.png` va in `drawable-nodpi/`. Spariscono i 7 avvisi `IconLocation`.
- [ ] **Accesso** (`ui/screens/auth/view/`). In alto la mascotte adesivo da 160 dp e il logotipo prendono il posto di `Text3D` e della mascotte a 250 dp; `AuthButton.kt` e `Text3D.kt` si eliminano con le ultime schermate che li usano, la lobby e la scansione. Il bottone per accedere è un `Button` pieno, le altre azioni sono outlined o di testo. Gli errori passano dal Toast a una Snackbar. Il contenuto è centrato in verticale. Dal 130% del testo le schede scorrono, perché “Registrati” andrebbe a capo a metà parola.
- [ ] **Home** (`ui/screens/home/view/`). `PlayerWelcomeCard` e `PlayActionsCard` diventano il riquadro iniziale descritto in “Sezioni e riquadro iniziale”, con il pulsante arcade “Nuova partita”. Lo storico mostra righe con `ResultChip` al posto di “Risultato: Vinta”, e quando è vuoto compare `EmptyState`. Le app più usate seguono la sezione “Chip di esito e app più usate”. La barra in alto mostra il logotipo e l'avatar, e dietro c'è l'alone radiale primary. Qui cambiano anche le stringhe delle azioni della tabella “Testi”.
- [ ] **Lobby** (`ui/screens/lobby/view/`). Il codice della lobby è in evidenza, in Bungee (in Rubik Bold se ha lettere minuscole), con un icon button per copiarlo. Ogni giocatore ha l'avatar, il `PawnGlyph` con il colore e la forma che avrà in partita (`lookFor` sugli id dei membri) e un chip di stato con icona: “Pronto” con `Check`, “In attesa” con `HourglassTop`. “Inizia” è il pulsante arcade, “Pronto” e “Non pronto” sono un bottone tonale, “Esci” è outlined. Il numero di giocatori si conta sulla stessa lista senza doppioni che viene mostrata.
- [ ] **Classifica** (`ui/screens/ranking/view/`). Il podio perde emoji e colori scritti a mano: il numero della posizione è in Bungee e i tre posti usano primary, secondary e tertiary. Le righe stanno in una `LazyColumn`, senza card dentro card, e la riga dell'utente è su primaryContainer. “Top 3”, “pt” e “5#” diventano stringhe, e i punti usano le cifre tabellari. Per distinguere il caricamento dalla lista vuota, `RankingParams` riceve `isLoading: State<Boolean>`, che `RankingViewModel` imposta intorno alla lettura che fa già: è lo stato puramente visivo ammesso dai vincoli. Con la lista vuota compare `EmptyState`.
- [ ] **Profilo** (`ui/screens/profile/view/`). L'intestazione perde il gradiente. “Cambia avatar” usa l'icona `Autorenew`, perché passa all'avatar successivo e non apre la fotocamera. La modifica del profilo è una sola `Section`. Le statistiche restano in una griglia 2 × 2, con i numeri in Bungee. “N/A” e le descrizioni inglesi delle icone diventano stringhe, e `ProfileButton.kt` si elimina.
- [ ] **Impostazioni** (`ui/screens/settings/view/`). Il titolo è “Opzioni”. Le righe della lingua diventano come quelle del tema: tutta la riga è toccabile, alta 56 dp, con `Role.RadioButton`. “Esci” è il bottone distruttivo, senza ombra. Tema e lingua sono due `Section`, quindi i divisori non servono più. Il dialog delle regole perde le emoji nei titoli: il testo scorre, i bottoni “Indietro” e “Avanti” restano visibili.
- [ ] **Scansione** (`ui/screens/scan/view/`). Sparisce il titolo ripetuto. L'anteprima ha gli angoli large e quattro angolari secondary che guidano l'inquadratura. C'è un solo bottone pieno: il codice casuale è outlined, il permesso della fotocamera è tonale. Quando “Entra” è disattivato per il permesso sulle statistiche d'uso un testo sotto spiega il motivo.
- [ ] **Caricamento** (`ui/screens/loading/view/LoadingScreen.kt`). Mascotte adesivo da 160 dp, logotipo e indicatore lineare. `LoadingScreen` è usata anche dentro altre schermate, quindi tutti i caricamenti diventano uguali.
- [ ] Eliminare `CyberopoliCard.kt` e `CyberopoliGradientCard.kt`. Aggiungere a `ScreenshotTest` la Home ad API 26 in tema scuro (`@Config(sdk = [26])`). Controlli, PR.

**Criteri di accettazione**

- Nelle schermate di M3 non restano gradienti `Brush` (tranne l'alone della Home), `Modifier.shadow` (tranne gli aloni), colori `Color(0x…)` o fissi come `Color.Red`, né testi visibili scritti nel codice.
- Ogni schermata ha i suoi tre screenshot aggiornati, senza testi tagliati al 200%.
- La classifica scorre in una lista lazy, e con la lista vuota non resta uno spinner infinito.
- Ogni schermata è stata percorsa con TalkBack, e la PR lo riporta.

**Rischi**

- È la PR più grande. I commit e gli screenshot per schermata servono a rivederla un pezzo alla volta; se serve, si divide in due PR, una dall'accesso alla lobby e una dalla classifica al caricamento.
- La modifica a `RankingViewModel` è l'unica in un ViewModel e va guardata in revisione.
- I WebP da 512 px devono restare nitidi a 80 dp su schermi xxxhdpi, cioè circa 320 px. Se perdono qualità si salvano senza perdita.

## M4: partita

**Branch:** `feature/ui-game-board`

**Obiettivo:** in partita si vede lo stato del gioco. Il tabellone è il cabinato del design system, con il dado, la scritta del turno e pedine riconoscibili per forma oltre che per colore; gli spostamenti seguono la tabella “Movimento”. Anche l'interfaccia sopra l'AR segue il sistema. Le animazioni partono dai valori che `GameParams` già espone (`diceRoll`, `currentTurnIndex`, `game`, `players`, `isActionInProgress`), quindi logica e ViewModel non cambiano.

**File**

- `ui/screens/game/view/composables/GameContent.kt`: barra in alto, tabellone, fila dei giocatori, barra delle azioni e alone di sfondo. `ScoreAndManageRow.kt` si elimina: i punti stanno nei chip dei giocatori e il bottone AR nella barra in alto.
- `GameMap.kt`, `GameCell.kt` e `PlayerLegend.kt` nella stessa cartella; `CellOccupants.kt` diventa `BoardPawns.kt`. Sono nuovi `Die.kt`, `BoardFrame.kt` (cornice e lampadine) e `BoardMotion.kt` (le animazioni).
- `ui/components/AppBar.kt`: `TopBar` riceve `subtitle: String? = null` e `actions: @Composable RowScope.() -> Unit = {}`, per il codice della lobby e il bottone AR. Il codice arriva alla partita con il nuovo `GameParams.lobbyCode`.
- `ui/screens/ar/view/ARBox.kt`, solo la parte di interfaccia, `ui/screens/ar/view/composables/Reticle.kt` e il nuovo `ArControls.kt` nella stessa cartella.
- `res/values/strings.xml` e `res/values-it/strings.xml`.
- Nuovi test `game/MoveStepsTest.kt`, `ui/GameBoardTest.kt`, `ui/BoardMotionTest.kt` e `ui/ArControlsTest.kt`; nuove immagini in `ScreenshotTest`.

**Interfacce**

- Il tabellone è una griglia 7 × 7 disegnata con `BoxWithConstraints`, con il lato della cella pari a un settimo del lato. Non è più una `LazyVerticalGrid`, perché il centro 3 × 3 è un'area unica per il dado. Le pedine stanno in uno strato sopra le caselle, così possono passare da una casella all'altra.
- `internal fun stepsBetween(borderPath: List<Int>, from: Int, to: Int): List<Int>`, in `GameMap.kt`, restituisce le celle attraversate andando avanti lungo `borderPath` da `from` (esclusa) a `to` (inclusa), ricominciando dall'inizio quando il percorso finisce. Restituisce una lista vuota se `from == to`, e `listOf(to)` se la distanza supera 6 o se una delle due celle non è sul percorso: uno spostamento che non viene dal dado è un balzo solo.
- La posizione disegnata di ogni pedina è stato della UI. Quando `cellPosition` cambia, la pedina percorre `stepsBetween` con un balzo per casella (l'ultimo con `fastSpatialSpec`, quelli prima da 150 ms), e le caselle attraversate prendono il bordo del percorso. Questo stato sta in `BoardMotion`, che `GameScreen` crea con `rememberBoardMotion`: va avanti anche in AR, quando il tabellone non si vede, così un dialog rimandato non resta mai bloccato.
- `fun Die(value: Int?, modifier: Modifier = Modifier, spin: () -> Float)`: `spin` è quanto il dado ha girato, in quarti di giro, letto nella fase di disegno. Quando esce un numero `BoardMotion` lo fa girare per circa 600 ms e lo fa atterrare con `defaultSpatialSpec`; con `value` a `null` la faccia è senza punti.
- `fun PlayerLegend(players: List<GamePlayer>, currentPlayerId: String?, modifier: Modifier = Modifier)`: la fila dei giocatori del design system, con il turno letto da `game.turn`.
- Le animazioni continue, cioè le lampadine, leggono lo stato nella fase di disegno, dentro `drawBehind` o `Canvas`, così il tabellone non si ricompone a ogni passo.

**Compiti**

- [ ] Scrivere per primo `MoveStepsTest`, su un percorso di esempio `p`:
  - in avanti senza giro, da `p[0]` a `p[3]` si ottiene `[p[1], p[2], p[3]]`;
  - con il giro, dal penultimo elemento a `p[1]` si ottiene `[ultimo, p[0], p[1]]`;
  - con `from == to` si ottiene una lista vuota;
  - con una distanza di 7 si ottiene `[to]`;
  - con una cella fuori dal percorso si ottiene `[to]`.
- [ ] Tabellone fermo: cornice, lampadine, caselle con zoccolo e facce per tema, centro con dado e scritte, pedine negli angoli. Ogni casella ha la descrizione per TalkBack tradotta (il nome dell'app o della categoria) al posto del titolo inglese di `BoardConfig`, e TalkBack legge le caselle nell'ordine del percorso (`traversalIndex`).
- [ ] `GameBoardTest`: la scritta del turno è una live region (`SemanticsProperties.LiveRegion` vale `Polite`), e il chip di un giocatore ha una sola descrizione, per esempio “Ada, punti: 120, è il suo turno”.
- [ ] Animazioni: dado, balzi, arrivo, lampadine che si rincorrono solo durante il tuo turno, cambio di turno. Il dialog della casella aspetta l'arrivo della pedina: `GameScreen` lo mostra quando l'animazione è finita, senza toccare il ViewModel. Lo stesso vale per il dialog del dado, e intanto i bottoni in basso restano disattivati: prima il dialog li copriva subito, quindi non si poteva toccare “Spostati” troppo presto.
- [ ] Fila dei giocatori, barra in alto, rimozione di `ScoreAndManageRow`.
- [ ] Interfaccia AR: un messaggio tradotto per ogni `TrackingFailureReason`, il mirino in secondary al posto della croce rossa, “Posiziona il tabellone” come bottone pieno sopra la barra di sistema (senza `padding(bottom = 140.dp)`), e la descrizione “Chiudi AR” tradotta. Il tabellone si posiziona dove punta il mirino: prima si usava il centro dello schermo, che sta più in basso perché la barra delle azioni accorcia l'inquadratura.
- [ ] Immagini: la partita nelle tre varianti, il turno di un altro giocatore, due pedine sulla stessa casella, e due fotogrammi a metà animazione (il dado che gira e una pedina a metà percorso) presi con `mainClock.autoAdvance = false`. Sull'emulatore, una partita con “Rimuovi animazioni” attivo (`adb shell settings put global animator_duration_scale 0`). Controlli, PR.

**Criteri di accettazione**

- Il dado, il numero uscito e il turno si vedono sul tabellone, e TalkBack annuncia il cambio di turno.
- Le pedine si distinguono anche in bianco e nero, perché hanno forme diverse.
- Uno spostamento dura al massimo 1,5 s, e con le animazioni disattivate tutto arriva subito allo stato finale.
- Il dialog della casella compare dopo l'arrivo della pedina.

**Rischi**

- Le molle non hanno una durata fissa, quindi sei balzi `fastSpatialSpec` potrebbero superare 1,5 s. Misurato: con i balzi intermedi da 150 ms, sei caselle durano circa 1,2 s.
- Rimandare il dialog alla fine dell'animazione non deve bloccarlo: se la pedina non si muove o le animazioni sono disattivate, il dialog compare subito.
- La scena AR non si vede né in Robolectric né sull'emulatore, che non ha ARCore: i comandi sopra la fotocamera hanno i loro test, ma il mirino e il posizionamento del tabellone si verificano su un telefono.

## M5: modelli 3D

**Branch:** `feature/ar-models`

**Obiettivo:** pedine e tabellone nuovi, generati da script Blender riproducibili, con le misure, i colori e i limiti della sezione “Modelli 3D in AR”. Le pedine stanno al centro delle celle e appoggiano sulle caselle. Negli assets restano solo i file che l'app legge.

**File**

- Nuovi `design/blender/scripts/board.py` e `design/blender/scripts/pawns.py`, per Blender 5.3 in background, e `kit.py`, con le forme, i materiali e l'esportazione che hanno in comune. In testa ai due script c'è il comando per lanciarli.
- Sostituiti, con gli stessi nomi: `assets/models/board2.glb` e `assets/models/{purple,red,green,yellow,blue}_pawn.glb`.
- `assets/models/board.blend` e `assets/models/cells_img/` si spostano insieme in `design/blender/legacy/`, così il `.blend` ritrova le sue texture. `board.blend1`, `board.glb` e `chess_pawn.glb` si eliminano.
- `util/ARHelper.kt`, `ui/screens/ar/view/ARBox.kt` e il nuovo `ui/screens/ar/view/composables/ArBoard.kt`, con il tabellone e le pedine.
- Nuovi test `ar/ARHelperTest.kt` e `ar/ModelAssetsTest.kt`.

**Interfacce**

- `blender -b --factory-startup -P design/blender/scripts/board.py`, e lo stesso comando con `pawns.py`, scrivono i GLB direttamente in `assets/models/`. L'esportazione è glTF binario, con Y in alto e con trasformazioni e modificatori applicati. Con gli stessi script e la stessa versione di Blender i file escono identici byte per byte.
- Le celle del tabellone sono nodi `cell_<indice>_<TIPO>`, così il test può confrontarle con `BoardConfig.kt`.
- I pittogrammi del tabellone vengono dai `pathData` di `res/drawable/ic_*.xml` (M2): lo script li importa come SVG e li trasforma in geometria. Al posto dell'atlante PNG previsto non c'è nessuna texture: i bordi restano netti anche con la vista radente e non si occupa memoria della GPU.
- In `ARHelper.kt`, `fun cellCenter(cellIndex: Int): Pair<Float, Float>` restituisce (c − 3, r − 3), con r = indice / 7 e c = indice % 7: le distanze sono in celle, l'unità del modello. `fun pawnPosition(player: GamePlayer, players: List<GamePlayer>): Pair<Float, Float>` è il posto di una pedina: il centro della sua cella se è sola, altrimenti uno dei quattro posti a (±0,25, ±0,25) dal centro, nell'ordine degli id; una quinta pedina sta al centro. Le due funzioni sostituiscono `getOffsetForPerimeterIndex` e la tabella misurata a mano.
- In `ArBoard.kt`, `fun SceneScope.ArBoard(players: List<GamePlayer>)` è il tabellone con le pedine, e `internal const val BOARD_TILE_TOP` è l'altezza del piano delle caselle scelta in `board.py`. Le pedine sono figlie del nodo del tabellone e non più dell'ancora: prima, ruotando o ridimensionando il tabellone con le dita, restavano dov'erano. Essendo un `SceneScope`, `ArBoard` si può provare in una `SceneView` normale, sull'emulatore e senza ARCore.

**Compiti**

- [ ] Scrivere per primo `ARHelperTest`: la cella 24, al centro, sta in (0, 0); la cella 8 sta in (−2, −2) e la 40 in (2, 2); quattro pedine sulla stessa cella restano dentro la cella e non si toccano; l'ordine in cui un telefono riceve i giocatori non cambia i posti.
- [ ] `ARHelper.kt`, `ARBox.kt` e `ArBoard.kt`. Il test passa.
- [ ] Pulizia degli assets.
- [ ] Scrivere `ModelAssetsTest`, che legge intestazione e JSON dei GLB in `src/main/assets/models/` con kotlinx.serialization, già nel progetto. Con i modelli di oggi il test fallisce. Controlla:
  - pedine: file sotto i 300 KB, una sola mesh, al massimo 5.000 triangoli, base larga 0,6 e altezza 1, colore base uguale al valore lineare della tabella con una tolleranza di 0,002, un materiale emissivo;
  - tabellone: file sotto 1,5 MB, ingombro entro ±3,5 unità in x e in z e fra 0 e 7 in y, base a y = 0, nodi delle celle uguali a `BoardConfig.kt`, ogni casella centrata in `cellCenter` e con il piano a `BOARD_TILE_TOP`;
  - tutti: nessun nodo con trasformazioni diverse dall'identità, nessuna immagine, e negli assets nessun modello che l'app non legge.
- [ ] `pawns.py`: corpo di plastica lucida (metallic 0, roughness 0,25), teste della tabella dei giocatori, anello emissivo alla base, colori lineari.
- [ ] `board.py`: base, caselle smussate con zoccolo, cornici emissive per categoria, lampadine accese a una sì e una no, pittogrammi e logotipo al centro.
- [ ] Render di controllo in Blender, dall'alto e radenti come quelli dell'audit, e poi `ArBoard` sull'emulatore dentro una `SceneView` provvisoria con la vista dell'AR (`rememberARView`): è lo stesso motore del telefono, quindi si vedono i colori veri. Le pedine stanno al centro delle celle e appoggiano sulle caselle. Le immagini vanno nella PR.
- [ ] Controlli, PR. La PR chiede la verifica su un telefono con ARCore: posizione delle pedine, colori confrontati con i chip della UI, luminosità dell'emissione, assenza di sfarfallio.

**Criteri di accettazione**

- `ModelAssetsTest` e `ARHelperTest` passano, anche in CI.
- Rilanciando gli script si riottengono i modelli senza passaggi a mano.
- `assets/models/` scende da circa 9,3 MB su disco a non più di 3 MB.
- Sul telefono le pedine stanno al centro delle celle, appoggiate, con i colori della UI.

**Rischi**

- Durante lo sviluppo di M5 non c'era un telefono con ARCore: la verifica è arrivata con M6.
- SceneView scala il modello sulla dimensione più grande: un elemento che esce dai 7 × 7 rimpicciolisce tutto e sposta i centri delle celle. `ModelAssetsTest` lo impedisce.
- La luminosità dei neon si calibra a vista: è `NEON_BRIGHTNESS`, in `kit.py`.
- Nei nodi Blender lavora con colori lineari, ma nell'interfaccia mostra sRGB. Gli script scrivono i valori lineari della tabella, e il test li controlla.

## M6: rifinitura e README

**Branch:** `feature/ui-polish`

**Obiettivo:** chiudere il restyling: icona nuova con lo strato monocromatico, mockup di debug e risorse inutili rimossi, un ultimo giro di accessibilità, README in inglese e in italiano con gli screenshot nuovi.

**File**

- Icona: `res/mipmap-anydpi/ic_launcher.xml` con lo strato `<monochrome>`, una sola immagine di primo piano in `drawable-nodpi` e il fondo primaryContainer. Si eliminano `ic_launcher_round.xml`, che il manifest non usa, le icone per densità delle cartelle `mipmap-*`, che da Android 8 (il minimo dell'app) non si leggono mai, e `res/drawable/ic_launcher_background.xml` e `ic_launcher_foreground.xml`, avanzi del modello di progetto di Android Studio.
- Mockup: si eliminano `app/src/debug/java/com/unibo/cyberopoli/design/`, la loro activity nel manifest di debug, e i font e le licenze rimasti in `app/src/debug/`.
- Le risorse che lint segnala come inutilizzate.
- `README.md`, `README.it.md`, `docs/screenshots/{en,it}/` e `docs/manual-test-checklist.md`.

**Compiti**

- [ ] Icona adattiva: testa della mascotte su primaryContainer e sagoma monocromatica per le icone a tema di Android 13. Spariscono gli avvisi `MonochromeLauncherIcon` e `IconDuplicates`.
- [ ] Rimozione dei mockup di debug.
- [ ] Correzioni emerse provando l'AR su un telefono, un Galaxy S22: il neon non si spegne più insieme alla luce della stanza (`emissiveFollowsLightEstimate = false`), e i puntini delle superfici spariscono quando il tabellone è posato. In 2D la quinta pedina di una casella va al centro, invece di nascondersi sotto la prima.
- [ ] Risorse inutilizzate. Prima di eliminare una stringa se ne cerca il nome anche come testo, perché alcune si leggono con `getIdentifier` e lint non le vede: quelle restano, segnate con `tools:ignore` e un commento.
- [ ] Giro finale sull'emulatore: una partita con TalkBack, testo al 200%, animazioni disattivate, i due temi. L'esito va nella PR.
- [ ] `docs/manual-test-checklist.md`: una sezione “Grafica” con i controlli che restano manuali, cioè TalkBack, animazioni disattivate e AR su telefono.
- [ ] README EN e IT: screenshot nuovi negli stessi punti, più Home e Classifica; badge con i colori della palette nuova; una sezione sul design che rimanda a `docs/design/`; i crediti dei font OFL. Gli screenshot vengono dall'emulatore, con le schermate vere e dati di esempio: non serve un account e nel database non si crea nessun utente.
- [ ] Controlli, PR.

**Criteri di accettazione**

- Lint non segnala più `MonochromeLauncherIcon`, `IconLocation` e `IconDuplicates`, e la PR riporta quante risorse inutilizzate restano.
- Su Android 13 l'icona a tema mostra la sagoma della mascotte.
- I due README hanno gli stessi screenshot, ciascuno nella sua lingua, e i collegamenti funzionano.

**Rischi**

- La pulizia delle risorse è il punto delicato, per via delle stringhe lette per nome: si cercano con grep una per una.

## Fuori da questa roadmap

Sono cose notate nell'audit che il design system non copre. Restano come sono, salvo decisione diversa:

- la modalità immersiva su tutte le schermate, che nasconde le barre di sistema anche nei moduli;
- le regole del gioco in un dialog di nove pagine invece che in una schermata;
- la torcia nella scansione e la condivisione del codice della lobby;
- l'orientamento orizzontale e i tablet.

## Scelte fatte in questa roadmap

Il design system non le fissava. Le ho prese io, e si possono cambiare in revisione.

- La partita sta in M4 insieme al tabellone, non in M3.
- M0 fotografa le schermate solo in italiano, e la CI non confronta le immagini.
- I colori dei giocatori restano in `PlayerColorUtils`, insieme alla forma e al modello (`PlayerLook`), e non entrano in `GameColors`. In tema scuro il token `ink` vale primary.
- `PawnGlyph` arriva in M2, perché la lobby lo usa già in M3.
- Nei dialog, la scelta del giocatore da bloccare usa lo stile delle risposte, a tutta larghezza.
- La classifica riceve `isLoading` dal ViewModel, per non mostrare uno spinner infinito.
- Nel podio primary, secondary e tertiary prendono il posto di oro, argento e bronzo.
- Gli errori di accesso passano a una Snackbar, e nella lobby il codice si può copiare.
- Il dialog della casella aspetta la fine dello spostamento.
- In AR fino a quattro pedine sulla stessa casella stanno in una griglia 2 × 2, e una quinta sta al centro.
- In AR i pittogrammi sono geometria e non una texture, e al centro del tabellone c'è il logotipo.
- Il vecchio `board.blend` resta in `design/blender/legacy/` come riferimento.
- I mockup di debug si cancellano in M6 e non alla fine di M3, perché servono anche per la partita. Il design system è aggiornato di conseguenza.
