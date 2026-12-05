# Meeple Radar — UI Refresh Execution Log

Diario cronologico delle fasi implementate per il restyling boardgame di Meeple Radar.

---

## 2026-12-05 — Inizializzazione Piano (`PLAN.md`, `STATE.json`, `LOG.md`)
- Approvati dall'utente il piano in 6 fasi e i mockup renderizzati (`ui-refresh-mockup.png`).
- Creati i file di tracciamento multi-sessione sotto `docs/ui-refresh/`.
- Avviata esecuzione **Fase 0 — Fondamenta Design System Boardgame**.

## 2026-12-05 — Completata Fase 0: Fondamenta Design System Boardgame (`PHASE_0`, commit `19b48bf`)
- **Nuovi file:**
  - `android/app/src/main/java/com/meepleradar/ui/theme/BoardGameTokens.kt`: introdotto `BoardGameColors` + `LocalBoardGameColors` + `MaterialTheme.boardGameColors` (Light/Dark calcolati sul tema effettivo dell'app, inclusi accenti Oro/Viola, superfici card gradient, badge price drop/espansione/ristampa e colori shimmer).
  - `android/app/src/main/java/com/meepleradar/ui/components/BoardGamePrimitives.kt`: create primitive condivise `BoardGameDialogShell`, `BoardGameDialogSurface`, `BoardGameMedallion`, `BoardGameOrnamentDivider`, `BoardGameCardFrame`, `ShimmerBox`, `AnimatedFavoriteIconButton`.
- **File aggiornati:**
  - `Theme.kt`, `Type.kt`, `SyncUi.kt`, `ListingCard.kt`, `OfferPresentation.kt`, `DetailOffersSection.kt`, `AlertsAndSettingsSheet.kt`, `MyCollectionScreen.kt`.
- **Verifica:** `:app:testDebugUnitTest :app:assembleDebug` superato (`199 passed, 0 skipped, 0 failed`).

## 2026-12-05 — Completata Fase 1: Shell, Header, Barra di Ricerca, Sync Card & Bottom Dock (`PHASE_1`, commit `a3d003d`)
- **File aggiornati:**
  - `android/app/src/main/java/com/meepleradar/ui/components/StateViews.kt`: restyling `ScreenHeader` (accento `✦ MEEPLE RADAR`, `countBadge` opzionale con `HeaderCountPill` e numeri `tnum`), `HeaderActionCapsule` unificato, `CompactSearchBar` con icona lente iniziale, bordo/elevazione animati al focus e bottone cancella animato, `EnglishFilterPill`/`UnseenFilterPill`/`MarkAllSeenButton` con `animateColorAsState`.
  - `android/app/src/main/java/com/meepleradar/ui/components/SyncUi.kt`: `SyncProgressCard` in stile boardgame (bordo gradiente Viola/Oro, barra avanzamento fluida animata, badge percentuale `tnum`).
  - `android/app/src/main/java/com/meepleradar/ui/nav/MeepleRadarNav.kt`: Bottom Dock con filetto superiore Oro/Viola, rimozione `.blur(1.dp)` dal meeple *Preordini* per resa nitida, `AnimatedContent` sui badge numerici e pillola timestamp integrata.
  - `IncomingScreen.kt`, `NewsScreen.kt`, `PreordersScreen.kt`, `FavoritesScreen.kt`: allineamento header a `HeaderCountPill`, `HeaderActionCapsule` e transizioni animate sulle pillole.
- **Verifica:** `:app:testDebugUnitTest :app:assembleDebug` superato (`199 passed, 0 skipped, 0 failed`).

## 2026-12-05 — Completata Fase 2: Card Giochi, Copertine & Fluidità Liste (`PHASE_2`, commit `22ab16c`)
- **File aggiornati:**
  - `android/app/src/main/java/com/meepleradar/ui/components/GameCover.kt`: sostituito lo spinner di caricamento con `ShimmerBox`, placeholder boardgame con gradiente e sagoma `MeepleVector` proporzionata, `Crossfade` morbido e cornice opzionale Light/Dark coerente.
  - `android/app/src/main/java/com/meepleradar/ui/components/ListingCard.kt`: migrata a `BoardGameCardFrame` (bordo sottile, glow Smeraldo su cali prezzo o Oro su novità non viste, feedback al tocco), cuore animato con `AnimatedFavoriteIconButton`, fix contrasto badge espansione `+` tramite `expansionBadgeContainer`/`expansionBadgeContent`, e `.tabularNumbers()` su prezzi, sconti, voti e contatore store.
  - `IncomingScreen.kt`, `NewsScreen.kt`, `PreordersScreen.kt`, `FavoritesScreen.kt`: aggiunto `Modifier.animateItem()` nelle `LazyColumn`.
  - `BoardGamePrimitives.kt`, `Type.kt`: rimossi i `@Suppress("unused")` dalle primitive ora attive.
- **Verifica:** `:app:testDebugUnitTest` (`199 passed, 0 skipped, 0 failed`) e `:app:assembleDebug` superati.

## 2026-12-05 — Completata Fase 3: Scheda Dettaglio Gioco (`PHASE_3`, commit `64ac7f5`)
- **File aggiornati:**
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailScreen.kt`: top bar con `AutoMirrored.Filled.ArrowBack` in medaglione circolare, sottotitolo `✦ SCHEDA GIOCO`, `HeaderActionCapsule` con `AnimatedFavoriteIconButton` + `Close`, intestazione sezione offerte con `BoardGameOrnamentDivider` + `HeaderCountPill` e `ShimmerBox` per aggiornamento stats BGG.
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailHeaderSection.kt`: Hero Card su `BoardGameCardFrame` con `heroGlowPrimary`, `GameCover` incorniciata, badge vettoriale `BGG #id ↗` al posto dell'emoji `🆔`, riepilogo `MIGLIOR PREZZO ATTUALE` tabellare, e card DB su `BoardGameCardFrame`.
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailOffersSection.kt`: `OfferRow` su `BoardGameCardFrame` (bordo/glow Smeraldo su miglior prezzo, prezzi/percentuali `.tabularNumbers()`), `ExternalPriceCompareCard` e `PriceHistoryCard` su `BoardGameCardFrame` con `BoardGameOrnamentDivider`, e `ShimmerBox` al posto degli spinner in caricamento store esterni, grafico Keepa e form manuale.
  - `android/app/src/main/java/com/meepleradar/ui/detail/DetailBggMetadataSection.kt` & `DetailBggAssociationSection.kt`: card su `BoardGameCardFrame`, `animateContentSize()` su descrizione/espansioni, griglia `SpecQuickGrid` incorniciata con numeri `tnum`, `ShimmerBox` su caricamento dettagli BGG/serie/candidati e barra di ricerca BGG allineata.
- **Verifica:** `:app:testDebugUnitTest` (`199 passed, 0 skipped, 0 failed`) e `:app:assembleDebug` superati.

## 2026-12-05 — Completata Fase 4: Stati Vuoti/Errore, Dialog, Drawer & Fogli (`PHASE_4`, commit `55d1351`)
- **File aggiornati:**
  - `android/app/src/main/java/com/meepleradar/ui/components/StateViews.kt`: `ErrorView` ed `EmptyView` migrati su `BoardGameCardFrame` + `BoardGameMedallion` + `BoardGameOrnamentDivider`; `MarkAllSeenConfirmDialog` migrato da `AlertDialog` di sistema a `BoardGameDialogShell` (`EyeVector` + animazioni apertura/chiusura); `CompactTogglePill` con `animateColorAsState`.
  - `android/app/src/main/java/com/meepleradar/ui/components/ListingFilterDrawer.kt`: intestazione drawer con accento `✦ MEEPLE RADAR`, `BoardGameOrnamentDivider` e contatori `tnum`.
  - `android/app/src/main/java/com/meepleradar/ui/alerts/AlertsAndSettingsSheet.kt`: `SheetTabButton` animati con `animateColorAsState`, `AlertRowCard` e `SettingsGroupCard` su `BoardGameCardFrame`, skeleton `ShimmerBox` su caricamento avvisi, `animateItem()` in lista avvisi e numeri `tnum`.
  - `android/app/src/main/java/com/meepleradar/ui/components/IgnoredGamesSheet.kt`, `IncomingScreen.kt`, `FavoritesScreen.kt`: testata con `HeaderCountPill` + `BoardGameOrnamentDivider`, righe `IgnoredGameRow` su `BoardGameCardFrame` con mini `GameCover`, `animateItem()`, stato vuoto con `BoardGameMedallion`.
- **Verifica:** `:app:testDebugUnitTest` (`199 passed, 0 skipped, 0 failed`) e `:app:assembleDebug` superati.

## 2026-12-05 — Completata Fase 5: Collezione BGG (`Miei`) & Rifinitura Finale (`PHASE_5`)
- **File aggiornati:**
  - `android/app/src/main/java/com/meepleradar/ui/mycollection/MyCollectionScreen.kt`: `ScreenHeader` con `countBadge` e `HeaderActionCapsule` unificato, `SetupContent` in card boardgame con `BoardGameMedallion` e `BoardGameOrnamentDivider`, `BggCollectionCard` su `BoardGameCardFrame` + `GameCover` incorniciata, `ExpansionDotFilterPill`/`ExpansionPill` animati e tabellari, pannello espansioni con `AnimatedVisibility` + skeleton `ShimmerBox` e `ExpansionListColumn` bordata, `CollectionFooter` con indicatore shimmer, e migrazione di `CollectionFilterDialog` + `BggLogoutConfirmDialog` su `BoardGameDialogShell`.
- **Audit finale Light/Dark & Dialog:** verificata assenza totale di `isSystemInDarkTheme()` (eccetto `MainActivity` per `AppThemeMode.SYSTEM`) e di `AlertDialog` di sistema in tutto `com.meepleradar.ui`.
- **Verifica:** `:app:testDebugUnitTest` (`199 passed, 0 skipped, 0 failed`) e `:app:assembleDebug` superati (`app-debug.apk`: `24.393.249` byte).
- **Piano completato:** tutte le 6 fasi (`PHASE_0` → `PHASE_5`) completate con successo.
