# Audit grafico di Cyberopoli

Questo documento descrive com'è oggi l'interfaccia di Cyberopoli e come sono fatti i modelli 3D usati in AR. Serve come base per il restyling: le direzioni visive della Fase 3 e la roadmap della Fase 4 partono da qui. Durante l'audit non è stato modificato nessun file dell'app.

- **Data:** 8 dicembre 2026, codice `develop` al commit `1308fa9`.
- **Percorsi:** i file Kotlin sono indicati a partire da `Cyberopoli/app/src/main/java/com/unibo/cyberopoli/`. Risorse e modelli sono indicati a partire da `Cyberopoli/app/src/main/`.
- **Screenshot:** sono quelli del README in [`docs/screenshots/`](../screenshots/), fatti il 3 dicembre 2026 su un emulatore 1080×2400 a 420 dpi. Da allora la UI non è cambiata.

<p>
<img src="../screenshots/en/login.png" width="160" alt="Login, tema chiaro">
<img src="../screenshots/en/lobby.png" width="160" alt="Lobby, tema chiaro">
<img src="../screenshots/en/board.png" width="160" alt="Partita, tema chiaro">
<img src="../screenshots/en/dark.png" width="160" alt="Partita, tema scuro">
<img src="../screenshots/en/chance.png" width="160" alt="Domanda Chance">
</p>

## In breve

1. Il codice è in salute. Build, 93 test, lint, ktlint e detekt passano. I problemi riguardano l'aspetto: rispetto a Material 3 l'app ottiene 36 punti su 100 (sezione 2.1).
2. Il tema esiste ma non guida le schermate. Il font Nunito è applicato a un solo stile di testo. Mancano forme e spaziature comuni. Card e bottoni usano le ombre di Material 2, e nelle schermate ci sono 14 colori scritti a mano.
3. Nove coppie di colori usate oggi stanno sotto la soglia WCAG AA, fra cui il bottone Esci e i bordi dei campi di testo. Nella legenda in tema chiaro i pallini verde e giallo dei giocatori quasi spariscono (1,45:1 e 1,23:1). Viola e blu si confondono con tutti e tre i tipi di daltonismo simulati.
4. Durante la partita lo stato del gioco non si vede. Il dado esce solo come testo dentro un dialog. Il turno corrente non compare da nessuna parte: lo stato arriva alla schermata ma nessun componente lo disegna. Le pedine saltano da una cella all'altra. L'azione principale, “Lancia il dado”, è una voce viola nella barra in fondo.
5. Le pedine AR vanno rifatte. Sono tutte lo stesso pedone degli scacchi preso da Sketchfab, da 31.744 triangoli contro un budget di 5.000. In tre file su cinque ci sono anche le pedine degli altri colori, sovrapposte: il giallo ne contiene quattro, per 127.000 triangoli. Dai calcoli sul modello risultano fuori centro di 7–12 mm e affondate di 8 mm nel tabellone. Va confermato su un telefono con ARCore.
6. Il tabellone 3D è corretto e leggero: rispetta `BoardConfig.kt` cella per cella e ha 252 triangoli. Però è una lastra piatta con le stesse icone eterogenee del tabellone 2D.
7. Nell'APK finiscono file che a runtime non servono: due `.blend`, due modelli inutilizzati e le texture sorgente, per circa 1,3 MB compressi. Ci sono poi sei avatar da 2000×2000 px (6,7 MB) mostrati al massimo a 80 dp.

## 1. Baseline

Comando: `./gradlew testDebugUnitTest lintDebug ktlintCheck detekt assembleDebug`. Test, lint e detekt sono stati rilanciati con `--rerun` per escludere i risultati in cache.

| Controllo | Esito |
| --- | --- |
| `testDebugUnitTest` | 93 test, nessun fallimento |
| `lintDebug` | 0 errori, 76 avvisi: 50 risorse inutilizzate (47 stringhe, 2 drawable, 1 mipmap), 7 `IconLocation` (i sei avatar e il logo stanno in `drawable/` senza densità), 5 `IconDuplicates`, 5 `LocalContextResourcesRead`, 3 `NewerVersionAvailable`, 2 `ConfigurationScreenWidthHeight`, 1 `OldTargetApi`, 1 `ObsoleteSdkInt`, 1 `MonochromeLauncherIcon`, 1 `CredentialManagerMisuse` |
| `ktlintCheck` | ok |
| `detekt` | ok, baseline invariata (43 voci) |
| `assembleDebug` | ok, APK di debug da 103 MB |

L'APK di debug non rappresenta il peso sullo store, perché contiene 4 architetture e codice non minificato. Serve però a vedere che cosa pesa:

| Parte | MB compressi |
| --- | --- |
| Librerie native (SceneView, Filament, ARCore; 4 architetture) | 50,4 |
| Codice (dex di debug) | ≈34 |
| `res/`, di cui 6,7 MB solo per gli avatar | 7,7 |
| `assets/models/` | 4,4 |
| Materiali e ambienti di SceneView | 2,9 |

## 2. Tema e identità visiva

### 2.1 Punteggio Material 3

Valutazione fatta con la procedura di audit della skill `material-3`, su 10 categorie.

