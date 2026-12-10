# Design system di Cyberopoli

Questo documento fissa le regole visive del restyling. Parte dalla direzione Sala giochi, scelta l'8 dicembre 2026 fra le tre di [direzioni.md](direzioni.md), con i pittogrammi al posto dei loghi delle app. Le milestone della roadmap prendono i valori da qui: se un valore deve cambiare, si aggiorna prima questo documento. La logica di gioco non cambia.

- **Riferimenti:** l'[audit](audit.md) per i problemi di partenza e i mockup della direzione `SalaGiochi` per l'aspetto, che restano [nella storia di git](https://github.com/FrancescoPazz/Cyberopoli/tree/01004da/Cyberopoli/app/src/debug/java/com/unibo/cyberopoli/design).
- **Percorsi:** i file Kotlin sono indicati a partire da `Cyberopoli/app/src/main/java/com/unibo/cyberopoli/`, risorse e modelli a partire da `Cyberopoli/app/src/main/`.
- **Ambito:** l'app è solo verticale e pensata per il telefono.

![Sala giochi: Home e Partita, tema scuro e chiaro](direzioni/sala-giochi-schermate.webp)

## Principi

1. **Il tabellone è il cabinato.** Lampadine, aloni, zoccoli e dado inclinato stanno solo sulle superfici di gioco: tabellone, dado, pulsante principale e riquadro iniziale della Home. Liste, classifica, profilo e impostazioni usano i componenti Material 3 normali, con i colori e i font di questo documento.
2. **Al massimo un pulsante arcade per schermata**, per l'azione principale del momento.
3. **Mai solo il colore.** Ogni giocatore ha un colore e una forma. Vittoria, sconfitta, risposta giusta e risposta sbagliata hanno icona e testo.
4. **Due temi alla pari.** In tema scuro il neon si accende con gli aloni; in tema chiaro diventa bordi colorati e inchiostro scuro. Ogni elemento esiste in entrambi i temi.
5. **Il movimento racconta il gioco.** Rimbalzi e luci accompagnano quello che succede in partita: il dado, le pedine, il turno. Niente gira solo per decorazione, tranne le lampadine mentre è il tuo turno.

## Colore

### Palette

Le palette tonali partono da quattro colori seme e da due neutri. Ogni tono ha la luminosità esatta del tono Material 3 (L\* di CIELAB) e la tinta e la saturazione del seme in OKLCH; la saturazione scende solo dove il colore uscirebbe da sRGB.

| Palette | Seme | Ruolo nel gioco |
| --- | --- | --- |
| primary | `#FF3EA5`, rosa neon | azione principale, il giocatore stesso, logotipo |
| secondary | `#1FE5FF`, ciano | punti e dati, caselle social |
| tertiary | `#B4FF39`, lime | caselle imprevisto, esiti positivi |
| error | `#FF6A3D`, arancio | errori, caselle pericolo, esiti negativi |
| neutral | OKLCH, tinta 305°, croma 0,03 | superfici e testi |
| neutral variant | OKLCH, tinta 305°, croma 0,05 | contorni e testi secondari |

I ruoli seguono la mappa dei toni standard di Material 3, con tre eccezioni nel tema scuro per tenere acceso il neon: primary al tono 68 invece di 80 (onPrimary 10), secondary all'85 (onSecondary 15) e tertiary al 90 (onTertiary 15).

### Schema colori

Sono i 48 ruoli di `ColorScheme`. I ruoli `*Fixed` sono uguali nei due temi, come prevede Material 3.

| Ruolo | Chiaro | Scuro |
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

### Colori di gioco

Questi colori non fanno parte di `ColorScheme`. Vanno in una classe `GameColors`, fornita con una `CompositionLocal` accanto al tema. Fanno eccezione i colori dei giocatori, uguali nei due temi: stanno in `util/PlayerColorUtils.kt`, insieme alla forma e al modello 3D di ogni giocatore.

| Token | Chiaro | Scuro | Uso |
| --- | --- | --- | --- |
| `playerPurple` | `#6D00C0` | uguale | pedina a esagono |
| `playerRed` | `#E50019` | uguale | pedina a triangolo |
| `playerGreen` | `#00D865` | uguale | pedina a cerchio |
| `playerYellow` | `#FDD400` | uguale | pedina a rombo |
| `playerBlue` | `#008CDC` | uguale | pedina a quadrato |
| `ink` | `#14091F` | non usato, al suo posto primary | bordi del cabinato in tema chiaro: cornice del tabellone, dado, riquadro della Home, caselle del percorso |
| `bulbOn` | `#E0A100` | `#FFE08A` | lampadine accese |
| `bulbOff` | onSurface al 14% | onSurface al 14% | lampadine spente |
| `dieFace` | `#FFFFFF` | `#FFFFFF` | faccia del dado |

Gli zoccoli non hanno un token: sono il colore della faccia mescolato al nero (`lerp(colore, Color.Black, f)`), con f = 0,45 per il pulsante arcade e 0,5 per caselle e dado. I colori dei giocatori si assegnano in `util/PlayerColorUtils.kt` in base all'ordine degli id utente e non sono salvati, quindi cambiarli è sicuro.

### Categorie di casella

| Categoria | `GameTypeCell` | Colore |
| --- | --- | --- |
| Partenza | `START` | primary |
| Social | `YOUTUBE`, `TIKTOK`, `WHATSAPP`, `INSTAGRAM`, `FACEBOOK`, `TELEGRAM`, `DISCORD`, `TWITCH` | secondary |
| Contenuto pubblicato | `OCCUPIED` | secondary |
| Imprevisto | `CHANCE` | tertiary |
| Pericolo | `HACKER`, `BLOCK_CONTENT`, `BLOCK_PLAYER`, `BROKEN_ROUTER` | error |
| Protezione | `VPN` | primary |
| Vuota | `COMMON` | non disegnata |

Ogni categoria usa i quattro ruoli del suo colore: per esempio secondary, onSecondary, secondaryContainer e onSecondaryContainer.

### Contrasto

Per ogni tema sono verificate 26 coppie di testo, tutte almeno a 4,5:1, e 3 coppie grafiche, tutte almeno a 3:1. Sono verificate anche le coppie introdotte da questo documento: testi neon, icone delle caselle in tema scuro ed etichette della navigazione, tutte sopra 5,5:1.

- Il testo neon (logotipo, punti, scritta del turno) in tema scuro è primary o secondary schiarito con il bianco (55% per primary, 25–30% per secondary), con un'ombra colorata. L'ombra è decorazione: il colore del testo da solo supera 4,5:1.
- `outlineVariant` sta a circa 1,5:1 sulle superfici e serve solo per i bordi decorativi. I bordi che servono a riconoscere un controllo, come quelli dei campi di testo e dei bottoni outlined, usano `outline` o secondary.
- I colori dei giocatori non si usano mai per il testo. Le pedine hanno un contorno `onSurface` da 2,5 dp, che garantisce il 3:1 anche al giallo su bianco (da solo 1,4:1).
- Lampadine e aloni sono decorazione e non portano informazioni.

## Tipografia

Le famiglie sono due, entrambe con licenza OFL, in `Cyberopoli/app/src/main/res/font/` come sottoinsieme latino con pesi statici (188 KB in tutto). Le licenze sono in `Cyberopoli/app/src/main/assets/licenses/`.

- **Bungee** (`bungee_regular.ttf`) è un carattere da insegna tutto maiuscolo. Si usa solo per testi brevi, fino a tre parole: logotipo, numeri grandi, codice della lobby, scritta del turno al centro del tabellone. Mai in bottoni, liste, dialog o paragrafi. Un `AlertDialog` di Material prende il titolo da headlineSmall, che qui è Bungee: il titolo va quindi in titleLarge in modo esplicito. Un codice con lettere minuscole resta in Rubik Bold, perché Bungee le disegna maiuscole e la lobby le distingue.
- **Rubik** (`rubik_regular.ttf`, `rubik_medium.ttf`, `rubik_semibold.ttf`, `rubik_bold.ttf`) si usa per tutto il resto.

| Stile | Font | Peso | Dimensione / interlinea (sp) | Spaziatura |
| --- | --- | --- | --- | --- |
| displayLarge | Bungee | Regular | 46 / 51 | 0,02 em |
| displayMedium | Bungee | Regular | 36 / 42 | 0,02 em |
| displaySmall | Bungee | Regular | 29 / 35 | 0,02 em |
| headlineLarge | Bungee | Regular | 26 / 32 | 0,02 em |
| headlineMedium | Bungee | Regular | 22 / 29 | 0,02 em |
| headlineSmall | Bungee | Regular | 19 / 26 | 0,02 em |
| titleLarge | Rubik | SemiBold | 22 / 28 | 0 |
| titleMedium | Rubik | SemiBold | 16 / 24 | 0,15 sp |
| titleSmall | Rubik | SemiBold | 14 / 20 | 0,1 sp |
| bodyLarge | Rubik | Regular | 16 / 24 | 0,5 sp |
| bodyMedium | Rubik | Regular | 14 / 20 | 0,25 sp |
| bodySmall | Rubik | Regular | 12 / 16 | 0,4 sp |
| labelLarge | Rubik | Bold | 14 / 20 | 0,1 sp |
| labelMedium | Rubik | Medium | 12 / 16 | 0,5 sp |
| labelSmall | Rubik | Medium | 11 / 16 | 0,5 sp |

Gli stili in Bungee sono all'80% delle dimensioni di Material 3, arrotondati, perché le sue maiuscole sembrano più grandi di un testo misto alla stessa dimensione. Rubik usa le dimensioni di Material 3. Il pulsante arcade ha un suo stile: Rubik Bold 17/24.

- Le stringhe si scrivono con la sola iniziale maiuscola (“Tocca a te”), anche quando Bungee le mostra in maiuscolo.
- Punteggi, classifiche e tempi usano le cifre tabellari di Rubik (`fontFeatureSettings = "tnum"`), così i numeri restano allineati.
- Con il testo ingrandito fino al 200% nulla viene tagliato: i titoli in Bungee vanno a capo e i componenti hanno un'altezza minima, non fissa.

## Forme, spazi e profondità

### Forme

| Token | Raggio | Dove |
| --- | --- | --- |
| extraSmall | 10 dp | badge e piccoli elementi |
| small | 16 dp | campi di testo, menu, righe delle risposte |
| medium | 22 dp | chip dei giocatori |
| large | 28 dp | sezioni |
| extraLarge | 36 dp | riquadro iniziale della Home, dialog |
| pillola (`CircleShape`) | 50% | bottoni, chip di esito, indicatore della navigazione, barre |

Il gioco ha forme proprie: il tabellone ha angoli da 30 dp, le caselle da 12 dp e il dado al 22% del lato; avatar e lampadine sono tondi. Lo spessore normale dei bordi è 2 dp; la cornice del tabellone e le caselle del percorso hanno 3 dp, pedine e dado 2,5 dp.

### Spazi

La griglia è di 4 dp e si usano i valori 4, 8, 12, 16, 20, 24 e 32 dp.

- Il margine dello schermo e lo spazio fra le sezioni sono di 16 dp.
- Le sezioni hanno 16 dp di padding interno (20 dp il riquadro iniziale della Home) e 12 dp fra una riga e l'altra.
- Ogni elemento toccabile misura almeno 48 × 48 dp.

### Profondità

Niente ombre di Material 2. La profondità viene da tre elementi:

1. **Superfici tonali:** i livelli `surfaceContainer*`, come in Material 3.
2. **Zoccolo:** una copia della forma sotto l'elemento, spostata in basso di 6 dp per il pulsante arcade e di 4 dp per caselle e dado. Serve solo agli elementi del cabinato.
3. **Alone:** solo in tema scuro e solo sugli elementi accesi: cornice del tabellone, pulsante arcade, testo neon.
   - Per le forme si usa `Modifier.shadow` con `ambientColor` e `spotColor` uguali a primary. L'ombra colorata funziona da Android 9 (API 28): sotto quella versione l'alone si omette e resta il bordo.
   - Per il testo si usa `TextStyle.shadow` con blur 22–26, che funziona su tutte le versioni.

Home e Partita hanno sullo sfondo un alone primary radiale in alto, al 22% in tema scuro e al 10% in chiaro. Le altre schermate usano `surface` pieno.

## Icone, mascotte e logotipo

### Icone e pittogrammi

L'app usa una sola variante: Material Icons Filled, da `material-icons-core` e `material-icons-extended`, che sono già dipendenze. Le dimensioni sono 24 dp di norma, 20–22 dp nei bottoni, 16 dp nei chip di esito e il 44% del lato nelle caselle.

| `GameTypeCell` | Pittogramma | | `GameTypeCell` | Pittogramma |
| --- | --- | --- | --- | --- |
| `START` | `Flag` | | `TWITCH` | `LiveTv` |
| `YOUTUBE` | `SmartDisplay` | | `OCCUPIED` | `Campaign` |
| `TIKTOK` | `MusicNote` | | `CHANCE` | `QuestionMark` |
| `WHATSAPP` | `Forum` | | `HACKER` | `BugReport` |
| `INSTAGRAM` | `PhotoCamera` | | `BLOCK_CONTENT` | `Block` |
| `FACEBOOK` | `Groups` | | `BLOCK_PLAYER` | `PersonOff` |
| `TELEGRAM` | `AutoMirrored.Filled.Send` | | `BROKEN_ROUTER` | `WifiOff` |
| `DISCORD` | `Headset` | | `VPN` | `VpnLock` |

| Azione (`GameAction.id`) | Risorsa | Pittogramma |
| --- | --- | --- |
| `roll_dice` | `ic_dice` | `Casino` |
| `move_on` | `ic_move_on` | `AutoMirrored.Filled.ArrowForward` |
| `subscribe` | `ic_subscribe` | `PersonAdd` |
| `make_content` | `ic_make_content` | `Campaign` |
| `turn_pass` | `ic_skip` | `SkipNext` |
| `wait_your_turn` | `ic_stop_hand` | `HourglassTop` |

Le altre icone sono:
- **Navigazione:** `Home`, `Leaderboard`, `QrCodeScanner`, `Person`, `Settings`.
- **Barra in alto:** `AutoMirrored.Filled.ArrowBack` e `ViewInAr` per l'AR.
- **Dialog e risultati:** `AutoMirrored.Filled.HelpOutline` per l'aiuto, `Check` e `Close` per gli esiti, `PlayArrow` per la nuova partita.

Le risorse di caselle e azioni mantengono il nome (`res/drawable/ic_youtube.xml`, `ic_dice.xml` e così via). Cambia solo il contenuto, che diventa il tracciato Material, importato da Android Studio con Vector Asset e Clip Art. Così `GameTypeCell.kt` e `GameViewModel.kt` puntano alle stesse risorse e non cambiano. Si disegnano con `Icon` e il colore della categoria, mai con `Image` e `ContentScale.Crop`. Ogni pittogramma ha una descrizione per TalkBack in italiano e in inglese: il nome dell'app per le caselle social e il nome della categoria per le altre (“Imprevisto”, “Hacker”).

### Mascotte

La mascotte è `res/drawable/logo.png` e diventa un adesivo:
- **Aspetto:** resta a colori, con un contorno primary da 2,5 dp in entrambi i temi. In tema scuro ha anche un alone primary al 10% largo 7,5 dp. L'immagine non si ricolora e non si ritaglia.
- **Dimensioni:** 132 dp nel riquadro della Home, 160 dp nel caricamento e nell'accesso, 96 dp negli stati vuoti.
- **Disegno:** il contorno si disegna una volta e si tiene in cache con `drawWithCache`, non a ogni frame.

### Logotipo

“Cyberopoli” è testo, non un'immagine: Bungee headlineSmall, che lo mostra in maiuscolo. In tema chiaro è primary con un'ombra primary al 35% (blur 8); in scuro è primary schiarito al 55% con un'ombra primary al 95% (blur 26). Compare nella barra della Home, nell'accesso e nel caricamento.

### Icona dell'app

![L'icona di prima, quella nuova e la sua versione a tema](icona.webp)

È l'unico posto in cui la mascotte si ritaglia: a 48 dp la figura intera diventa una macchia.

- **Icona:** il busto della mascotte sul primaryContainer del tema scuro (`#8C0055`). Il fondo non segue il tema dell'app, come tutte le icone. Sta in `res/mipmap-anydpi/ic_launcher.xml`, e il primo piano è una sola immagine, `res/drawable-nodpi/ic_launcher_foreground.webp`.
- **Icona a tema** (Android 13): cilindro, maschera e papillon in un colore solo, scelto dal sistema. È il vettore `res/drawable/ic_launcher_monochrome.xml`.

## Movimento

`MaterialTheme` riceve `MotionScheme.expressive()`, disponibile in Material3 1.5.0. Queste sono le molle dello schema:

| Specifica | Smorzamento | Rigidità | Uso |
| --- | --- | --- | --- |
| `fastSpatialSpec` | 0,6 | 800 | pressione del pulsante, balzo della pedina |
| `defaultSpatialSpec` | 0,8 | 380 | dado che atterra, dialog, chip |
| `slowSpatialSpec` | 0,8 | 200 | elementi grandi: tabellone, schermate |
| `fastEffectsSpec`, `defaultEffectsSpec`, `slowEffectsSpec` | 1,0 | 3800, 1600, 800 | colori e opacità, senza rimbalzo |

| Momento | Cosa si vede | Come |
| --- | --- | --- |
| Lancio del dado | il dado gira al centro del tabellone, atterra con un rimbalzo e mostra il numero | rotazione di circa 600 ms, atterraggio con `defaultSpatialSpec` |
| Movimento | la pedina avanza casella per casella con un piccolo balzo, e le caselle del percorso si accendono al passaggio | un balzo per casella, l'ultimo con `fastSpatialSpec`; al massimo 1,5 s in tutto |
| Arrivo | la casella di destinazione si riempie del suo colore | `defaultEffectsSpec` |
| Pulsante arcade | la faccia scende di 4 dp nello zoccolo quando la premi | `fastSpatialSpec` |
| Il tuo turno | le lampadine si rincorrono a coppie finché non lanci il dado | `rememberInfiniteTransition`, un passo ogni 120 ms: ogni lampadina lampeggia circa due volte al secondo, sotto il limite di tre delle WCAG |
| Cambio turno | il chip del giocatore di turno si accende | `defaultEffectsSpec` |
| Dialog | entra ingrandendosi da 0,9 con una dissolvenza | `defaultSpatialSpec` e `defaultEffectsSpec` |

Con l'impostazione di sistema “Rimuovi animazioni” (scala animazioni a 0) le animazioni passano subito allo stato finale. Vale per tutte le API di animazione di Compose: `animate*AsState`, `Animatable`, `updateTransition`, `AnimatedContent` e `rememberInfiniteTransition` (verificato nel codice di animation-core 1.13.1). Ne seguono tre regole:

- Niente cicli scritti con `delay`.
- Ogni stato finale deve bastare da solo: il dado mostra il numero, la pedina è sulla destinazione, le lampadine sono accese a una sì e una no.
- Nessuna informazione passa solo dal movimento: il turno è anche scritto.

## Componenti

### Pulsante arcade

- **Forma:** faccia a pillola primary con un bordo da 2 dp di primary schiarito al 35%. Sotto c'è uno zoccolo a pillola di primary scurito al 45%, spostato in basso di 6 dp. Altezza minima 64 dp, larghezza piena dentro i margini.
- **Contenuto:** testo Rubik Bold 17/24 in onPrimary; icona da 22 dp a sinistra, a 10 dp dal testo.
- **Stati:**
  - premuto: la faccia scende di 4 dp;
  - disabilitato: faccia surfaceContainerHighest, testo e icona onSurface al 38%, niente zoccolo né alone;
  - focus da tastiera: anello da 3 dp in secondary attorno alla faccia;
  - tema scuro: alone da 18 dp.
- **In Partita:**
  - con una sola azione permessa (`actionsPermitted`), il pulsante mostra quella;
  - quando non è il tuo turno, resta disabilitato con “Aspetta il tuo turno”;
  - quando le azioni sono due (un'offerta come “Iscriviti” o “Pubblica un contenuto”, più “Passa il turno”), al posto del pulsante arcade ci sono due bottoni tonali affiancati e dello stesso peso. Il gioco parla di scelte consapevoli, e l'interfaccia non deve spingere verso nessuna delle due.

### Altri bottoni

| Tipo | Componente | Colori | Quando |
| --- | --- | --- | --- |
| Pieno | `Button` | primary, onPrimary | conferma nei dialog |
| Tonale | `FilledTonalButton` | secondaryContainer, onSecondaryContainer | azioni alternative, risposte alle domande |
| Outlined | `OutlinedButton` | bordo 2 dp secondary, testo secondary | rifiuta, annulla |
| Distruttivo | `Button` | error, onError | esci dalla partita, elimina l'account |
| Testo | `TextButton` | primary | azioni minori |

Tutti a pillola, alti almeno 48 dp, con 24 dp di padding orizzontale: 16 dp se hanno un'icona o se stanno in due su una riga.

### Barra in alto e icon button

- Gli icon button misurano 48 dp, con l'icona da 24 dp. Il bottone AR è un `FilledTonalIconButton` secondaryContainer a destra nella barra, con la descrizione “Modalità AR” e il suo stato.
- La barra in alto è trasparente sullo sfondo:
  - **Home:** logotipo e avatar;
  - **Partita:** indietro, il nome dell'app in titleLarge con il codice della lobby sotto in labelMedium onSurfaceVariant, e il bottone AR;
  - **altre schermate:** titolo in titleLarge.

### Barra di navigazione

- **Aspetto:** contenitore surfaceContainer senza elevazione, indicatore a pillola primary con l'icona in onPrimary. L'etichetta della voce selezionata è primary, le altre onSurfaceVariant (labelMedium).
- **Voci:** sono cinque: Home, Classifica, Scansiona, Profilo, Opzioni. In italiano “Impostazioni” non sta negli 82 dp di una voce e diventa “Opzioni”, anche come titolo della schermata. In inglese resta “Settings”.
- **Testo grande:** dal 130% in su le cinque etichette non stanno nella barra. Si vede solo quella della voce attiva, che può finire con un'ellissi; le altre restano nella semantica, così TalkBack legge ancora il nome di ogni voce.

### Sezioni e riquadro iniziale

- **Sezione:**
  - forma large, surfaceContainer, bordo 2 dp outlineVariant;
  - padding 16 dp, titolo in titleMedium, righe distanziate di 12 dp.
- **Riquadro iniziale della Home:**
  - forma extraLarge, surfaceContainer;
  - bordo 2 dp, primary in tema scuro e `ink` in chiaro, padding 20 dp;
  - contiene la mascotte da 132 dp a sinistra, il saluto in titleLarge, “Punti Internet” in labelMedium onSurfaceVariant e i punti in displaySmall secondary (neon in tema scuro, cifre tabellari);
  - sotto, il pulsante arcade “Nuova partita” a tutta larghezza.
- **Righe:** testo principale in bodyLarge onSurface, secondario in bodyMedium onSurfaceVariant, chip o valore a destra.
- `CyberopoliCard` e `CyberopoliGradientCard` (`ui/components/`) vengono sostituite dalla sezione: i gradienti non fanno parte del sistema.

### Chip di esito e app più usate

- **Chip di esito:** pillola con icona da 16 dp e testo in labelLarge, padding 8 dp a sinistra, 12 dp a destra e 4 dp in alto e in basso. “Vinta” è su tertiaryContainer con `Check`; “Persa” è su errorContainer con `Close`.
- **App più usate:** sono le app del telefono, quindi niente pittogrammi. Ogni riga ha il nome in bodyLarge e le ore in labelLarge con cifre tabellari. Sotto c'è una barra a pillola alta 14 dp, con la traccia surfaceContainerHighest e il riempimento secondary.

### Fila dei giocatori

- **Chip:** uno per giocatore, fino a cinque in una fila sola, tutti della stessa larghezza. Forma medium, surfaceContainerHigh, bordo 2 dp outlineVariant. Il giocatore di turno ha primaryContainer e un bordo 2 dp primary.
- **Contenuto:** avatar tondo da 40 dp con la pedina da 20 dp in basso a destra; nome in labelLarge, punti in labelMedium con cifre tabellari.
- **Testo ingrandito:** dal 130% i chip sono due per riga, con l'avatar accanto al nome e ai punti.
- **TalkBack:** una sola descrizione per chip, per esempio “Ada, punti: 120, è il suo turno”.

### Pedina 2D

- **Aspetto:** la forma del giocatore (esagono, triangolo, cerchio, rombo, quadrato), con un contorno onSurface da 2,5 dp e un riflesso bianco al 60% in alto a sinistra.
- **Dimensioni:** il 40% del lato della casella per il giocatore di turno, il 34% per gli altri.
- **Posizione:** negli angoli della casella, con 2 dp di margine, e al centro per il quinto giocatore. Ognuno tiene sempre lo stesso posto.
- **Giocatore di turno:** in più ha un alone del suo colore al 30%.

### Tabellone 2D

- **Contenitore:** quadrato con angoli da 30 dp e fondo surfaceContainerLowest. La cornice è da 3 dp: primary con alone in tema scuro, `ink` in chiaro.
- **Lampadine:**
  - 12 per lato, di raggio 3,5 dp, a metà dell'anello esterno di celle;
  - accese a una sì e una no: le accese sono `bulbOn` e in tema scuro hanno un alone; le spente sono `bulbOff`;
  - in chiaro le lampadine accese hanno un anello `ink` al 50%.
- **Caselle:**
  - piastrella con angoli da 12 dp, a 4 dp dal bordo della cella; la faccia è alta il 90% e sotto c'è uno zoccolo da 4 dp nel colore della categoria scurito al 50%;
  - faccia normale: in tema scuro surfaceContainerHigh con bordo 2 dp e icona nel colore della categoria; in chiaro il container della categoria, con bordo 2 dp nel colore della categoria e icona nel suo onContainer;
  - caselle del percorso: il bordo diventa da 3 dp, primary in tema scuro e `ink` in chiaro;
  - destinazione: faccia piena nel colore della categoria e icona nel suo colore “on”.
- **Centro (3 × 3 celle):**
  - il dado, largo 1,25 celle;
  - sotto, “Tocca a te” oppure “Turno di Bea”, in Bungee headlineSmall secondary (neon in tema scuro), su tre righe al massimo: il testo si rimpicciolisce per starci, così un nome lungo non si taglia;
  - durante il tuo turno, quando il dado si ferma, “Hai fatto 4” in bodyMedium onSurfaceVariant;
  - la scritta del turno è una live region, così TalkBack annuncia ogni cambio.

### Dado

- **Faccia:** bianca, con angoli al 22% del lato e bordo `ink` da 2,5 dp, inclinata di −8°.
- **Zoccolo:** primary scurito al 50%.
- **Punti:** primary in tema chiaro, primaryContainer in tema scuro.

### Dialog di gioco

Le regole valgono per `ui/screens/game/view/composables/GameDialog.kt` e `QuestionResultDialog.kt`.

- **Superficie:** forma extraLarge, surfaceContainerHigh, padding 24 dp, larghezza massima 560 dp. Se il contenuto non sta nello schermo, per esempio con il testo al 200%, il dialog scorre invece di schiacciare le risposte.
- **Intestazione:**
  - se il dialog nasce da una casella, in alto c'è il suo pittogramma in una piastrella da 48 dp con il container della categoria;
  - poi il titolo in titleLarge onSurface, centrato, e il testo in bodyMedium onSurfaceVariant.
- **Aiuto:** icon button da 48 dp con `HelpOutline` in alto a destra e una descrizione tradotta. Oggi è da 24 dp e ha la descrizione fissa “Help”.
- **Opzioni:**
  - per una scelta (accetta o rifiuta), la prima opzione è un bottone pieno e la seconda un outlined, affiancati se stanno su una riga;
  - per le risposte a una domanda, ogni risposta è un bottone tonale a tutta larghezza, con il testo a sinistra, alto almeno 56 dp e libero di andare a capo;
  - il testo fisso “OK” diventa una stringa tradotta.
- **Esito della domanda:**
  - la risposta giusta sta su tertiaryContainer, con `Check` e la scritta “Risposta giusta”;
  - la risposta scelta, se è sbagliata, sta su errorContainer, con `Close` e la scritta “La tua risposta”;
  - le altre stanno su surfaceContainerHighest;
  - le righe hanno forma small, e il dialog si chiude con un bottone pieno.
  - Oggi giusto e sbagliato si distinguono solo per il colore, verde o rosso scritto nel codice.

### Altri componenti

- **Campi di testo:** `OutlinedTextField` con forma small, bordo 1 dp outline (2 dp primary con il focus), etichetta in bodyLarge, errori in error con un'icona. Sostituiscono lo stile di `CyberOutlinedTextField`. In M2 il campo ha preso forma e asterisco, in M3 gli errori con l'icona.
- **Snackbar e indicatori:** la snackbar è su inverseSurface con forma small. Gli indicatori di progresso sono primary su una traccia surfaceContainerHighest.
- **Caricamento:** mascotte adesivo da 160 dp, logotipo e indicatore lineare.
- **Stati vuoti:** mascotte da 96 dp, una frase che dice cosa fare e un bottone per farlo.

## Modelli 3D in AR

In AR il tabellone è il cabinato di notte e non cambia con il tema dell'app.

### Misure e assi

- I modelli sono glTF, con Y in alto e trasformazioni applicate.
- **Tabellone:**
  - misura 7 × 7 unità, una per cella, con l'origine al centro;
  - `ArBoard.kt` lo scala a 0,2 m sulla dimensione più grande, quindi niente deve uscire dai 7 × 7 né superare 7 unità di altezza: cornice e lampadine stanno nell'anello esterno, cioè righe e colonne 0 e 6;
  - la base appoggia a y = 0 e il piano delle caselle sta a 0,4 unità, cioè 11,4 mm. Le pedine si posano lì: prima stavano a y = 0 e affondavano di 8 mm.
- **Centro delle celle:** il centro della cella in riga r e colonna c è a x = c − 3 e z = r − 3, in unità del tabellone. `util/ARHelper.kt` usa questa formula, e le pedine sono figlie del tabellone: lo seguono quando si sposta, si ruota o si ridimensiona.
- **Pedine:**
  - l'origine è al centro della base, e sul tabellone si scalano di 0,7, quindi 1 unità corrisponde a 20 mm;
  - sono alte 1 unità (20 mm) e hanno la base di 0,6 unità (12 mm), così quattro pedine stanno in una casella da 28,6 mm.

### Materiali

I materiali sono PBR di glTF, senza texture. I valori lineari vanno in `baseColorFactor`: prima i file contenevano valori sRGB in campi lineari, e le pedine risultavano più chiare del colore del giocatore.

Le parti emissive hanno bisogno di due accorgimenti nei modelli, entrambi in `design/blender/scripts/kit.py`:

- **L'emissione non è il colore della tabella.** In AR SceneView applica il tone mapping Filmic, un canale alla volta e nello spazio Rec. 2020. Con i valori della tabella e l'emissione a 2, il lime degli imprevisti diventa il giallo di un giocatore; a 1 i colori escono pastello. Lo script fa il conto al contrario, così sullo schermo arriva il colore della palette all'80% della luminosità. Quell'80% è `NEON_BRIGHTNESS`, verificato su un telefono alla luce di una lampada.
- **Il colore base è un metallo nero e ruvido,** che non riflette nulla: altrimenti la luce della stanza si somma al neon e lo schiarisce.

Serve anche un'impostazione in `ARBox.kt`, `emissiveFollowsLightEstimate = false`: di suo SceneView abbassa l'emissione insieme alla luce della stanza, fino a un quinto, e di sera il rosa del tabellone diventava bordeaux. Un'insegna al neon fa il contrario.

Per lo stesso motivo base e caselle sono quasi del tutto metalliche (metallic 0,8): come dielettrici, i riflessi della stanza le fanno diventare grigie.

| Parte | Materiale | Colore sRGB | Lineare |
| --- | --- | --- | --- |
| Base del tabellone | metallic 0,8, roughness 0,6 | `#120B19` | (0,006, 0,003, 0,010) |
| Caselle e lampadine spente | metallic 0,8, roughness 0,5; le caselle hanno smusso e zoccolo | `#2E2737` | (0,027, 0,020, 0,038) |
| Cornici di partenza e protezione, bordo del tabellone, logotipo | emissivo | `#FF3EA5` | (1,000, 0,048, 0,376) |
| Cornici: social | emissivo | `#1FE5FF` | (0,014, 0,784, 1,000) |
| Cornici: imprevisto | emissivo | `#B4FF39` | (0,456, 1,000, 0,041) |
| Cornici: pericolo | emissivo | `#FF6A3D` | (1,000, 0,144, 0,047) |
| Lampadine, una sì e una no | emissivo | `#FFE08A` | (1,000, 0,745, 0,254) |
| Pittogrammi | emissivo | colore della categoria; sono geometria, presa dai tracciati di `res/drawable` | |

Le pedine sono di plastica lucida (metallic 0, roughness 0,25). Poggiano su un disco `ink` con un anello emissivo, che ha la tinta del giocatore alla massima luminosità.

| Giocatore | sRGB | Lineare | Testa |
| --- | --- | --- | --- |
| Viola | `#6D00C0` | (0,153, 0,000, 0,527) | prisma esagonale, basso e largo: di lato non deve sembrare il cubo |
| Rosso | `#E50019` | (0,784, 0,000, 0,010) | cono a base triangolare |
| Verde | `#00D865` | (0,000, 0,687, 0,130) | sfera |
| Giallo | `#FDD400` | (0,982, 0,658, 0,000) | ottaedro allungato |
| Blu | `#008CDC` | (0,000, 0,262, 0,716) | cubo smussato |

| Prima | Dopo |
| --- | --- |
| ![Il tabellone di prima: una lastra bianca, con le pedine fuori dalle caselle](modelli/tabellone-prima.webp) | ![Il tabellone nuovo: il cabinato di notte, con le pedine al centro delle caselle](modelli/tabellone-dopo.webp) |
| ![Le pedine di prima, tutte uguali: quelle del rosso e del giallo si vedono viola](modelli/pedine-prima.webp) | ![Le pedine nuove, ognuna con la sua forma](modelli/pedine-dopo.webp) |

Le immagini vengono dall'emulatore, con il motore e il tone mapping che SceneView usa in AR.

### Limiti

- Ogni pedina ha al massimo 5.000 triangoli e pesa al massimo 300 KB, con una sola mesh per file. Prima alcuni file contenevano anche le pedine degli altri colori, e il giallo si vedeva rosso o viola.
- Il tabellone pesa al massimo 1,5 MB.
- I file mantengono gli stessi nomi, `models/{purple,red,green,yellow,blue}_pawn.glb` e `models/board2.glb`, così i percorsi in `PlayerColorUtils.kt` e `ArBoard.kt` non cambiano.

## Testi

- Le frasi hanno solo l'iniziale maiuscola e ogni testo nuovo esiste in italiano e in inglese (`values/` e `values-it/`), comprese le descrizioni per TalkBack.
- Un'azione ha lo stesso nome sul bottone, nel dialog e nella conferma. Le stringhe delle azioni hanno lo stesso nome dell'id (`GameBottomBar.kt` le cerca così) e in M3 diventano:

| Id | Italiano | Inglese |
| --- | --- | --- |
| `roll_dice` | Lancia il dado | Roll the dice |
| `move_on` | Spostati | Move |
| `subscribe` | Iscriviti | Subscribe |
| `make_content` | Pubblica un contenuto | Post content |
| `turn_pass` | Passa il turno | End turn |
| `wait_your_turn` | Aspetta il tuo turno | Wait for your turn |
| `new_game_button` | Nuova partita | New game |

- I messaggi di errore dicono cosa è successo e come rimediare, senza scuse.

## Accessibilità

Ogni PR del restyling controlla questi punti:

- I testi stanno almeno a 4,5:1, il testo grande (da 24 sp, o 18,66 sp in grassetto) e gli elementi grafici necessari almeno a 3:1.
- Ogni elemento toccabile misura almeno 48 × 48 dp.
- Icone senza testo, caselle, pedine e dado hanno una descrizione in italiano e in inglese.
- Il cambio di turno viene annunciato da TalkBack (live region).
- Con il testo al 200% nulla è tagliato.
- Con “Rimuovi animazioni” attivo ogni schermata arriva allo stato finale corretto.
- Nessuna informazione è affidata solo al colore.

## Da dove parte il codice (M1)

- `ui/theme/Color.kt`: i 48 ruoli di questo documento al posto dei colori attuali. Si eliminano gli schemi a contrasto medio e alto e il parametro `dynamicColor`: esistono, ma `ui/navigation/Navigation.kt` non li usa.
- `ui/theme/Type.kt`: le famiglie Bungee e Rubik e la scala tipografica.
  - I font si spostano da `app/src/debug/res/font/` a `app/src/main/res/font/`, e `ic_font.ttf` e `ic_font_bold.ttf` (258 KB) si eliminano.
  - Le licenze OFL vanno in `app/src/main/assets/licenses/`, così accompagnano i font nell'APK come chiede la licenza.
- `ui/theme/Shape.kt`, file nuovo, con le forme.
- `ui/theme/Theme.kt`: `MaterialTheme(colorScheme, motionScheme = MotionScheme.expressive(), shapes, typography)` e la `CompositionLocal` di `GameColors`.
- `util/PlayerColorUtils.kt`: i nuovi colori dei giocatori.
- I mockup di debug sono rimasti come riferimento fino alla rifinitura (M6), che li ha cancellati.

## Cosa cambia rispetto ai mockup

- “Vinta” usa tertiaryContainer (lime) invece di primaryContainer: gli esiti positivi sono lime e primary resta per le azioni.
- Ogni app social ha il suo pittogramma, mentre nei mockup alcune lo condividevano.
- Il pulsante arcade ha un'altezza minima e non fissa, per reggere il testo ingrandito.
- Con due azioni possibili compaiono due bottoni tonali dello stesso peso.
- In italiano “Impostazioni” diventa “Opzioni”.
