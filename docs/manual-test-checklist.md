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
- [ ] Imprevisti generati dall'LLM (richiede permesso statistiche d'uso e server LLM attivo)
- [ ] Blocco di un giocatore: salta il turno successivo
- [ ] Fine partita al round 5, punteggi salvati nel profilo
- [ ] Uscita dalla lobby: l'altro giocatore diventa host
- [ ] Senza rete: nessun crash premendo "Pronto" o uscendo dalla lobby

## Permessi
- [ ] Fotocamera negata e poi concessa dalla schermata di scansione
- [ ] Accesso alle statistiche d'uso: richiesta, ritorno nell'app, punteggio iniziale calcolato

## Modalità AR (telefono compatibile ARCore)
- [ ] "Posiziona tabellone" su una superficie piana
- [ ] Le pedine si spostano a ogni mossa senza che il tabellone si muova
- [ ] Spostamento/rotazione/scala del tabellone con le dita, riquadro bianco durante il movimento
- [ ] Uscita e rientro dalla modalità AR

## Impostazioni e sistema
- [ ] Cambio lingua: testo aggiornato subito e dopo il riavvio dell'app
- [ ] Tema chiaro/scuro/sistema
- [ ] Tablet o pieghevole: layout leggibile anche in orizzontale
- [ ] Gesto "indietro" predittivo su Android 16
- [ ] Cronologia partite: date nell'ora locale, ordine dalla più recente
