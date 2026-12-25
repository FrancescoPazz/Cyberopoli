# Checklist di test manuale

Da ripetere su un dispositivo reale prima di ogni release. Copre ciò che i test automatici
(`./gradlew testDebugUnitTest`) non possono verificare: hardware, permessi di sistema, backend reale.

## Account
- [ ] Registrazione con email, conferma dal link `cyberopoli://auth/confirm`
- [ ] Login con email e con Google
- [ ] Accesso come ospite
- [ ] Password dimenticata: OTP via email e nuova password
- [ ] Cambio password dalle impostazioni (password uguali → successo, diverse → errore)
- [ ] Logout

## Lobby e partita (servono due telefoni)
- [ ] Creazione lobby con QR e ingresso dal secondo telefono (scansione e codice manuale)
- [ ] "Pronto" su entrambi e avvio partita
- [ ] Ogni giocatore ha lo stesso colore su entrambi i telefoni (legenda, pedine, AR)
- [ ] Turni alternati, dado, spostamento, passaggio dal via (+10 punti)
- [ ] Imprevisti generati dall'LLM (richiede permesso statistiche d'uso, `llm.url` in `local.properties` e server LLM attivo)
- [ ] Blocco di un giocatore: salta il turno successivo
- [ ] Fine partita al round 5, punteggi salvati nel profilo
- [ ] Uscita dalla lobby: l'altro giocatore diventa host
- [ ] Senza rete: nessun crash premendo "Pronto" o uscendo dalla lobby

## Permessi
- [ ] Fotocamera negata e poi concessa dalla schermata di scansione
- [ ] Accesso alle statistiche d'uso: richiesta, ritorno nell'app, punteggio iniziale calcolato

## Modalità AR (telefono compatibile ARCore)
- [ ] "Posiziona tabellone" su una superficie piana
- [ ] "Posiziona tabellone" di nuovo, mirando altrove: il tabellone si sposta lì; se lì non c'è una superficie, ricompaiono i puntini
- [ ] Le pedine si spostano a ogni mossa senza che il tabellone si muova
- [ ] Spostamento/rotazione/scala del tabellone con le dita, riquadro trasparente durante il movimento e pedine che seguono il tabellone
- [ ] Indietro in AR riporta al tabellone 2D; dal tabellone 2D chiede conferma prima di uscire dalla partita
- [ ] Uscita e rientro dalla modalità AR

## Grafica
- [ ] TalkBack: una partita si gioca tutta con i gesti; ogni cambio di turno viene annunciato e ogni casella dice il suo nome e chi c'è sopra
- [ ] Testo al 200%: partita, dialog e barra in basso si leggono senza parole tagliate
- [ ] "Rimuovi animazioni" attivo: dado e pedine arrivano subito allo stato finale, le lampadine stanno ferme
- [ ] Tema chiaro e scuro: la finestra di avvio segue il sistema, l'app segue la sua impostazione
- [ ] Icona: la testa della mascotte; con le icone a tema (Android 13) la sua sagoma
- [ ] AR di sera e di giorno: i neon restano accesi e le pedine hanno gli stessi colori della legenda
- [ ] AR: i puntini sulle superfici spariscono quando il tabellone è posato; allontanandosi, caselle e scritte non sfarfallano

## Impostazioni e sistema
- [ ] Cambio lingua: testo aggiornato subito e dopo il riavvio dell'app
- [ ] Tema chiaro/scuro/sistema
- [ ] Tablet o pieghevole: layout leggibile anche in orizzontale
- [ ] Barre di sistema visibili su ogni schermata: il gesto "indietro" funziona al primo colpo, e orologio e batteria si leggono anche con il tema dell'app diverso da quello del telefono
- [ ] Tastiera aperta in registrazione, profilo e scansione: il campo attivo si vede e si scorre fino al pulsante
- [ ] Gesto "indietro" predittivo su Android 16
- [ ] Cronologia partite: date nell'ora locale, ordine dalla più recente
