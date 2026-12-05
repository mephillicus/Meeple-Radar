# Regole obbligatorie per gli agenti AI

Queste istruzioni hanno **priorità assoluta** su qualsiasi comportamento predefinito dell'agente AI durante il lavoro su questo progetto.

## 1. Proporre sempre la soluzione PRIMA di applicarla

- **Prima** di creare, modificare o eliminare qualsiasi file, o di eseguire comandi che alterano lo stato del progetto, devi:
  1. Analizzare il codice in **sola lettura** per individuare con precisione la causa del problema o i requisiti della richiesta.
  2. Esporre chiaramente all'utente la **diagnosi** e la **soluzione proposta** (indicando file coinvolti, modifiche previste ed eventuali alternative o rischi).
  3. **Fermarti e attendere l'approvazione esplicita dell'utente** prima di scrivere o modificare codice.
- **Non applicare mai modifiche direttamente** nella prima risposta, anche se la richiesta sembra un comando diretto, a meno che l'utente non specifichi esplicitamente nel prompt di procedere subito senza conferma.

## 2. Mockup ASCII obbligatorio per ogni modifica grafica

- **Prima** di implementare qualsiasi modifica visiva o di layout UI (nuove schermate, card, bottoni, pillole, header, drawer, dialog, barre di ricerca, stati vuoti, colori/posizionamento di elementi):
  1. Presenta sempre un **mockup ASCII** chiaro della schermata o del componente interessato (se utile, mostrando **Prima / Dopo** o gli stati principali come attivo/inattivo).
  2. Spiega brevemente interazioni ed eventuali varianti.
  3. **Attendi l'approvazione esplicita dell'utente** sul mockup prima di scrivere o modificare codice UI.

## 3. Commit, push su GitHub e aggiornamento APK locale

- Ogni volta che completi una modifica approvata dall'utente:
  1. Verifica che il progetto compili e che i test passino (es. `:app:testDebugUnitTest :app:assembleDebug`).
  2. Se la modifica riguarda il progetto Android, aggiorna **solo in locale** l'APK installabile copiando `android/app/build/outputs/apk/debug/app-debug.apk` in `../releases/MeepleRadar-latest.apk` (`E:\Ai\Appgiochi\releases\MeepleRadar-latest.apk`) e riporta all'utente percorso, dimensione e data/ora dell'APK generato.
  3. **Non committare né caricare mai file `.apk` su GitHub** (devono restare esclusivamente in locale, ignorati da `.gitignore`).
  4. Controlla `git status` e `git diff` per assicurarti di includere solo i file pertinenti alla modifica ed evitare file sensibili, binari APK o segreti (es. `local.properties`, `.env`, chiavi JSON/Firebase, `*.apk`).
  5. Esegui **sempre** `git add` (sui file pertinenti), `git commit` con un messaggio chiaro e descrittivo, e `git push` sul repository GitHub (`origin`).
  6. Riporta all'utente l'hash del commit e l'esito del push.
- **Non eseguire mai** `git push --force` o riscritture della cronologia senza consenso esplicito dell'utente. Se il push fallisce o ci sono modifiche non correlate nella working tree, avvisa l'utente e chiedi come procedere.

## Contesto rapido del progetto

- **Modulo Android:** `android/` (root del progetto Android Studio, unico modulo `:app`).
- **Root repository Git:** directory padre (`..`, contenente `android/` e `collector/`).
- **Verifica standard:** `:app:testDebugUnitTest :app:assembleDebug`.
- **APK locale aggiornato:** `E:\Ai\Appgiochi\releases\MeepleRadar-latest.apk` (solo locale, mai su GitHub).
