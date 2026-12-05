# Meeple Radar — Piano di Aggiornamento Grafico (UI Refresh)

Piano modulare in **6 fasi** per modernizzare l'interfaccia Android di **Meeple Radar** in stile **boardgame moderno** (Dark Slate `#0F172A`/`#1E293B` + Viola `#A78BFA`/`#6D28D9` + Oro BGG `#FDE68A`/`#B45309` + Smeraldo `#34D399` + Arancio `#FB923C`), mantenendo **invariate icone principali e disposizione funzionale** degli elementi.

- **Stato corrente:** vedere [STATE.json](STATE.json)
- **Diario avanzamento:** vedere [LOG.md](LOG.md)
- **Regole operative:** vedere [android/AGENTS.md](../../android/AGENTS.md)

---

## Principi Guida
1. **Coerenza Boardgame:** estendere lo stile di `SyncSummaryDialog` ("carta da gioco" con bordo sfumato Oro/Viola, bagliore morbido dall'alto, divisori `── ✦ ──`, medaglione Meeple) e del loader d6 a tutta l'app.
2. **Stesse Icone e Disposizione:** nessuna rivoluzione del layout o sostituzione delle icone familiari delle tab (`Lista`, `Novità`, `Preordini`, `Preferiti`, `Miei`), delle azioni card (`♥`, `⊘`) o della griglia a 3 colonne di `ListingCard`.
3. **Tema Chiaro/Scuro Reale:** eliminare `isSystemInDarkTheme()` nei componenti UI usando token basati sul tema attivo dell'app (`AppThemeMode`).
4. **Fluidità:** shimmer al posto degli spinner grezzi, transizioni morbide su liste (`animateItem()`), feedback tattile al tocco e numeri tabellari (`tnum`) su prezzi e contatori.
5. **Esecuzione Incrementale:** ogni fase deve compilare, superare `:app:testDebugUnitTest :app:assembleDebug`, aggiornare l'APK locale `releases/MeepleRadar-latest.apk` ed essere committata e pushata separatamente previa conferma utente.

---

## Fasi di Attuazione

### Fase 0 — Fondamenta Design System Boardgame (`PHASE_0`)
- **Obiettivo:** centralizzare token cromatici/superfici boardgame, completare tipografia con numeri tabellari, creare primitive condivise e correggere il rilevamento Light/Dark mode.
- **File coinvolti:**
  - `android/app/src/main/java/com/meepleradar/ui/theme/BoardGameTokens.kt` *(nuovo)*
  - `android/app/src/main/java/com/meepleradar/ui/theme/Theme.kt`
  - `android/app/src/main/java/com/meepleradar/ui/theme/Type.kt`
  - `android/app/src/main/java/com/meepleradar/ui/components/BoardGamePrimitives.kt` *(nuovo)*
  - `android/app/src/main/java/com/meepleradar/ui/components/SyncUi.kt`
  - Fix `isSystemInDarkTheme()` in `ListingCard.kt`, `OfferPresentation.kt`, `DetailOffersSection.kt`, `AlertsAndSettingsSheet.kt`, `MyCollectionScreen.kt`
- **Criteri di completamento:**
  - `BoardGameColors` esposto via `CompositionLocal` in `MeepleRadarTheme`.
  - `BoardGameDialogShell`, `BoardGameCardFrame`, `BoardGameOrnamentDivider`, `BoardGameMedallion`, `ShimmerBox`, `AnimatedFavoriteIconButton` pronti e riusabili.
  - `SyncSummaryDialog` rifattorizzato su `BoardGameDialogShell` senza regressioni visive o funzionali.
  - Zero chiamate `isSystemInDarkTheme()` nei componenti UI (tranne `MainActivity` per `AppThemeMode.SYSTEM`).

### Fase 1 — Shell, Header, Barra di Ricerca, Sync Card & Bottom Dock (`PHASE_1`)
- **Obiettivo:** modernizzare la cornice fissa di navigazione e testata mantenendo le 5 icone e le posizioni attuali.
- **File coinvolti:**
  - `android/app/src/main/java/com/meepleradar/ui/components/StateViews.kt` (`ScreenHeader`, `CompactSearchBar`, pillole header)
  - `android/app/src/main/java/com/meepleradar/ui/components/SyncUi.kt` (`SyncProgressCard`)
  - `android/app/src/main/java/com/meepleradar/ui/nav/MeepleRadarNav.kt` (dock bottom bar, rimozione `blur(1.dp)`, badge animati, footer timestamp)
  - `IncomingScreen.kt`, `NewsScreen.kt`, `PreordersScreen.kt`, `FavoritesScreen.kt` (allineamento header)
- **Criteri di completamento:**
  - Header coerente con accento `✦ MEEPLE RADAR`, pillole animate e `CompactSearchBar` con focus glow.
  - Bottom dock con filetto superiore Oro/Viola, icona Preordini nitida e badge numerici animati.

### Fase 2 — Card Giochi, Copertine & Fluidità Liste (`PHASE_2`)
- **Obiettivo:** rendere le card e le liste di giochi più tattili, leggibili e fluide.
- **File coinvolti:**
  - `android/app/src/main/java/com/meepleradar/ui/components/GameCover.kt`
  - `android/app/src/main/java/com/meepleradar/ui/components/ListingCard.kt`
  - `IncomingScreen.kt`, `NewsScreen.kt`, `PreordersScreen.kt`, `FavoritesScreen.kt`
- **Criteri di completamento:**
  - `GameCover` con `ShimmerBox` e placeholder boardgame con sagoma `MeepleVector`.
  - `ListingCard` su `BoardGameCardFrame` con bordo sottile, cuore `AnimatedFavoriteIconButton`, fix contrasto badge `+Esp` e numeri tabellari.
  - `Modifier.animateItem()` attivo nelle `LazyColumn` principali.

### Fase 3 — Scheda Dettaglio Gioco (`PHASE_3`)
- **Obiettivo:** elevare la schermata dettaglio a scheda gioco coerente con il design system.
- **File coinvolti:**
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailScreen.kt`
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailHeaderSection.kt`
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailOffersSection.kt`
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailBggMetadataSection.kt`
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailBggAssociationSection.kt`
- **Criteri di completamento:**
  - Top bar con `AutoMirrored.Filled.ArrowBack` e pulsanti in pillole coerenti.
  - Hero Card con glow atmosferico, badge BGG vettoriale (no emoji `🆔`) e best price evidenziato.
  - Offerte, grafico storico e scheda BGG con `ShimmerBox`, divisori `── ✦ ──` e gerarchia visiva unificata.

### Fase 4 — Stati Vuoti/Errore, Dialog, Drawer & Fogli (`PHASE_4`)
- **Obiettivo:** eliminare tutti i dialog di sistema e uniformare pannelli laterali e bottom sheet.
- **File coinvolti:**
  - `android/app/src/main/java/com/meepleradar/ui/components/StateViews.kt` (`EmptyView`, `ErrorView`, `MarkAllSeenConfirmDialog`)
  - `android/app/src/main/java/com/meepleradar/ui/components/ListingFilterDrawer.kt`
  - `android/app/src/main/java/com/meepleradar/ui/alerts/AlertsAndSettingsSheet.kt`
  - `android/app/src/main/java/com/meepleradar/ui/components/IgnoredGamesSheet.kt`
- **Criteri di completamento:**
  - `EmptyView` ed `ErrorView` in card boardgame con medaglione e `── ✦ ──`.
  - `MarkAllSeenConfirmDialog` migrato a `BoardGameDialogShell`.
  - `IgnoredGamesSheet` con mini copertina `GameCover` e `animateItem()`; chip e controlli di drawer/sheet animati.

### Fase 5 — Collezione BGG (`Miei`) & Rifinitura Finale (`PHASE_5`)
- **Obiettivo:** allineare al 100% la sezione Collezione BGG e chiudere con un audit Light/Dark completo.
- **File coinvolti:**
  - `android/app/src/main/java/com/meepleradar/ui/mycollection/MyCollectionScreen.kt`
  - Eventuali ritocchi trasversali emersi dal controllo Light/Dark.
- **Criteri di completamento:**
  - Dialog logout/filtri migrati a `BoardGameDialogShell`.
  - Card collezione, espansioni e schermata setup BGG allineati a `BoardGameTokens` e `ShimmerBox`.
  - Verifica completa di Light mode, Dark mode, test unitari e build APK finale.