| Categoria | Punti | Stato | Motivo principale |
| --- | --- | --- | --- |
| Colori | 4/10 | attenzione | Schema completo, ma 14 colori scritti a mano, accenti usati senza una regola e contrasti sotto AA |
| Tipografia | 2/10 | insufficiente | Un solo stile personalizzato, Nunito e Roboto mescolati, dimensioni fisse fuori dalla scala |
| Forme | 3/10 | insufficiente | Nessun `Shapes` nel tema, cinque raggi diversi scritti a mano |
| Elevazione | 3/10 | insufficiente | Ombre in stile Material 2 su card e bottoni |
| Componenti | 5/10 | attenzione | Componenti M3, ma `NavigationBar` usata per le azioni, bottoni duplicati e card dentro card |
| Layout | 4/10 | attenzione | Solo verticale, nessuna scala di spaziature, molto spazio vuoto |
| Navigazione | 5/10 | attenzione | Titoli non tradotti, Impostazioni presente in due barre, icona di Scan sbagliata |
| Movimento | 1/10 | insufficiente | Nessuna animazione oltre a quelle di default dei componenti |
| Accessibilità | 4/10 | attenzione | Contrasti sotto AA, giocatori distinti solo dal colore, testi non tradotti |
| Tema | 5/10 | attenzione | Scelta chiaro/scuro/sistema funzionante, ma schemi a contrasto mai usati, flash bianco all'avvio, icona non a tema |
| **Totale** | **36/100** | | |

### 2.2 Colori

Lo schema scuro usa verde `#00FF00`, ciano `#00FFFF` e magenta `#FF00FF` su nero `#0A0A0A`, con superfici grigie da `#1A1A1A` a `#2C2C2C`. Lo schema chiaro usa `#008000`, `#008080` e `#800080` su grigi `#F5F5F5` e `#E0E0E0`.

- Il tema chiaro è una copia spenta di quello scuro. Le superfici sono grigio medio e il marchio quasi non si vede, come si nota nello screenshot del login.
- Gli accenti non hanno ruoli fissi. Il magenta (`tertiary`) indica la voce selezionata nella barra in basso, i titoli di sezione della Home, il testo dei bottoni principali (`AuthButton`, `ProfileButton`) e le azioni di gioco. Il verde (`primary`) è usato per altri titoli e altri bottoni.
- Nelle schermate ci sono 14 colori scritti a mano: `Color.Red` per l'asterisco dei campi obbligatori e per il mirino AR, `Color.Green`/`Color.Red` per le risposte, `Color.Gray` per i bordi delle celle, `Color.White`/`Color.Black` e i tre colori del podio (`Top3RankingSection.kt:21-23`).
- Nel tema scuro `inverseOnSurface` coincide con `inverseSurface` (contrasto 1:1, `ui/theme/Theme.kt:35`). Oggi non si vede perché l'app usa i Toast, ma una Snackbar avrebbe il testo invisibile.
- Nel tema scuro `surfaceContainerHigh` e `surfaceContainerHighest` hanno lo stesso valore (`ui/theme/Color.kt:47-48`).
- Gli schemi a contrasto medio e alto occupano circa 300 righe fra `Color.kt` e `Theme.kt`, ma non vengono mai usati: `contrastLevel` non viene passato da nessuna parte (`ui/navigation/Navigation.kt:60`). Allo schema chiaro ad alto contrasto manca inoltre `onTertiaryContainer`.
- Il ramo per il colore dinamico restituisce comunque gli schemi fissi (`Theme.kt:258`). Lasciare il colore dinamico spento è corretto, perché preserva i colori del marchio; il ramo però è codice morto.
- Lo sfondo del tabellone usa `secondaryContainer`, un azzurro-verde (`#B0E0E0` chiaro, `#005B5B` scuro) che non compare altrove.
- Il tema XML è `Theme.AppCompat.Light.NoActionBar` senza sfondo della finestra (`res/values/themes.xml`). All'avvio compare un lampo bianco anche in tema scuro. Manca la SplashScreen API.
- Lo sfondo dell'icona dell'app (`#051726`, blu notte) non appartiene alla palette.

### 2.3 Contrasto (WCAG AA)

Le soglie sono 4,5:1 per il testo e 3:1 per bordi ed elementi grafici. Le superfici dei dialog sono calcolate con la formula di elevazione tonale di Material 3 (8 dp).

