# Direzioni visive per il restyling

Questo documento propone tre direzioni visive per Cyberopoli. Tutte restano nel mondo cyber e digitale, mantengono la mascotte e rispondono ai problemi emersi nell'[audit](audit.md). Per poterle confrontare, ogni direzione è applicata alle stesse due schermate, Home e Partita, con gli stessi dati di esempio e in tema chiaro e scuro.

Serve una scelta: una delle tre oppure una combinazione. Dalla direzione scelta nasce `design-system.md`, che fissa i token per la roadmap.

- **Data:** 8 dicembre 2026, branch `docs/ui-restyling`, partito da `develop` al commit `1308fa9`.
- **Mockup:** sono in Compose, in `Cyberopoli/app/src/debug/java/com/unibo/cyberopoli/design/`. Esistono solo nella build di debug, quindi non finiscono nell'APK di release, e verranno cancellati quando le schermate vere saranno rifatte.
- **Screenshot:** emulatore 1080×2400 a 420 dpi, app in italiano.

## Come vedere i mockup

In Android Studio, `MockupPreviews.kt` contiene tre anteprime: Home, Partita e foglio di stile, ognuna con le varianti per direzione e tema.

Su un emulatore o un telefono con la build di debug installata:

```sh
adb shell am start -n com.unibo.cyberopoli/.design.DesignMockupActivity \
  --es direction Circuito --es screen home --ez dark true
```

`direction` può essere `Circuito`, `SalaGiochi` o `Schermo`; `screen` può essere `home`, `game` o `style`. I mockup sono statici: toccarli non ha effetto e non hanno animazioni, che qui sono descritte a parole.

## Le tre direzioni in breve

| Direzione | Idea | Colore principale | Font |
| --- | --- | --- | --- |
| Circuito | Il tabellone è un circuito stampato e ogni mossa è un segnale lungo le piste. | verde LED | Chakra Petch e IBM Plex Sans |
| Sala giochi | Il gioco è un cabinato da sala giochi illuminato dalle insegne al neon. | rosa neon | Bungee e Rubik |
| Schermo | Il gioco vive dentro un telefono: ogni casella è un'app. | verde acqua | Sora e Nunito |

## Cosa hanno in comune

### Struttura delle schermate

In **Partita** i giocatori stanno in una fila in alto, ognuno con avatar, pedina e punti, e chi è di turno è evidenziato. Il centro del tabellone, oggi vuoto, mostra il dado e il turno (“Tocca a te”, “Hai fatto 4”). Il percorso della mossa è disegnato sulle caselle fino alla destinazione. In basso c'è un solo bottone con l'azione del momento, nei mockup “Spostati”. Il bottone verde “Modalità AR”, che oggi fa concorrenza all'azione principale, diventa un'icona nella barra in alto. Sono le risposte ai problemi della sezione 3 dell'audit: oggi dado e turno non si vedono e l'azione principale è una voce della barra in fondo.

In **Home** il riquadro iniziale raccoglie saluto, mascotte, Punti Internet e “Nuova Partita”. Seguono le app più usate e le ultime partite, con l'esito scritto e accompagnato da un'icona, non affidato solo al colore.

### Colori dei giocatori e forme delle pedine

I cinque colori restano viola, rosso, verde, giallo e blu, ma cambiano un po': ognuno ha una luminosità diversa, così si distinguono anche senza percepire la tinta. Ogni colore ha poi una forma, usata per la pedina 2D, per il segno sull'avatar e per la testa della pedina 3D. Questi colori valgono per tutte e tre le direzioni.

| Giocatore | Oggi (`PlayerColorUtils.kt`) | Proposta | Forma |
| --- | --- | --- | --- |
| Viola | `#6200EA` | `#6D00C0` | esagono |
| Rosso | `#D50000` | `#E50019` | triangolo |
| Verde | `#00C853` | `#00D865` | cerchio |
| Giallo | `#FFAB00` | `#FDD400` | rombo |
| Blu | `#2962FF` | `#008CDC` | quadrato |

La tabella seguente riporta, per ogni tipo di daltonismo simulato, la distanza tra i due colori più simili (ΔE: più è alta, meglio si distinguono).

| Simulazione | Oggi | Proposta |
| --- | --- | --- |
| Protanopia | 17 (verde e giallo) | 30 (verde e giallo) |
| Deuteranopia | 12 (viola e blu) | 28 (viola e blu) |
| Tritanopia | 23 (viola e blu) | 28 (blu e verde) |

