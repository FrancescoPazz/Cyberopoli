<p align="center">
  <img src="docs/logo.png" alt="Icona di Cyberopoli: un gentiluomo mascherato con il cilindro nero su fondo magenta" width="128">
</p>

<h1 align="center">Cyberopoli</h1>

<p align="center">
  Un gioco da tavolo multiplayer per Android sul benessere digitale, ispirato a Monopoly.<br>
  Il tuo uso reale del telefono decide i punti di partenza; social, domande e hacker fanno il resto.
</p>

<p align="center">
  Leggi in: <a href="README.md">English</a> · Italiano
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-B70070?style=flat&labelColor=17101F" alt="Android 8.0 o successivo">
  <img src="https://img.shields.io/badge/Kotlin-2.5-B70070?style=flat&labelColor=17101F" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-B70070?style=flat&labelColor=17101F" alt="Jetpack Compose con Material 3">
  <img src="https://img.shields.io/badge/backend-Supabase-B70070?style=flat&labelColor=17101F" alt="Backend Supabase">
  <img src="https://img.shields.io/badge/AR-ARCore%20%C2%B7%20SceneView-B70070?style=flat&labelColor=17101F" alt="Realtà aumentata con ARCore e SceneView">
  <img src="https://img.shields.io/badge/lingue-EN%20%C2%B7%20IT-B70070?style=flat&labelColor=17101F" alt="Lingue: inglese e italiano">
  <img src="https://img.shields.io/badge/licenza-MIT-B70070?style=flat&labelColor=17101F" alt="Licenza MIT">
</p>

## Da dove partire