| Tema | Dove | Colori | Contrasto | Esito |
| --- | --- | --- | --- | --- |
| chiaro | Bottone Esci (logout) | `#F5F5F5` su `#FF4000` | 3,22:1 | sotto soglia |
| chiaro | Testo “Persa” nello storico | `#FF4000` su `#D6D6D6` | 2,41:1 | sotto soglia |
| chiaro | Bordo dei campi di testo | `#A0A0A0` su `#F5F5F5` | 2,40:1 | sotto soglia |
| chiaro | Titolo dei dialog di gioco | `#008000` su `#C5D5C5` | 3,35:1 | sotto soglia |
| chiaro | Bordo delle celle | `#888888` su `#B0E0E0` | 2,46:1 | sotto soglia |
| scuro | Bottone Esci (logout) | `#F5F5F5` su `#FF4000` | 3,22:1 | sotto soglia |
| scuro | Bordo dei campi di testo | `#404040` su `#0A0A0A` | 1,91:1 | sotto soglia |
| scuro | Card “La mia posizione” | `#B0FFB0` su `#008000` | 4,35:1 | sotto soglia (e sopra c'è anche un gradiente) |
| scuro | Bordo delle celle | `#888888` su `#005B5B` | 2,24:1 | sotto soglia |
| scuro | Snackbar (oggi non usata) | `#F5F5F5` su `#F5F5F5` | 1,00:1 | latente |
| chiaro | Testo dei bottoni verdi | `#F5F5F5` su `#008000` | 4,71:1 | ok, di poco |
| chiaro | Azioni di gioco in magenta | `#800080` su `#E0E0E0` | 7,14:1 | ok |
| scuro | Titoli verdi | `#00FF00` su `#0A0A0A` | 14,43:1 | ok |
| scuro | Azioni di gioco in magenta | `#FF00FF` su `#232323` | 5,01:1 | ok |

### 2.4 Tipografia, forme, elevazione, movimento

- **Tipografia.** `Typography` personalizza solo `bodyLarge`, con Nunito SemiBold (`res/font/ic_font.ttf`); Nunito ExtraBold (`ic_font_bold.ttf`) entra in gioco solo quando quel testo è in grassetto. Tutti gli altri stili restano Roboto, quindi la stessa schermata mescola due font: nel login i campi sono in Nunito, schede e bottoni in Roboto. Fuori dalla scala tipografica ci sono cinque dimensioni fisse (da 15 a 24 sp), più la scritta 3D a 48 sp. I nomi `ic_font*` non dicono che si tratta di Nunito.
- **Forme.** Nel tema non c'è nessun `Shapes`. Ci sono 16 `RoundedCornerShape` scritti a mano con cinque raggi diversi (8, 10, 12, 16 e 20 dp), più le pillole di default dei bottoni.
- **Elevazione.** Le card hanno ombre da 1 a 6 dp e i bottoni da 4 a 8 dp, come in Material 2. L'elevazione tonale compare solo nei dialog, dove la tinta verde abbassa il contrasto del titolo a 3,35:1.
- **Movimento.** Nel codice UI non c'è nessuna animazione (`animate*AsState`, `AnimatedVisibility`, `AnimatedContent`, `Crossfade` o transizioni infinite); si muovono solo i componenti Material per conto loro. L'impostazione di sistema “rimuovi animazioni” oggi è rispettata perché non c'è niente da togliere. M4 dovrà continuare a rispettarla.
- **Spaziature.** Non esiste una scala. I padding vanno da 1 a 32 dp, con casi come `padding(bottom = 140.dp)` in `ARBox.kt:168`.

### 2.5 Identità: mascotte, logo, icona

- La mascotte è un'immagine fotorealistica: un gentiluomo con cilindro, maschera bianca e baffi (`res/drawable/logo.png`, 500×500). Nel login è mostrata a 250 dp, cioè circa 656 px a 420 dpi, quindi viene ingrandita e risulta morbida. Lo stile fotografico stona sia con la UI piatta al neon sia con le icone clip-art del tabellone.
- Non esiste un logotipo. “CYBEROPOLI” è un `Text3D` (`ui/screens/auth/view/composables/Text3D.kt`) in grassetto di sistema, verde con un'ombra magenta spostata, e copre le gambe della mascotte.
- Il mockup Figma (`docs/mockups/Cyberopoli.fig`, wireframe in scala di grigi) seguiva un'idea diversa e più coerente: mascotte su un motivo a circuito stampato, scritta in stile stencil, bottoni blu notte. È un buon punto di partenza per la Fase 3.
- L'icona dell'app è la foto della mascotte su uno sfondo fantascientifico molto carico: alle dimensioni di un'icona non si legge. Manca lo strato monocromatico per le icone a tema di Android 13+ (avviso lint `MonochromeLauncherIcon`).
- Da tenere presente in Fase 3: la mascotte ricorda sia l'omino del Monopoly sia la maschera di Guy Fawkes, e il tabellone usa i loghi veri dei social. Far evolvere la mascotte è l'occasione per renderla più riconoscibile come personaggio di Cyberopoli. Se tenere i loghi veri o passare a pittogrammi propri è una scelta da fare insieme alle direzioni visive.

## 3. Schermate

### Avvio e caricamento

`MainActivity.kt`, `ui/screens/loading/view/LoadingScreen.kt`

- All'avvio la finestra è bianca anche in tema scuro (sezione 2.2).
- `LoadingScreen` mostra uno spinner con la scritta “Caricamento”, senza nessun elemento del marchio. Viene anche inserito dentro altre schermate (Home, Profilo, Lobby, Partita), quindi i caricamenti hanno aspetti diversi. La Classifica usa un suo spinner e, se la lista è vuota, lo mostra per sempre (`RankingScreen.kt:44-60`).
- La modalità immersiva è attiva su tutte le schermate (`MainActivity.kt:37-56`): barra di stato e barra di navigazione restano nascoste anche nei form e nelle impostazioni.

### Accesso (login, registrazione, ospite)

`ui/screens/auth/view/`, screenshot `login.png`

- Il titolo nella barra in alto è “Auth”. `TopBar` cerca una stringa con lo stesso nome della route, ma nessuna stringa si chiama “Auth”, “Home” e così via (`ui/components/AppBar.kt:55-68`). Così ogni schermata mostra il nome inglese della route, anche in italiano. Anche il colore speciale previsto per l'Auth non si attiva mai, perché il confronto avviene fra la route completa e la stringa “Auth” (`AppBar.kt:79`).
- Il bottone principale “LOGIN” sembra secondario: `AuthButton` ha lo sfondo quasi bianco in tema chiaro (quasi nero in scuro), il testo magenta e un'ombra da 8 dp (`AuthButton.kt:29-38`). Lo stesso componente è usato per le azioni della Lobby.
- La scritta 3D copre la mascotte, e la mascotte è ingrandita oltre la sua risoluzione.
- I font sono mescolati: i campi in Nunito, schede e bottoni in Roboto. L'asterisco dei campi obbligatori è `Color.Red` (`ui/components/CyberOutlinedTextField.kt:44`). Gli errori compaiono come Toast (`AuthScreen.kt:78`), che spariscono e non sono legati al campo sbagliato.
- Sugli schermi alti la metà inferiore resta vuota.

### Home

`ui/screens/home/view/`. Non c'è uno screenshot, perché la Home richiede un account registrato.

- La card di benvenuto ha un gradiente verde → ciano → magenta al 60/40/20% sotto testo `onSurface` (`ui/components/CyberopoliGradientCard.kt:25-30`), quindi il contrasto cambia lungo la card. Lo stesso gradiente torna nel Profilo.
- La card “Gioca Ora” contiene un solo bottone (`PlayActionsCard.kt`). È l'azione principale dell'app, ma ha lo stesso peso visivo delle altre card.
- I titoli di sezione sono in magenta e le card hanno ombre. Le voci dello storico partite si leggono come un modulo da compilare: “Partite – data”, “Punti Internet: N”, “Risultato: Vinta” (`MatchHistoryItem.kt`).
- Le barre delle app più usate sono le `LinearProgressIndicator` di default: funzionano, ma sono anonime.

### Scansione

`ui/screens/scan/view/`

- Il titolo è ripetuto: nella barra in alto (“Scan”, non tradotto) e subito sotto come `Text3D` (“Scansiona”).
- L'anteprima della fotocamera è un quadrato fisso da 300 dp con bordo verde (`QRCodeScanner.kt:95-98`). Non c'è una cornice che guidi l'inquadratura e non c'è la torcia.
- “Entra” e “Entra con codice casuale” sono due bottoni pieni con lo stesso peso. “Entra” si disattiva quando manca il permesso sulle statistiche d'uso, senza spiegare perché (`ScanScreen.kt:189`).

### Lobby

`ui/screens/lobby/view/`, screenshot `lobby.png`

- Il codice della lobby, cioè l'informazione che serve agli altri giocatori, è la cosa meno visibile: una riga di testo normale (“Codice lobby: AS03PH”), senza modo di copiarlo o condividerlo.
- Per ogni giocatore c'è solo il nome e una piccola scritta “Pronto” o “In attesa”. Non compaiono né l'avatar né il colore che il giocatore avrà in partita.
- I tre bottoni “Non pronto”, “Esci” e “Inizia” sono identici (`LobbyActions.kt:34-51`): uscire e iniziare hanno lo stesso aspetto.
- Il centro dello schermo resta vuoto.
- Il conteggio usa `members.size` mentre la lista toglie i duplicati (`LobbyContent.kt:36,43`), quindi i due numeri possono non coincidere.

### Partita: tabellone 2D

`ui/screens/game/view/`, `ui/components/GameBottomBar.kt`, screenshot `board.png`, `dark.png`, `subscribe.png`

- L'azione principale è nascosta. “Lancia il dado” e “Passa il turno” sono voci di una `NavigationBar` (`GameBottomBar.kt:40-79`), cioè un componente pensato per navigare fra schermate. Il testo è magenta e le etichette lunghe vengono troncate (“Subscribe to the so…”).
- Il dado non compare a schermo: il numero arriva come testo dentro un dialog.
- Nessuno vede di chi è il turno. `currentTurnIndex`, `diceRoll` e `startAnimation` arrivano in `GameParams` ma nessun componente li legge (`ui/screens/game/viewmodel/GameParams.kt:20-28`).
- Le pedine sono avatar da 20 dp dentro un cerchio colorato da 24 dp nell'angolo della cella (`CellOccupants.kt:37-56`). I 2 dp di colore sono l'unico modo per distinguere i giocatori. Quando si spostano, le pedine saltano direttamente alla nuova cella.
- Il tabellone è un quadrato azzurro-verde con 12 dp di margine e bordi grigi da 2 dp (`Color.Gray`, contrasto 2,46:1 e 2,24:1). Il quadrato 3×3 al centro è vuoto. Le icone hanno stili diversi fra loro: loghi veri (TikTok, Facebook, YouTube, WhatsApp), stella clip-art, cappello da spia, cartello di divieto, router, monitor VPN, bandiera a scacchi. Sono anche ritagliate con `ContentScale.Crop`.
- Il punteggio compare due volte: nella legenda (“60 pts”, non tradotto) e nella riga “Punti Internet: 60”. Il bottone verde pieno “Modalità AR” fa concorrenza all'azione principale.
- Nel tema scuro il bottone AR verde neon e le azioni magenta sul grigio risultano stridenti.

### Dialoghi di gioco

`GameDialog.kt`, `QuestionResultDialog.kt`, `LoadingQuestionDialog.kt`, screenshot `chance.png`, `subscribe.png`, `hacker.png`

- Ogni opzione è un bottone verde pieno: “Accetta” e “Rifiuta” sono identici. Le risposte del quiz sono quattro pillole piene con il testo centrato su più righe (`GameDialog.kt:100-109`).
- Il titolo è centrato con 32 dp di margine per lato, per lasciare spazio all'icona di aiuto. Il risultato sono a capo strani, per esempio “Distracted / Conversation” rientrato in `hacker.png` (`GameDialog.kt:70-78`).
- La superficie ha una tinta verde e il titolo è verde: in tema chiaro il contrasto è 3,35:1.
- Il dialog non mostra l'icona o un'illustrazione dell'evento (hacker, chance, VPN…), anche se le icone esistono già.
- In `QuestionResultDialog` risposta giusta e sbagliata si distinguono solo per `Color.Green` e `Color.Red` (`QuestionResultDialog.kt:61-72`), senza una spunta o una croce. Per chi non distingue rosso e verde le due risposte sembrano uguali.
- “OK” e “Help” sono scritti a mano. Il bottone di aiuto è grande 24 dp (`GameDialog.kt:80-90`).

### Modalità AR

`ui/screens/ar/view/ARBox.kt`, `Reticle.kt`, `GameContent.kt:63-100`. Non ci sono screenshot, perché l'emulatore non ha ARCore.

- Non c'è nessuna guida. `ARBox` registra `trackingFailure` ma non lo mostra mai (`ARBox.kt:61,109`), quindi l'utente non vede messaggi come “muovi il telefono”.
- Il mirino è una croce rossa scritta a mano (`Reticle.kt:30-36`). “Posiziona il tabellone” è un FAB con dentro del testo e `padding(bottom = 140.dp)` (`ARBox.kt:163-174`). La freccia per chiudere è bianca e ha la descrizione inglese “Close AR Mode” (`GameContent.kt:81-85`).
- Per uscire dall'AR si preme un bottone che si chiama “Modalità AR”, perché la stessa riga viene riusata (`GameContent.kt:94-97`).
- Le pedine che stanno sulla stessa cella si sovrappongono nello stesso punto e non si muovono con un'animazione. I problemi dei modelli sono descritti nella sezione 5.

### Classifica

`ui/screens/ranking/view/`. Non c'è uno screenshot.

- Il podio usa le emoji di sistema (🥇👑, 🥈, 🥉) e oro, argento e bronzo scritti a mano con testo nero (`Top3RankingSection.kt:21-23`, `PodiumSlot.kt:114`). “Top 3”, “pt” e il formato “5#” sono scritti a mano.
- Ogni riga è una card dentro una card, con divisori fra una card e l'altra (`RankingListCard.kt`, `RankingListItem.kt`): tre cornici una dentro l'altra.
- Tutte le righe stanno in una `Column` con scroll e non in una lista lazy, e ognuna carica un avatar da 2000 px (sezione 6).
- Con la lista vuota lo spinner resta per sempre.

### Profilo

`ui/screens/profile/view/`

- In alto c'è lo stesso gradiente arcobaleno della Home. “Cambia avatar” ha l'icona della fotocamera, ma in realtà passa al successivo dei sei avatar predefiniti (`ProfileHeader.kt:57-67`, `util/AvatarUtils.kt:46-51`).
- La sezione di modifica mette una card dentro un'altra card con doppio padding (32 dp in tutto), e si apre e chiude con bottoni “Modifica Profilo” / “Nascondi” (`EditProfileSection.kt:78-118`). Le icone dei dialog di esito hanno descrizioni in inglese. “N/A” è scritto a mano (`GameStatisticsSection.kt:62`).
- La griglia 2×2 delle statistiche è strutturata bene, ma ha un aspetto generico.

### Impostazioni

`ui/screens/settings/view/`, screenshot `instructions.png`

- Le righe del tema sono fatte bene: alte 56 dp, selezionabili per intero, con `Role.RadioButton`. Possono fare da modello per le altre liste. Nella sezione lingua invece si può toccare solo il cerchio, non l'etichetta (`LanguageSection.kt:32-41`).
- Le regole del gioco stanno in un `AlertDialog` di nove pagine, con emoji nei titoli: molto testo dentro un dialog.
- Il bottone Esci è rosso con un'ombra da 8 dp e un contrasto di 3,22:1.
- I divisori usano `outline` invece di `outlineVariant`.

### Navigazione e barre

`ui/components/AppBar.kt`

- Impostazioni compare due volte: nella barra in basso e come icona nella barra in alto.
- L'icona di Scan è `Icons.Filled.Image` (una fotografia), quella della Classifica è `AutoGraph`.
- La voce selezionata è magenta con un indicatore al 20%. Quelle non selezionate usano `onBackground`.
- La barra in alto è grigia (`surfaceContainerHighest`) su tutte le schermate.

## 4. Accessibilità e lingue

### Colori dei giocatori

I colori vengono da `util/PlayerColorUtils.kt`. Nella legenda sono pallini da 16 dp e, trattandosi di elementi grafici, devono avere almeno 3:1 rispetto allo sfondo.

| Giocatore | Su legenda chiara `#D0D0D0` | Su legenda scura `#202020` |
| --- | --- | --- |
| viola `#6200EA` | 5,03:1 | 2,10:1 |
| rosso `#D50000` | 3,56:1 | 2,97:1 |
| verde `#00C853` | 1,45:1 | 7,28:1 |
| giallo `#FFAB00` | 1,23:1 | 8,59:1 |
| blu `#2962FF` | 3,18:1 | 3,32:1 |

Simulando il daltonismo (Machado et al. 2009, severità piena), queste coppie diventano difficili da distinguere (ΔE < 25): viola/blu per tutti e tre i tipi, verde/giallo per la protanopia, rosso/verde per la deuteranopia. Oggi il colore è l'unico elemento che distingue i giocatori, sia in 2D sia in AR.

### Testi non tradotti

Le stringhe EN e IT sono allineate (577 chiavi ciascuna, nessuna mancante). Restano però testi scritti direttamente nel codice, che in italiano compaiono in inglese:

- i titoli della barra in alto (nomi delle route, `AppBar.kt:55-68`);
- “OK” in sei punti (`GameDialog.kt:49,116`, `QuestionResultDialog.kt:94`, `GameScreen.kt:71,112,181`, `SettingsScreen.kt:159`);
- “pts” e “pt” (`PlayerLegend.kt:70`, `MyRankingPositionCard.kt:102`, `PodiumSlot.kt:96`, `RankingListItem.kt:108`), “Top 3”, “N/A”;
- le descrizioni per TalkBack “Logo”, “Close AR Mode”, “Help”, “Error Icon”, “Success Icon”;
- i nomi delle celle letti da TalkBack, che arrivano dai titoli inglesi di `BoardConfig.kt` (`GameCell.kt:35`).

### Altro

- Dimensione del testo: i bottoni hanno testo fisso a 18 sp, la scritta 3D è a 48 sp e le etichette della barra di gioco sono su una riga sola e già troncate. Con il testo di sistema ingrandito (1,3×–2×) è probabile che qualcosa venga tagliato o esca dallo spazio. Lo verificheremo con screenshot in M3.
- Aree di tocco: nel complesso vanno bene. I componenti Material rispettano i 48 dp e Compose allarga da solo l'area dei bersagli piccoli. Visivamente l'icona di aiuto nei dialog resta però di 24 dp.
- Errori comunicati con Toast: TalkBack li annuncia, ma spariscono e non sono legati al campo che ha causato l'errore.

## 5. Modelli 3D

### 5.1 Statistiche

Dati ottenuti con `npx @gltf-transform/cli@4.5.1 inspect`. Struttura e materiali sono stati letti direttamente dal JSON dei file. Tutti i modelli sono Y-up, senza animazioni e senza estensioni di compressione.

| File | Peso | Triangoli | Vertici | Materiali | Texture | Ingombro (unità) | Usato |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `board2.glb` | 172 KB | 252 | 256 | 12, di cui 11 con texture | 11 PNG 512×512: 150 KB su disco, circa 15 MB in GPU | 7 × 0,22 × 7, origine al centro | sì (`ARBox.kt:47`) |
| `board.glb` | 436 KB | 252 | 256 | 15 | 14 PNG | come sopra | no |
| `chess_pawn.glb` | 771 KB | 31.744 | 16.164 | 1 | nessuna | 0,79 × 1,58 × 0,79 | no |
| `blue_pawn.glb` | 771 KB | 31.744 | 16.164 | 1 | nessuna | come sopra | sì |
| `green_pawn.glb` | 580 KB | 31.744 | 16.164 | 1 | nessuna | come sopra | sì |
| `purple_pawn.glb` | 969 KB | 63.488 | 32.328 | 2 | nessuna | come sopra | sì |
| `red_pawn.glb` | 1,36 MB | 95.232 | 48.492 | 3 | nessuna | come sopra | sì |
| `yellow_pawn.glb` | 1,75 MB | 126.976 | 64.656 | 4 | nessuna | come sopra | sì |

### 5.2 Pedine

![Le cinque pedine: stessa forma, cambia solo il colore](audit/pawn-lineup.webp)

- Tutti i colori usano lo stesso pedone degli scacchi preso da Sketchfab (“Pawn.stl”). L'unica differenza fra i giocatori è il colore, con i problemi di daltonismo descritti nella sezione 4.
- Tre file contengono anche le pedine degli altri colori. `purple_pawn.glb` contiene verde e viola, `red_pawn.glb` verde, viola e rosso, `yellow_pawn.glb` tutti e quattro. Le copie hanno la stessa trasformazione, quindi le superfici coincidono pixel per pixel. Il colore che si vede dipende dall'ordine in cui Filament le disegna: c'è il rischio di vedere il colore sbagliato o uno sfarfallio, da verificare su telefono. In ogni caso il costo raddoppia o quadruplica. Una partita a cinque disegna 11 pedoni, cioè 349.184 triangoli, contro un budget di 25.000 per M5 (5 × 5.000).
- I colori sono stati scritti come valori sRGB nel campo `baseColorFactor`, che però è lineare. Il risultato è che Filament li mostra più chiari dei colori della UI. Il giallo ha anche una tinta diversa: `#FACC2E` invece di `#FFAB00`.

  | Giocatore | Colore nella UI | Colore mostrato in AR (circa) |
  | --- | --- | --- |
  | verde | `#00C853` | `#00E59B` |
  | viola | `#6200EA` | `#A700F6` |
  | rosso | `#D50000` | `#EC0000` |
  | giallo | `#FFAB00` | `#FDE776` |
  | blu | `#2962FF` | `#70A7FF` |

- I materiali non sono coerenti fra loro. Il verde ha metallic 0,70 e roughness 1,0 (metallo opaco), gli altri metallic 0,42 e roughness 0,22 (lucidi). Nessuno ha una parte emissiva.
- `blue_pawn.glb` è stato modificato con gltfeditor.com: contiene una matrice con valori dell'ordine di 1e-9 e l'estensione `KHR_node_visibility`, che non serve.
- La base del pedone sta 1,7 mm sotto l'origine, alla scala usata in AR.

### 5.3 Tabellone

- `board2.glb` corrisponde a `data/models/game/BoardConfig.kt` su tutte le 16 celle del percorso. Il controllo è stato fatto triangolo per triangolo, assegnando ogni tassello alla sua cella della griglia 7×7.
- L'origine è al centro e l'asse verticale è Y. Ogni cella misura 1 unità e la superficie dei tasselli sta a 0,217 unità, cioè 6,2 mm in AR.
- Esteticamente è una lastra piatta. La base grigio chiaro (`Material.001`) non ha texture. L'anello nero del percorso porta le stesse icone eterogenee del 2D. Il centro 3×3 e il bordo esterno sono vuoti. Mancano smussi, parti luminose e qualsiasi elemento del marchio.
- Le texture sono 512×512 per tassello. Un tassello di 2,9 cm visto da 30–50 cm occupa circa 100–150 px sullo schermo, quindi 256×256 bastano. Riunire le texture in un unico atlante ridurrebbe a uno solo gli 11 materiali con texture.
- `board.glb` è una versione precedente, con 15 materiali fra cui Twitch, Telegram, Discord e Instagram, e non viene usata.

### 5.4 Posizionamento in AR (`util/ARHelper.kt`)

`ARBox` scala il tabellone a 0,2 m. Nel sorgente di SceneView 4.79.0, `scaleToUnitCube` usa la dimensione massima (7 unità), quindi la scala è 0,2/7 per unità, e `centerOrigin` vale `null`, quindi il modello non viene ricentrato. Le pedine sono posizionate agli offset di `ARHelper.kt`, con scala 0,02 e `y = 0`. Da questi dati il centro della cella (riga r, colonna c) si trova a x = (c − 3) · 28,57 mm e z = (r − 3) · 28,57 mm. Gli offset scritti nella tabella sono spostati rispetto a questi centri:

| Cella | (riga, col) | Centro dal modello (mm) | `ARHelper.kt` (mm) | Errore x, z (mm) | Errore totale (mm) |
| --- | --- | --- | --- | --- | --- |
| 8 | (1,1) | −57,1, −57,1 | −66,0, −65,2 | −8,9, −8,1 | 12,0 |
| 9 | (1,2) | −28,6, −57,1 | −36,8, −65,2 | −8,2, −8,1 | 11,5 |
| 10 | (1,3) | 0,0, −57,1 | −7,5, −65,2 | −7,5, −8,1 | 11,0 |
| 11 | (1,4) | +28,6, −57,1 | +21,7, −65,2 | −6,8, −8,1 | 10,6 |
| 12 | (1,5) | +57,1, −57,1 | +51,0, −65,2 | −6,2, −8,1 | 10,1 |
| 15 | (2,1) | −57,1, −28,6 | −66,0, −36,0 | −8,9, −7,4 | 11,5 |
| 19 | (2,5) | +57,1, −28,6 | +51,0, −36,0 | −6,2, −7,4 | 9,6 |
| 22 | (3,1) | −57,1, 0,0 | −66,0, −3,0 | −8,9, −3,0 | 9,4 |
| 26 | (3,5) | +57,1, 0,0 | +51,0, −3,0 | −6,2, −3,0 | 6,9 |
| 29 | (4,1) | −57,1, +28,6 | −66,0, +24,0 | −8,9, −4,6 | 10,0 |
| 33 | (4,5) | +57,1, +28,6 | +51,0, +24,0 | −6,2, −4,6 | 7,7 |
| 36 | (5,1) | −57,1, +57,1 | −66,0, +51,0 | −8,9, −6,2 | 10,8 |
| 37 | (5,2) | −28,6, +57,1 | −36,8, +51,0 | −8,2, −6,2 | 10,2 |
| 38 | (5,3) | 0,0, +57,1 | −7,5, +51,0 | −7,5, −6,2 | 9,7 |
| 39 | (5,4) | +28,6, +57,1 | +21,7, +51,0 | −6,8, −6,2 | 9,2 |
| 40 | (5,5) | +57,1, +57,1 | +51,0, +51,0 | −6,2, −6,2 | 8,7 |

- Lo spostamento va da 6,9 a 12,0 mm, cioè dal 24 al 42% di una cella, ed è sempre verso −x e −z. Anche il passo è sbagliato: 29,25 mm in x invece di 28,57.
- Le pedine affondano nel tabellone. La superficie del tabellone sta a 6,2 mm e la base della pedina a −1,7 mm, quindi 7,9 mm della pedina (un quarto dei suoi 31,6 mm) restano dentro la lastra.
- Questi numeri vengono dal modello e dal codice, non da una misura su telefono. Per vederli ho ricostruito la scena in Blender con le stesse scale e gli stessi offset. I pallini bianchi segnano i centri calcolati:

![Vista dall'alto: le pedine stanno verso l'angolo in alto a sinistra rispetto al centro delle celle (pallini bianchi)](audit/ar-replica-top.webp)

![Vista radente: le basi delle pedine finiscono dentro la lastra del tabellone](audit/ar-replica-low.webp)

### 5.5 File `.blend` in `assets/models/`

- `board.blend` (1,18 MB, salvato con Blender 5.1) è il sorgente di `board2.glb`: contiene una sola mesh `Plane` da 252 triangoli e 15 slot di materiale, di cui 12 usati. Prende le texture dalla cartella relativa `//cells_img/`, ed è per questo che `cells_img/` sta negli assets. Altre sei immagini puntano a una cartella Download personale e risultano mancanti.
- `board.blend1` è la copia di backup che Blender crea in automatico, relativa a un salvataggio precedente.
- Per le pedine non esiste nessun sorgente `.blend`.
- Entrambi i `.blend` e `cells_img/` finiscono nell'APK senza essere letti a runtime.

## 6. File inutilizzati e peso

| File | Peso su disco | Peso nell'APK | Stato |
| --- | --- | --- | --- |
| `assets/models/board.glb` | 436 KB | 380 KB | non usato |
| `assets/models/chess_pawn.glb` | 771 KB | 360 KB | non usato |
| `assets/models/board.blend` | 1,18 MB | 210 KB | sorgente, non letto a runtime |
| `assets/models/board.blend1` | 1,18 MB | 210 KB | backup di Blender |
| `assets/models/cells_img/` (11 PNG) | 151 KB | ≈150 KB | texture del `.blend`, non lette a runtime |

Togliendoli dagli assets si risparmiano circa 1,3 MB compressi. Le pedine nuove previste in M5 (al massimo 300 KB l'una, senza copie duplicate) tolgono altri 2 MB circa.

- **Avatar.** Sono sei PNG da 2000×2000 px, 6,7 MB in tutto nell'APK, mostrati al massimo a 80 dp (circa 210 px a 420 dpi). Da Android 9 in poi ognuno occupa in memoria 2000×2000×4 byte ≈ 15 MiB, e in Classifica, dove possono comparire tutti e sei, si arriva a circa 92 MiB. Su Android 8.0–8.1, versioni che rientrano nel `minSdk 26`, le immagini in `drawable/` senza densità vengono ingrandite già in decodifica: a 420 dpi diventano 5250 px, cioè 105 MiB. È oltre i 100 MiB che Android accetta di disegnare, quindi c'è rischio di crash. È da verificare. La soluzione è salvarli in `drawable-nodpi/` come WebP da 512 px. Lint lo segnala già con `IconLocation`.
- **Logo.** `logo.png` (500×500) sta anch'esso in `drawable/` e viene mostrato ingrandito a 250 dp.
- **Risorse inutilizzate segnalate da lint:** 47 stringhe, i due drawable XML del template dell'icona (`ic_launcher_background`, `ic_launcher_foreground`) e la mipmap `ic_launcher_round`.

## 7. Cosa funziona già

- Build e controlli sono verdi, e le stringhe EN/IT sono allineate.
- La base è Material 3: `MaterialTheme` con schemi chiaro e scuro completi e scelta Chiaro/Scuro/Sistema nelle impostazioni. Il colore dinamico è spento, quindi i colori del marchio restano.
- L'edge-to-edge è attivo e tutte le schermate usano `Scaffold`.
- Le righe del tema nelle impostazioni hanno la semantica corretta e possono fare da modello.
- `board2.glb` ha la disposizione giusta, è leggero, centrato e Y-up.
- `PlayerColorUtils` assegna gli stessi colori su tutti i dispositivi, perché ordina i giocatori per id.
- Non ci sono animazioni personalizzate da correggere: quando si aggiungeranno, si possono fare subito nel modo giusto.

## 8. Priorità per la roadmap

Questa è una proposta: la divisione definitiva si decide nella Fase 4.

| Problema | Milestone suggerita |
| --- | --- |
| Tema vero: tipografia completa, forme, scala di spaziature, ruoli fissi per gli accenti, contrasti AA, correzione di `inverseOnSurface`, decisione sugli schemi a contrasto, sfondo della finestra e splash | M1 |
| Componenti: un solo set di bottoni (principale, secondario, distruttivo) al posto di `AuthButton` e `ProfileButton`, card senza ombre, dialog di gioco con gerarchia fra le opzioni e icona dell'evento, barra delle azioni di gioco al posto della `NavigationBar`, titoli tradotti nella barra in alto | M2 |
| Schermate: login (logotipo e bottone principale), home, lobby (codice in evidenza, colore dei giocatori), classifica (lista lazy, podio), profilo, impostazioni, scan, caricamento. Avatar e logo ottimizzati e testi non tradotti, man mano che si tocca ogni schermata | M3 |
| Tabellone 2D: dado visibile, turno corrente, pedine riconoscibili anche senza colore, spostamenti animati, icone coerenti. Interfaccia AR: guida al tracciamento, mirino, bottoni | M4 |
| Modelli: pedine nuove (≤5k triangoli, ≤300 KB, forme diverse per colore, colori lineari corretti, accento emissivo), tabellone con identità, offset calcolati dalla griglia, `.blend` e file inutilizzati fuori dagli assets | M5 |
| Icona adattiva con strato monocromatico, rifiniture, README EN/IT | M6 |

## Metodo e limiti

- **Codice:** letti tutti i file di `ui/` e `util/`, più `MainActivity.kt`, le risorse e il manifest.
- **Screenshot:** quelli del README, che coprono il percorso da ospite. Home, Profilo e Classifica richiedono un account registrato e sono stati valutati solo dal codice. L'AR è stata valutata dal codice e dai modelli, perché l'emulatore non ha ARCore.
- **Modelli:**
  - `gltf-transform inspect` per le statistiche;
  - JSON e buffer dei GLB letti direttamente per struttura, colori e disposizione delle celle;
  - render fatti con Blender 5.3 in background, importando i GLB con le stesse scale e gli stessi offset di `ARBox.kt` e `ARHelper.kt`;
  - comportamento di SceneView verificato sul sorgente del tag `v4.79.0` (`ModelNode.scaleToUnitCube`, `centerOrigin`).
- **Contrasto:** formula WCAG 2.x. Il daltonismo è stato simulato con Machado et al. 2009 a severità piena, considerando difficili da distinguere le coppie con ΔE76 < 25.
- **Da verificare su un telefono:** la posizione delle pedine in AR e lo sfarfallio delle copie sovrapposte, il rischio di crash degli avatar su Android 8.0–8.1 e il comportamento con il testo di sistema ingrandito.