Giallo e verde restano colori chiari e su fondo bianco hanno poco contrasto (1,4:1 e 1,9:1). Per questo ogni pedina ha un contorno nel colore del testo, scuro in tema chiaro e chiaro in tema scuro. I nuovi valori entrano in `PlayerColorUtils.kt` con i token (M1). I colori delle pedine 3D si aggiornano quando si rifanno i modelli (M5).

### Colori, contrasto e icone

Le palette sono costruite per toni Material 3. Ogni colore ha la luminosità esatta del suo tono, per cui le coppie di M3 mantengono il contrasto con qualunque tinta. Tutti e sei gli schemi (tre direzioni, tema chiaro e scuro) definiscono i 48 ruoli di `ColorScheme` e sono stati verificati: 26 coppie di testo almeno a 4,5:1 e 3 coppie di elementi grafici, fra cui i contorni, almeno a 3:1. Le tabelle più sotto riportano solo i ruoli principali; gli schemi completi sono in `DirectionColors.kt`.

Le icone vengono tutte da Material Icons, la libreria che l'app ha già (`material-icons-extended`). Ogni direzione usa una sola variante, così il tratto è coerente. Nei mockup le caselle social usano pittogrammi al posto dei loghi: la scelta è una delle domande in fondo.

### Font, movimento e accessibilità

- **Font.** Sono Google Fonts con licenza OFL, inclusi come file in `res/font`, senza nuove dipendenze. In produzione entra solo la coppia scelta. Oggi l'app include `ic_font.ttf` e `ic_font_bold.ttf`, per 258 KB. Le licenze dei font dei mockup sono in `Cyberopoli/app/src/debug/font-licenses/`.
- **Movimento.** Le API di animazione di Compose seguono la scala animazioni di sistema: con “Rimuovi animazioni” attivo vanno subito allo stato finale. Le useremo per tutto, anche per gli effetti continui, senza animazioni scritte a mano con `delay`. Material3 1.5.0 ha già i due schemi di movimento di M3, standard ed expressive (`MotionScheme`), che si passano a `MaterialTheme`. In M4 il comportamento va verificato con l'impostazione attiva.
- **Accessibilità.** Bottoni e voci toccabili sono alti almeno 48 dp e tutti i testi dei mockup esistono in italiano e in inglese.

## Circuito

*Il tabellone è un circuito stampato e ogni mossa è un segnale lungo le piste.*

![Circuito: Home e Partita, tema scuro e chiaro](direzioni/circuito-schermate.webp)

<p>
<img src="direzioni/circuito-stile.webp" width="300" alt="Circuito: foglio di stile con palette chiara e scura, testi, bottoni e pedine">
<img src="direzioni/circuito-3d.webp" width="520" alt="Circuito: bozza 3D, scheda verde scuro con piste di rame e pedine scure con testa colorata e anello luminoso">
</p>

È la direzione più vicina al tema “cyber”: il tabellone diventa una scheda elettronica e il verde LED continua il neon di oggi.

| Ruolo | Chiaro | Scuro |
| --- | --- | --- |
| primary | `#006D36` | `#36FC8C` |
| primaryContainer | `#5FFF9A` | `#004520` |
| secondary (rame) | `#8F4E00` | `#EF9E5B` |
| tertiary (ciano) | `#006971` | `#32E0EF` |
| surface | `#F1FBFF` | `#07151A` |
| onSurface | `#0F1E23` | `#D3E6ED` |
| error | `#BE0B14` | `#FFB4AA` |

- **Font.** Chakra Petch per titoli e bottoni, con lettere squadrate da display tecnico; IBM Plex Sans per i testi. Peso: 61 KB più 525 KB.
- **Forme.** Angoli tagliati su due vertici opposti, come le piazzole di un circuito: 8, 12, 18 e 24 dp.
- **Icone e mascotte.** Icone Material Sharp. La mascotte è in bicromia nei verdi della palette, con le piste di rame che le passano dietro.
- **Tabellone.** Una pista di rame unisce tutte le caselle e da ogni casella esce un piedino verso il bordo. La mossa accende la pista fino alla destinazione. Il dado è un chip con i punti fatti di LED.
- **Movimento.** Schema standard, preciso e quasi senza rimbalzi. Quando ti muovi, un impulso di luce corre lungo la pista dalla pedina alla destinazione. Quando tiri il dado, i LED si accendono uno alla volta.
- **3D.** Tabellone come scheda verde opaca, con piste di rame metallico e piazzole dorate. Le pedine hanno un corpo scuro, come un componente elettronico, la testa del colore del giocatore e un anello luminoso alla base.

Punti di forza: è l'idea più legata al tema e il tabellone a circuito è riconoscibile. La bicromia dà alla mascotte un'aria più grafica.