| Vuoi | Vai a |
|---|---|
| **Capire il gioco** | [Come si gioca](#come-si-gioca): il tabellone, le caselle e come finisce una partita. |
| **Vederlo prima** | [Cosa trovi](#cosa-trovi): gli screenshot delle schermate principali. |
| **Sapere perché è fatto così** | [Design](#design): la sala giochi, i caratteri e i documenti che li spiegano. |
| **Provarlo sul telefono** | [Compilare e avviare](#compilare-e-avviare): Android Studio o due comandi Gradle. |
| **Configurare il generatore di imprevisti** | [Server LLM](#server-llm): il modello Ollama che scrive gli eventi dai tuoi dati d'uso. |
| **Modificare il codice** | [Sviluppo](#sviluppo): test, controlli e dove stanno le cose. |
| **Qualcosa non va** | [Domande](#domande-frequenti): accesso ai dati d'uso, AR, server LLM, nomi ospite. |

[Come si gioca](#come-si-gioca) · [Cosa trovi](#cosa-trovi) · [Design](#design) · [Compilare e avviare](#compilare-e-avviare) · [Server LLM](#server-llm) ·
[Sviluppo](#sviluppo) · [Domande](#domande-frequenti)

## Come si gioca

Due o più giocatori si trovano in una lobby, scansionando il suo codice QR o scrivendo il codice di sei caratteri.
Ognuno parte con dei **punti Internet** calcolati dal proprio telefono: 60, meno un punto ogni due ore di utilizzo
nell'ultima settimana, mai sotto 40. Poi si tira il dado a turno e ci si muove su un tabellone di 16 caselle.

| Casella | Cosa succede quando ti fermi lì |
|---|---|
| **Via** | Passarci completa un giro e ti dà 10 punti. |
| **TikTok, Facebook, YouTube, WhatsApp** | Libera: iscriviti al social al prezzo indicato. Già iscritto: pubblica un contenuto per uno, due o tre dei tuoi giri (10–15 punti, 5 in più per ogni giro in più). Contenuto di un altro: paghi il proprietario, fino ai punti che hai. |
| **Probabilità** (×4) | Una domanda a scelta multipla sul benessere digitale: la risposta giusta fa guadagnare i suoi punti, quella sbagliata li fa perdere. 50 domande, nessuna ripetuta nella stessa partita. |
| **Hacker** (×3) | Un imprevisto che ti costa punti, come "controlli il telefono mentre qualcuno ti parla". 40 sono già nell'app; fino a 5 in più li scrive un LLM dai tuoi dati d'uso. |
| **VPN** | Fino alla fine del tuo giro non paghi i contenuti degli altri. |
| **Blocca giocatore** | Scegli un giocatore: salta il suo prossimo turno. |
| **Blocca contenuto** | Scegli un giocatore: non paghi più i suoi contenuti. |
| **Router rotto** | Salti il tuo prossimo turno. |

La partita finisce per tutti quando un giocatore completa il quinto giro. Il punteggio di ognuno si somma al suo
profilo, e chi ha più punti conta una vittoria.

## Cosa trovi

| | |
|---|---|
| <img src="docs/screenshots/it/login.webp" alt="Schermata di accesso in tema scuro, con la mascotte di Cyberopoli contornata di neon e le schede Accedi, Registrati e Ospite" width="270"> | <img src="docs/screenshots/it/home.webp" alt="Home in tema scuro: il riquadro di benvenuto con 120 punti Internet e il pulsante Nuova partita, le app più usate della settimana, le ultime partite" width="270"> |
| *Accedi con email o Google, oppure gioca come ospite* | *Home: i tuoi punti, le app che usi di più e le ultime partite* |
| <img src="docs/screenshots/it/lobby.webp" alt="Lobby con il codice, due giocatrici pronte e i pulsanti Esci, Non pronto e Inizia" width="270"> | <img src="docs/screenshots/it/board.webp" alt="Tabellone in tema chiaro: le 16 caselle, le pedine di quattro giocatori, il dado al centro e il pulsante Lancia il dado" width="270"> |
| *Lobby: condividi il codice, preparati, inizia* | *Il tabellone, i giocatori e i tuoi punti* |
| <img src="docs/screenshots/it/subscribe.webp" alt="Finestra che propone l'iscrizione a Facebook per 9 punti Internet" width="270"> | <img src="docs/screenshots/it/chance.webp" alt="Domanda: qual è una buona pratica per mantenere un uso equilibrato dello smartphone, con quattro risposte" width="270"> |
| *Un social libero: iscriviti, poi pubblica lì i tuoi contenuti* | *Probabilità: rispondi e guadagna o perdi punti* |
| <img src="docs/screenshots/it/hacker.webp" alt="Evento hacker: Distrazione durante una conversazione, perdi 3 punti" width="270"> | <img src="docs/screenshots/it/ranking.webp" alt="Classifica con la tua posizione, il podio dei primi tre e gli altri giocatori" width="270"> |
| *Hacker: un imprevisto che ti costa punti* | *Classifica: la tua posizione e il podio* |
| <img src="docs/screenshots/it/instructions.webp" alt="Istruzioni di gioco alla prima pagina" width="270"> | <img src="docs/screenshots/it/dark.webp" alt="Tabellone in tema scuro, con le caselle al neon e le lampadine" width="270"> |
| *Le istruzioni, pagina per pagina* | *Tema scuro* |

| Schermata | Cosa c'è |
|---|---|
| **Accesso** | Email e password, Google, oppure ospite con il solo nome. Recupero password via email con un codice monouso. |
| **Home** | Il benvenuto, i pulsanti per giocare, le app che hai usato di più in settimana e le ultime partite. Solo utenti registrati. |
| **Scansione** | La fotocamera legge il QR di una lobby; puoi anche scrivere il codice o creare una lobby con un codice casuale. |
| **Lobby** | I giocatori e chi è pronto. L'host avvia la partita. Se esci dall'app per più di un minuto vieni tolto dalla lobby. |
| **Partita** | Il tabellone, i giocatori con il loro colore e i punti, le tue azioni (tira, muoviti, iscriviti, pubblica, passa) e le finestre di ogni casella. **Modalità AR** mostra lo stesso tabellone con le pedine su un tavolo, attraverso la fotocamera. |
| **Profilo** | Avatar, nome, punteggio totale, partite e vittorie; modifica di nome e password. Solo utenti registrati. |
| **Classifica** | Il podio, la tua posizione e la lista completa per punteggio totale. Solo utenti registrati. |
| **Impostazioni** | Tema (chiaro, scuro, di sistema), lingua (italiano, inglese), istruzioni di gioco; per gli utenti registrati anche cambio password e uscita. |

Ogni giocatore ha lo stesso colore e la stessa forma su tutti i telefoni: nella legenda, sul tabellone e come pedina AR.

## Design

Il gioco è un cabinato da sala giochi: acceso dalle insegne al neon in tema scuro, di giorno in tema chiaro. Niente è
affidato solo al colore: ogni giocatore ha un colore e una forma, ogni esito un'icona e una parola.

| | |
|---|---|
| <img src="docs/design/models/board-after.webp" alt="Il tabellone in AR: un cabinato scuro con caselle al neon, lampadine e pedine" width="400"> | <img src="docs/design/models/pawns-after.webp" alt="Tre pedine AR: una rossa con la testa triangolare, una verde con la testa rotonda, una gialla con la testa a rombo" width="400"> |
| *Il tabellone in AR* | *Una forma per ogni giocatore* |

| Documento (in inglese) | Cosa c'è |
|---|---|
| [Design system](docs/design/design-system.md) | Colori, caratteri, spazi, movimento, tutti i componenti e i modelli 3D. |
| [Direzioni visive](docs/design/visual-directions.md) | I tre stili messi a confronto, e perché ha vinto questo. |
| [Audit](docs/design/audit.md) | Cosa non andava nella vecchia interfaccia. |
| [Roadmap](docs/design/roadmap.md) | Come è stato diviso il lavoro, dai test con screenshot alla rifinitura. |

I caratteri sono [Bungee](https://fonts.google.com/specimen/Bungee) e [Rubik](https://fonts.google.com/specimen/Rubik),
con licenza SIL Open Font License; le licenze sono dentro l'app, in
[`assets/licenses`](Cyberopoli/app/src/main/assets/licenses).

## Compilare e avviare

Non c'è un APK pubblicato: si compila dal codice.

| Serve | Note |
|---|---|
| **JDK 17** | Gradle 9.9 e AGP 9.5 girano con la 17 o successive. Android Studio ne include uno. |
| **Android SDK** | La piattaforma 37.1 la scarica Gradle la prima volta. |
| **Un telefono con Android 8.0 o successivo** | La modalità AR richiede un dispositivo [supportato da ARCore](https://developers.google.com/ar/devices). |

```bash
cd Cyberopoli
./gradlew installDebug        # compila e installa sul telefono o sull'emulatore collegato
```

Oppure apri la cartella `Cyberopoli` in Android Studio e premi Run ▶.

Prima di entrare in una lobby l'app chiede l'**accesso ai dati di utilizzo**, nelle impostazioni di Android: legge per
quanto hai usato le app in settimana, per calcolare i punti di partenza e scrivere gli eventi hacker. Non legge altro.

## Server LLM

Il server LLM è facoltativo. All'inizio di una partita l'app manda un riepilogo del tuo utilizzo (app più usate, ore
settimanali, sessioni, sblocchi) a un server [Ollama](https://ollama.com) e riceve fino a cinque eventi hacker scritti
per te. Il modello è in [`cyberopoli_model`](cyberopoli_model): Llama 3 con un prompt di sistema che chiede penalità
brevi e ironiche in JSON.

```bash
ollama create cyberopoli_model -f cyberopoli_model
ollama serve                  # di default ascolta sulla porta 11434
```

Poi scrivi l'indirizzo del server in `Cyberopoli/local.properties`, che resta fuori da git, e ricompila l'app:

```properties
llm.url=http://192.168.1.10:11434
```

Senza quella riga l'app non manda nulla e la partita usa solo gli eventi già presenti, come quando il server non
risponde. Con un indirizzo `http://` i dati d'uso viaggiano non cifrati: usalo solo nella tua rete, altrove il server
deve avere `https://`.

## Sviluppo

```bash
cd Cyberopoli
./gradlew testDebugUnitTest   # test di unità, ViewModel, repository e Compose sulla JVM
./gradlew lintDebug ktlintCheck detekt
./gradlew koverLogDebug       # copertura delle righe
./gradlew recordRoborazziDebug   # ridisegna gli screenshot in app/src/test/screenshots
```

| Controllo | Cosa copre |
|---|---|
| **Test di unità** | Le regole del gioco (`GameRules`), i punteggi, il tabellone, i cataloghi di domande, il client LLM, la serializzazione dei modelli. |
| **Test dei ViewModel** | Accesso, lobby e partita con repository finti, compresi turni, giri e blocchi. |
| **Test dei repository** | Le query di partita, lobby e classifica contro un Supabase finto che risponde come PostgREST. |
| **Test Compose** | Componenti, schermate e tabellone, disegnati con Robolectric. |
| **Screenshot** | Ogni schermata in chiaro, in scuro e con il testo al 200%, registrata con Roborazzi. |
| **Modelli AR** | I file `.glb` a confronto con il tabellone e i colori del gioco. |
| **Lint, ktlint, detekt** | Lint di Android, formattazione e code smell; quelli già presenti per detekt sono elencati in `config/detekt/baseline.xml`. |
| **Su dispositivo** | Quello che non si può automatizzare (AR, fotocamera, due telefoni): [`docs/manual-test-checklist.md`](docs/manual-test-checklist.md). |

Ogni push li esegue tutti su GitHub ([`ci.yml`](.github/workflows/ci.yml)). Dependabot apre una pull request
settimanale quando una libreria ha una versione nuova.

<details>
<summary><b>Tecnologie</b></summary>

| Area | Librerie |
|---|---|
| **Interfaccia** | Jetpack Compose, Material 3, Navigation Compose, Koin per la dependency injection |
| **Backend** | Supabase: Auth (email, Google, anonimo), Postgrest, Realtime per gli aggiornamenti di lobby e partita |
| **Rete** | Client Ktor con OkHttp, kotlinx.serialization |
| **Fotocamera e QR** | CameraX, ML Kit barcode scanning |
| **Realtà aumentata** | ARCore e SceneView, con tabellone e pedine come modelli `.glb` |
| **Archiviazione** | DataStore per tema e lingua; lingua per-app con AppCompat |

</details>

<details>
<summary><b>Struttura del progetto</b></summary>

| Percorso | Contenuto |
|---|---|
| `Cyberopoli/app/src/main/java/.../data/models/game/GameRules.kt` | Le regole: movimento, giri, turni, cosa succede su ogni casella, pagamenti, punteggi |
| `.../data/models/game/BoardConfig.kt` | Le 16 caselle del tabellone e il loro ordine |
| `.../data/models/game/questions/` | Le 50 domande e i 40 eventi hacker |
| `.../data/repositories/` | Accesso a Supabase, un repository per area, ognuno dietro un'interfaccia |
| `.../data/services/LLMService.kt` | Client del server Ollama |
| `.../ui/theme/`, `.../ui/components/` | Colori, caratteri, forme e componenti condivisi |
| `.../ui/screens/` | Una cartella per schermata, con `view` e `viewmodel` |
| `.../ui/screens/ar/` | Modalità AR |
| `.../util/` | Dati di utilizzo, colori dei giocatori, avatar, date |
| `Cyberopoli/app/src/main/assets/models/` | Modelli del tabellone e delle pedine per l'AR |
| `Cyberopoli/app/src/test/` | Test; fake e dati di prova in `testing/`, screenshot in `screenshots/` |
| `Cyberopoli/config/detekt/` | Configurazione e baseline di detekt |
| `cyberopoli_model` | Modello Ollama per gli eventi hacker |
| `design/blender/` | Script che generano i modelli AR con Blender |
| `docs/` | Logo, screenshot, documenti di design (in inglese), checklist dei test manuali (in inglese), schema del database (`Cyberopoli.ddl`) e gli script che lo hanno cambiato nel tempo (`db/`) |

</details>

<details>
<summary><b>Dove cambiare le cose</b></summary>

| Vuoi cambiare | Guarda |
|---|---|
| Una regola, il numero di giri, i punti per un giro | `GameRules.kt` |
| Quale casella sta dove | `BoardConfig.kt` |
| Domande ed eventi | `questions/ChanceQuestions.kt`, `questions/HackerStatements.kt`, con i testi in `res/values/strings.xml` e `res/values-it/strings.xml` |
| Il prompt mandato all'LLM | `generateDigitalWellBeingStatements()` in `GameRepository.kt` |
| Colori e tema | `ui/theme/`, seguendo [`docs/design/design-system.md`](docs/design/design-system.md) |
| Il tabellone e le pedine AR | `design/blender/scripts/`, da rilanciare con Blender 5.3 |
| Il progetto Supabase | `SupabaseModule.kt`; [`docs/Cyberopoli.ddl`](docs/Cyberopoli.ddl) crea il database su un progetto nuovo |

</details>

## Domande frequenti

<details>
<summary><b>Perché l'app vuole l'accesso ai dati di utilizzo?</b></summary>

I punti di partenza dipendono da quanto hai usato il telefono nell'ultima settimana, e gli eventi hacker scritti
dall'LLM citano le app che usi di più. L'app legge solo tempi di utilizzo, sessioni e sblocchi, e manda quel riepilogo
solo al server LLM, se ne configuri uno. Senza il permesso non puoi entrare in una partita.

</details>

<details>
<summary><b>La modalità AR non parte.</b></summary>

Serve un telefono supportato da ARCore con Google Play Services per AR installato (il Play Store lo installa la prima
volta). Muovi lentamente il telefono sopra un tavolo finché la superficie viene riconosciuta, poi premi
**Posiziona il tabellone**.

</details>

<details>
<summary><b>Gli eventi hacker sono sempre gli stessi.</b></summary>

Non c'è un [server LLM](#server-llm) configurato, o non ha risposto, quindi la partita usa solo i 40 eventi già presenti.
Controlla che `llm.url` sia in `local.properties` e che il server sia acceso e raggiungibile dal telefono.

</details>

<details>
<summary><b>"Questo nome è già usato da un altro giocatore".</b></summary>

I nomi sono unici tra tutti i giocatori, ospiti compresi, quindi un ospite non può prendere un nome che qualcuno ha
già. Scegline un altro; anche un nome che hai usato in passato come ospite resta occupato da quel vecchio ospite.

</details>

<details>
<summary><b>Sono stato tolto dalla lobby.</b></summary>

Se esci dall'app per più di un minuto durante una lobby o una partita vieni tolto, così gli altri non restano ad
aspettarti.

</details>

Cyberopoli è il progetto di tesi per il corso di laurea in Ingegneria e Scienze Informatiche dell'Università di Bologna.

Rilasciato con [licenza MIT](LICENSE).