Rischi: il carattere della direzione sta soprattutto nel tema scuro, mentre il chiaro è più anonimo. È fredda e tecnica, meno da gioco. IBM Plex Sans pesa 525 KB: per alleggerirlo si può ridurre il file, ma la licenza riserva il nome “Plex” e la versione ridotta andrebbe rinominata. In AR le pedine scure su una scheda scura si leggono solo grazie all'anello luminoso.

## Sala giochi

*Il gioco è un cabinato da sala giochi illuminato dalle insegne al neon.*

![Sala giochi: Home e Partita, tema scuro e chiaro](direzioni/sala-giochi-schermate.webp)

<p>
<img src="direzioni/sala-giochi-stile.webp" width="300" alt="Sala giochi: foglio di stile con palette chiara e scura, testi, bottoni e pedine">
<img src="direzioni/sala-giochi-3d.webp" width="520" alt="Sala giochi: bozza 3D, caselle con cornici al neon, lampadine sul bordo e pedine di plastica lucida">
</p>

È la direzione più giocosa: il neon di oggi diventa quello delle insegne e il tabellone un cabinato.

| Ruolo | Chiaro | Scuro |
| --- | --- | --- |
| primary | `#B70070` | `#FF78B6` |
| primaryContainer | `#FFD8E7` | `#8C0055` |
| secondary (ciano) | `#006875` | `#4AE7FF` |
| tertiary (lime) | `#456800` | `#AEF82D` |
| surface | `#FBF8FF` | `#17101F` |
| onSurface | `#1F1928` | `#E8DFF4` |
| error | `#AE3200` | `#FFB59F` |

- **Font.** Bungee, un carattere da insegna, solo per il logotipo e per titoli brevi come “TOCCA A TE”. Rubik per tutto il resto. Peso: 22 KB più 165 KB.
- **Forme.** Molto arrotondate (10, 16, 22, 28 e 36 dp), bottoni a pillola e bordi spessi 2–3 dp.
- **Icone e mascotte.** Icone Material Filled. La mascotte resta a colori e diventa un adesivo con il bordo rosa; in tema scuro ha un alone neon.
- **Tabellone.** Lampadine lungo il bordo, come le insegne dei cabinati. Le caselle hanno uno zoccolo che le fa sembrare tasti. Il dado è un dado vero, bianco e inclinato. L'azione principale è un pulsante arcade con il suo zoccolo.
- **Movimento.** Schema expressive, con molle che rimbalzano un poco. Il dado rotola e atterra, il pulsante affonda nello zoccolo quando lo premi e le pedine avanzano a balzi, una casella alla volta. Le lampadine si rincorrono solo quando è il tuo turno.
- **3D.** Pedine di plastica lucida, con il corpo da pedina classica e la testa nella forma del giocatore. Caselle con cornici al neon e lampadine attorno al tabellone.

Punti di forza: sembra un gioco più delle altre due ed è adatta a una partita di gruppo. Porta avanti l'identità neon in entrambi i temi: in quello chiaro vivono le cornici colorate e il bottone rosa. La mascotte resta com'è, a colori.

Rischi: servono più componenti fatti su misura (pulsante arcade, caselle con zoccolo, adesivo), quindi più lavoro in M2. Rosa, ciano e lime insieme possono diventare rumorosi: lampadine e aloni vanno tenuti sul tabellone e nel riquadro della Home. Bungee esiste solo in maiuscolo e non regge testi lunghi. In AR i materiali lucidi e luminosi dipendono molto dalla stima della luce ambiente.

## Schermo

*Il gioco vive dentro un telefono: ogni casella è un'app.*

![Schermo: Home e Partita, tema scuro e chiaro](direzioni/schermo-schermate.webp)

<p>
<img src="direzioni/schermo-stile.webp" width="300" alt="Schermo: foglio di stile con palette chiara e scura, testi, bottoni e pedine">
<img src="direzioni/schermo-3d.webp" width="520" alt="Schermo: bozza 3D, tabellone bianco con caselle come icone di app e pedine arrotondate su basi bianche">
</p>

È la direzione più vicina al tema del gioco, il benessere digitale: le caselle sono le app su cui si passa il tempo.

| Ruolo | Chiaro | Scuro |
| --- | --- | --- |
| primary | `#006B5C` | `#43DDC3` |
| primaryContainer | `#67FADE` | `#005045` |
| secondary (viola) | `#5B44D5` | `#C0C1FF` |
| tertiary (lime) | `#456800` | `#97DA20` |
| surface | `#F6FAFF` | `#111417` |
| onSurface | `#191C20` | `#DEE3E8` |
| error | `#C0000D` | `#FFB4A9` |

- **Font.** Sora per i titoli e Nunito, che l'app usa già, per i testi. Peso: 82 KB più 121 KB.
- **Forme.** Arrotondate come in Material 3 (8, 12, 20, 28 e 32 dp), bottoni a pillola e caselle a squircle come le icone delle app.
- **Icone e mascotte.** Icone Material Rounded. La mascotte resta a colori e nella barra in alto diventa l'icona di un'app.
- **Tabellone.** Le caselle sono icone di app su una schermata home, lo sfondo è una sfumatura come un wallpaper e il percorso è una linea di punti. Il centro del tabellone è un widget con il dado.
- **Movimento.** Schema standard, come quello del telefono. Le pedine scorrono lungo i punti; una casella si apre nel dialog come si apre un'app, ingrandendosi dal suo posto.
- **3D.** Tabellone bianco con gli angoli arrotondati, come un telefono, e caselle opache come icone. Le pedine sono forme morbide appoggiate su una base bianca, come i badge delle notifiche.

Punti di forza: è la più vicina a Material 3, quindi richiede meno codice su misura ed è la più semplice da rendere accessibile. La metafora parla direttamente del tema del gioco. Nunito è già nell'app.

Rischi: è la meno neon delle tre e può sembrare un'app qualunque; dell'identità di oggi restano soprattutto le sfumature del tema scuro. Con le caselle a forma di app la questione dei loghi veri pesa più che nelle altre. In AR un tabellone bianco rischia di sembrare bruciato in una stanza molto illuminata.

## Confronto

| | Circuito | Sala giochi | Schermo |
| --- | --- | --- | --- |
| Legame con il tema | cyber, tecnologia | gioco, neon | benessere digitale, app |
| Continuità con il neon di oggi | buona, soprattutto in tema scuro | la più forte, in entrambi i temi | debole |
| Mascotte | bicromia | adesivo a colori | a colori e icona dell'app |
| Componenti su misura (M2) | medi: forme tagliate, dado chip | molti: pulsante arcade, zoccoli, adesivo | pochi |
| Modelli 3D (M5) | medi: rame e piazzole | medi: lampadine e materiali lucidi | semplici |
| Peso dei font | 586 KB | 188 KB | 203 KB |
| Rischio principale | fredda, tema chiaro anonimo | rumore visivo | poco riconoscibile |

## Note sui mockup

Questi punti valgono per qualunque direzione e si risolvono con le schermate (M3).

- Nella barra di navigazione con cinque voci “Impostazioni” non ci sta: in Sala giochi viene tagliata e nelle altre due tocca il bordo. Si può accorciare l'etichetta oppure mostrare il testo solo sulla voce selezionata.
- In Partita resta spazio vuoto sopra e sotto il tabellone. Può accogliere un tabellone più grande o l'ultimo evento della partita.
- Nei mockup alcune app condividono lo stesso pittogramma: Facebook, Instagram, Discord e Telegram hanno lo stesso, e Twitch usa quello di YouTube. Se si sceglie la strada dei pittogrammi, ogni app avrà il suo.
- Le bozze 3D servono a mostrare materiali e forme. Sono forme semplici montate in Blender; i modelli veri arrivano con M5.

## Decisioni da prendere

**1. Quale direzione?** Si può prendere una delle tre così com'è oppure combinarle, per esempio la palette di una con il tabellone di un'altra.

Il mio consiglio è Sala giochi: Cyberopoli è un gioco da tavolo da fare in gruppo, e questa è la direzione che più sembra un gioco e che meglio porta avanti il neon e la mascotte di oggi. Il suo rischio, il rumore visivo, si controlla con una regola: lampadine, aloni e zoccoli solo sul tabellone, sul dado, sul bottone principale e nel riquadro della Home, mentre liste, impostazioni e profilo usano i componenti Material 3 normali con i colori e i font della direzione.

**2. Loghi veri o pittogrammi per le caselle social?** Oggi il gioco usa i loghi veri (`ic_youtube`, `ic_tiktok` e gli altri in `GameTypeCell.kt`); i mockup usano pittogrammi.

- *Loghi veri:* si riconoscono subito. Però hanno colori propri e le linee guida dei marchi di solito non permettono di ricolorarli o di aggiungere effetti come l'alone neon, quindi non seguono né la palette né il tema chiaro e scuro. Lo stesso vale per le texture del tabellone 3D.
- *Pittogrammi:* seguono palette e temi, e ogni app avrebbe il suo (nota musicale per TikTok, play per YouTube, fumetto per WhatsApp, macchina fotografica per Instagram e così via). Il nome dell'app resta nel dialog della casella e nell'etichetta per i lettori di schermo.

Il mio consiglio sono i pittogrammi, con il nome dell'app sempre presente nel dialog.
