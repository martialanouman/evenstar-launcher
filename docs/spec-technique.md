# Evenstar Launcher : spécification technique v1

> Version : 2026-12-20. Source : la spec revue après challenge ([Claude Doc](https://claude.ai/artifact/YL1xDJ3eYMNPhB31pZyEaq)) et le prototype ([maquettes](https://claude.ai/artifact/JTFy7yYbDWrNE1qRwLteJR)).
> Ce document est la référence pour le code. Le plan de réalisation est dans [plan-implementation.md](plan-implementation.md).

## 1. Objet

Evenstar est un launcher Android personnel, écrit en Kotlin et Jetpack Compose. Toutes les données restent sur l'appareil. Il n'est pas publié sur le Play Store : on peut cibler un Android récent et utiliser des API que Google restreint en publication (`USE_EXACT_ALARM`, service d'accessibilité).

Téléphone cible : Samsung Galaxy S24 Ultra (One UI 7 ou plus, Android 15 ou plus).

### 1.1 Périmètre v1 (confirmé)

- **Accueil** : heure, agenda, favoris triés et dimensionnés selon l'usage, dock adaptatif.
- **Tiroir A-Z** avec rampe de lettres et récents.
- **Recherche façon Raycast** : apps, calcul, unités, euro/FCFA, mots-clés, web, contacts et réglages système en opt-in, historique désactivable.
- **Notifications** (opt-in) : aperçus, résumé de 18:00, réponse rapide.
- **Pause consciente** : respiration, intention, durée, rappel de fin, compteurs, et **« Pause partout »** via un `AccessibilityService` (opt-in).
- **Profils de favoris**, **raccourcis d'app** dans l'appui long, **sauvegarde et import**, **mots-clés** de recherche.
- **Thème** clair/sombre, accent, fonds, taille du texte, **premier lancement**.

### 1.2 Reporté après la v1

Verrouillage par double-tap, mode concentration, taux de change hors FCFA (qui ajouterait la permission `INTERNET` derrière un opt-in).

## 2. Principes d'architecture

### 2.1 Clean Architecture et règle de dépendance

Le code est organisé en cercles. Les dépendances ne pointent que vers l'intérieur :

```
 ┌──────────────────────────────────────────────────────────────┐
 │  Frameworks & pilotes : Android, Compose, Room, DataStore     │
 │  ┌────────────────────────────────────────────────────────┐  │
 │  │  Adaptateurs : ViewModels (entrants),                   │  │
 │  │  Room/DataStore/LauncherApps/... (sortants)              │  │
 │  │  ┌──────────────────────────────────────────────────┐  │  │
 │  │  │  Cas d'usage (application)                        │  │  │
 │  │  │  ┌────────────────────────────────────────────┐  │  │  │
 │  │  │  │  Entités et règles métier (domaine)          │  │  │  │
 │  │  │  └────────────────────────────────────────────┘  │  │  │
 │  │  └──────────────────────────────────────────────────┘  │  │
 │  └────────────────────────────────────────────────────────┘  │
 └──────────────────────────────────────────────────────────────┘
```

- Le **domaine** (entités, règles, cas d'usage, ports) est du Kotlin pur. Il ne connaît ni Android, ni Room, ni Compose.
- Les **ports** sont des interfaces déclarées par le domaine, dans son vocabulaire (`AppCatalog`, `LaunchEventStore`, `Clock`…).
- Les **adaptateurs** implémentent ces ports avec les API Android (`LauncherApps`, Room, DataStore, `NotificationListenerService`…).
- Les **ViewModels** sont des adaptateurs entrants : ils traduisent les gestes en appels de cas d'usage et les résultats en état d'écran.

### 2.2 Inversion des dépendances (DIP)

Un cas d'usage reçoit ses ports par son constructeur. Il ne crée jamais un adaptateur. Le seul endroit qui connaît les classes concrètes est la **racine de composition** `AppContainer`, créée une fois dans `EvenstarApplication`. Pas de framework d'injection (Hilt, Koin) : une vingtaine d'objets à relier, un constructeur suffit.

```kotlin
class AppContainer(context: Context) {
    val clock: Clock = SystemClock()
    private val db = EvenstarDatabase.build(context)
    val launchEvents: LaunchEventStore = RoomLaunchEventStore(db.launchEventDao())
    val appCatalog: AppCatalog = LauncherAppsCatalog(context, appScope)
    // ...
    val computeHome = ComputeHomeLayout(/* règles pures */)
    val launchApp = LaunchApp(appCatalog, appLauncher, launchEvents, pauseGate, clock)
}
```

Les ViewModels reçoivent leurs cas d'usage via une `ViewModelProvider.Factory` écrite à la main (`viewModelFactory { initializer { ... } }`).

### 2.3 Ports et adaptateurs : où c'est pertinent

On crée un port **quand le domaine a besoin de quelque chose d'extérieur** : système Android, stockage, horloge, temps qui passe. On n'en crée pas pour du code qui reste interne au domaine (l'analyseur de calcul, la table d'unités, le tri des favoris sont des classes du domaine, appelées directement).

Règle pratique : si un test du domaine aurait besoin de Robolectric ou d'un émulateur, il manque un port.

### 2.4 TDD

Tout comportement du domaine et des adaptateurs naît d'un test qui échoue (rouge → vert → refactor). Concrètement :

1. On écrit le test du cas d'usage avec des **fakes** des ports (en mémoire, dans les `testFixtures` du module domaine).
2. On implémente le cas d'usage.
3. Pour chaque port qui a un adaptateur réel, un **test de contrat** abstrait (`XxxContract`) est exécuté deux fois : contre le fake (JVM) et contre l'adaptateur réel (Robolectric). Ça garantit que le fake se comporte comme la vraie implémentation.
4. L'écran est testé en dernier : test du ViewModel avec Turbine, puis Compose UI Test pour les parcours clés et captures Roborazzi.

Les parties qu'aucun test automatique ne couvre (rôle d'accueil, réponse rapide WhatsApp, service d'accessibilité sous One UI) ont une **checklist manuelle** dans chaque PR.

## 3. Outils et bibliothèques

| Outil | Version | Remarque |
|---|---|---|
| Kotlin | 2.4.21 (2.5.x quand KSP le suit) | Room passe par KSP, qui suit exactement la version de Kotlin. |
| Android Gradle Plugin | 9.5.x, Gradle 9.6, JDK 21 | Robolectric exige Java 21 pour tester l'API 37. |
| compileSdk / targetSdk | 37 | |
| minSdk | 35 (Android 15) | Premier Android qui fournit les API Java 21 utilisées à la compilation. |
| Catalogue de versions | `gradle/libs.versions.toml` | Toutes les versions au même endroit. |

**Bibliothèques de l'app** (aucune bibliothèque tierce à l'exécution) : Compose BOM 2026.08.00 (Compose 1.12, Material 3 1.4), Lifecycle + ViewModel Compose, Room (KSP), DataStore Preferences, kotlinx.serialization (JSON), kotlinx.coroutines, Core SplashScreen. Les versions de Room, KSP, DataStore et Lifecycle sont prises sur les pages de version AndroidX au moment du PR 1.

**Tests et qualité** : JUnit 4, kotlinx-coroutines-test, Turbine, Robolectric, Compose UI Test, Roborazzi, ktlint (plugin Gradle), Android Lint, GitHub Actions.

**Écartés** : Hilt/Koin (racine de composition manuelle), Navigation Compose (un état « surcouche ouverte » + `BackHandler`), Coil/Glide (icônes système, `LruCache`), exp4j (analyseur maison d'environ 150 lignes), Retrofit/Ktor (aucun appel réseau), Firebase et tout analytics, WorkManager (aucune tâche planifiée nécessaire), Baseline Profile (v1).

## 4. Structure du projet

### 4.1 Modules

La spec d'origine prévoyait un seul module. Pour que la règle de dépendance soit **vérifiée par le compilateur** et pas seulement par discipline, on sépare le domaine dans un module Kotlin pur. C'est le seul découpage : deux modules, pas plus.

| Module | Plugin | Dépend de | Contenu |
|---|---|---|---|
| `:domain` | `kotlin("jvm")` + `java-test-fixtures` | kotlinx-coroutines-core uniquement | Entités, règles, cas d'usage, ports. `testFixtures` : fakes des ports, contrats de test. |
| `:app` | `com.android.application` | `:domain` | Adaptateurs (système, Room, DataStore, fichiers), ViewModels, écrans Compose, `AppContainer`, services Android. |

Un import `android.*` dans `:domain` ne compile pas : c'est le garde-fou.

### 4.2 Arborescence

```
evenstar-launcher/
├── .github/workflows/ci.yml
├── gradle/libs.versions.toml
├── settings.gradle.kts
├── docs/
├── domain/src/
│   ├── main/kotlin/app/evenstar/domain/
│   │   ├── common/          Clock, AppKey, Result, constantes (EvenstarRules)
│   │   ├── apps/            InstalledApp, AppCatalog, AppLauncher, ports d'apps
│   │   ├── usage/           LaunchEvent, LaunchEventStore, UsageScores
│   │   ├── favorites/       Favorite, FavoriteStore, cas d'usage favoris
│   │   ├── home/            HomeLayout, ComputeHomeLayout (capacité, tri, taille, dock)
│   │   ├── drawer/          DrawerSections (groupement A-Z, récents)
│   │   ├── search/          SearchProvider, SearchResult, Calculator, UnitConverter, providers…
│   │   ├── pause/           PauseRule, PauseEvent, PauseDelayPolicy, PauseGate…
│   │   ├── notifications/   NotificationItem, UrgencyClassifier, SummaryPolicy…
│   │   ├── profiles/        FavoriteProfile, ActiveProfileResolver…
│   │   ├── backup/          BackupSnapshot, ImportPlan…
│   │   ├── settings/        Settings, SettingsStore
│   │   └── safety/          CrashLoopDetector
│   ├── test/kotlin/…        tests unitaires purs
│   └── testFixtures/kotlin/… FakeClock, InMemory*Store, *Contract
└── app/src/
    ├── main/kotlin/app/evenstar/launcher/
    │   ├── EvenstarApplication.kt, MainActivity.kt
    │   ├── di/AppContainer.kt
    │   ├── adapter/
    │   │   ├── system/       LauncherAppsCatalog, LauncherAppsLauncher, RoleManagerHomeRole…
    │   │   ├── persistence/  room/ (EvenstarDatabase, DAO, Room*Store), datastore/
    │   │   ├── backup/       BackupJsonCodec, SafBackupFile
    │   │   ├── notifications/ EvenstarNotificationListener, NotificationFeedAdapter
    │   │   └── pause/        AlarmPauseReminder, PauseAccessibilityService
    │   └── ui/
    │       ├── theme/        EvenstarTheme, tokens (EvenstarDimens)
    │       ├── home/ drawer/ search/ pause/ notifications/ profiles/ backup/ settings/ onboarding/ safety/
    │       └── common/       composants partagés
    ├── test/…                ViewModels (Turbine), adaptateurs (Robolectric), captures (Roborazzi)
    └── androidTest/…         (vide en v1 : la CI n'a pas d'émulateur)
```

Paquet racine : `app.evenstar`. `applicationId` : `app.evenstar.launcher`.

## 5. Domaine

### 5.1 Entités et valeurs

| Type | Définition |
|---|---|
| `AppKey` | `data class AppKey(val packageName: String, val activityName: String, val profile: UserProfileKind)` |
| `UserProfileKind` | `enum class UserProfileKind { PERSONAL, WORK }` (jamais l'identifiant Android du profil, qui change d'un téléphone à l'autre) |
| `InstalledApp` | `data class InstalledApp(val key: AppKey, val label: String)` |
| `LaunchOrigin` | `enum class LaunchOrigin { FAVORITE, DOCK, DRAWER, SEARCH, NOTIFICATION, SHORTCUT }` |
| `LaunchEvent` | `data class LaunchEvent(val key: AppKey, val at: Instant)` |
| `UsageScores` | `@JvmInline value class UsageScores(val byApp: Map<AppKey, Int>)` + `operator fun get(key): Int` (0 si absent) |
| `Favorite` | `data class Favorite(val key: AppKey, val profileId: Long, val addedAt: Instant)` |
| `HomeLayout` | `data class HomeLayout(val favorites: List<SizedFavorite>, val hiddenFavoriteCount: Int, val dock: List<InstalledApp>?)` |
| `SizedFavorite` | `data class SizedFavorite(val app: InstalledApp, val score: Int, val textSizeSp: Float)` |
| `PauseRule`, `PauseEvent`, `PauseOutcome` | `PauseEvent(key, at, outcome: PauseOutcome { GAVE_UP, OPENED }, intention: String?, durationMinutes: Int?)` |
| `FavoriteProfile` | `data class FavoriteProfile(val id: Long, val name: String, val days: Set<DayOfWeek>, val start: LocalTime, val end: LocalTime, val enabled: Boolean)` |
| `SearchResult` | `sealed interface SearchResult { val score: Int; val section: SearchSection }` avec `AppResult`, `CalcResult`, `ConversionResult`, `KeywordResult`, `ContactResult`, `SystemSettingResult`, `HistoryResult`, `WebResult` |
| `NotificationItem` | `data class NotificationItem(val key: String, val app: AppKey, val title: String, val text: String, val postedAt: Instant, val category: String?, val isConversation: Boolean, val importanceHigh: Boolean, val canReply: Boolean)` |

`Instant`, `LocalTime`, `DayOfWeek` viennent de `java.time` (disponible en Kotlin JVM et sur Android 15+).

### 5.2 Règles chiffrées

Toutes les constantes vivent dans un seul objet, `app.evenstar.domain.common.EvenstarRules`, pour être ajustées après les essais sur le S24 Ultra.

| Constante | Valeur |
|---|---|
| `USAGE_WINDOW` | 30 jours |
| `FAVORITES_MIN` / `FAVORITES_MAX` | 5 / 10 |
| `FAVORITE_ROW_HEIGHT_DP` | 48 (multiplié par l'échelle du texte) |
| `FAVORITE_TEXT_MIN_SP` / `MAX_SP` | 20 / 40 |
| `DOCK_MIN_FAVORITES` | 6 (dock affiché seulement s'il reste au moins 6 favoris) |
| `DOCK_SIZE` | 4 |
| `RECENTS_COUNT` | 5 |
| `UNDO_WINDOW` | 5 s |
| `PAUSE_STEP` / `PAUSE_MAX` | +2 s par ouverture du jour / 30 s |
| `BREATH_IN` / `BREATH_OUT` | 4 s / 4 s |
| `PAUSE_DURATIONS_MIN` | 5, 10, 20 |
| `EUR_TO_XOF` | 655.957 |
| `SEARCH_DEBOUNCE` | 30 ms |
| `SUMMARY_DEFAULT_TIME` | 18:00 |
| `CRASH_LOOP_COUNT` / `WINDOW` | 2 plantages / 60 s |
| `LIVING_WALLPAPER_TICK` | 15 min |

### 5.3 Ports (sortants)

| Port | Signature principale | Adaptateur |
|---|---|---|
| `Clock` | `fun now(): Instant`, `fun zone(): ZoneId` | `SystemClock` |
| `AppCatalog` | `val apps: StateFlow<List<InstalledApp>>` | `LauncherAppsCatalog` (`LauncherApps.getActivityList` + `Callback`) |
| `AppLauncher` | `fun launch(key: AppKey, origin: LaunchOrigin)` | `LauncherAppsLauncher` (`startMainActivity`, clip reveal) |
| `AppShortcuts` | `suspend fun shortcutsFor(key: AppKey): List<AppShortcut>`, `fun start(shortcut: AppShortcut)` | `LauncherAppsShortcuts` (`getShortcuts`) |
| `AppUninstaller` | `fun requestUninstall(key: AppKey)` | `IntentUninstaller` (`ACTION_DELETE`) |
| `HomeRole` | `fun isDefaultHome(): Boolean`, `fun hasShortcutHostPermission(): Boolean` | `RoleManagerHomeRole` |
| `LaunchEventStore` | `suspend fun record(e: LaunchEvent)`, `fun scoresSince(since: Instant): Flow<UsageScores>`, `fun recent(limit: Int): Flow<List<AppKey>>`, `suspend fun purgeBefore(t: Instant)`, `suspend fun deleteFor(pkg: String)` | `RoomLaunchEventStore` |
| `FavoriteStore` | `fun favorites(profileId: Long): Flow<List<Favorite>>`, `suspend fun add(...)`, `suspend fun remove(...)`, `suspend fun removePackage(pkg)` | `RoomFavoriteStore` |
| `ProfileStore` | CRUD `FavoriteProfile` + `fun profiles(): Flow<List<FavoriteProfile>>` | `RoomProfileStore` |
| `SettingsStore` | `val settings: Flow<Settings>`, `suspend fun update(transform: (Settings) -> Settings)` | `DataStoreSettingsStore` |
| `PauseRuleStore` / `PauseEventStore` | règles par app ; `record`, `eventsSince(t)` | Room |
| `PauseReminderScheduler` | `fun schedule(key: AppKey, at: Instant)`, `fun cancel(key)` | `AlarmPauseReminder` (`AlarmManager.setExact…`) |
| `ForegroundAppEvents` | `val foregroundApps: Flow<AppKey>` (paquet uniquement) | `PauseAccessibilityService` |
| `PauseOverlayLauncher` | `fun showPauseFor(key: AppKey)` | ouvre `MainActivity` en mode pause |
| `KeywordStore` / `SearchHistoryStore` | CRUD / `record`, `recent`, `clear` | Room |
| `ContactsSource` | `suspend fun loadAll(): List<Contact>` | `ContactsContractSource` |
| `SystemSettingsCatalog` | `fun entries(): List<SystemSettingEntry>` (≈ 40 écrans, mots-clés français) | `AndroidSettingsCatalog` |
| `ExternalActions` | `webSearch(q)`, `openUrl(u)`, `dial(n)`, `sms(n)`, `openSystemSetting(id)`, `openDigitalWellbeing()` | `IntentExternalActions` |
| `NotificationFeed` | `val items: StateFlow<List<NotificationItem>>`, `val connected: StateFlow<Boolean>` | `EvenstarNotificationListener` |
| `NotificationActions` | `fun reply(key, text): Boolean`, `fun dismiss(key)`, `fun open(key)` | idem |
| `CalendarSource` | `fun permission(): PermissionStatus`, `suspend fun events(from: Instant, within: Duration): List<CalendarEvent>` (le choix du prochain revient au cas d'usage `NextEvent`) | `CalendarContractSource` |
| `PermissionStatus` | `fun isGranted(p: EvenstarPermission): Boolean` | `AndroidPermissionStatus` |
| `BackupFile` | `suspend fun write(uri: String, content: String)`, `suspend fun read(uri: String): String` | `SafBackupFile` (Storage Access Framework) |
| `BackupCodec` | `fun encode(s: BackupSnapshot): String`, `fun decode(json: String): DecodeResult` | `BackupJsonCodec` (`org.json` d'Android : aucune bibliothèque en plus) |
| `BackupWriter` | `suspend fun replaceAll(s: BackupSnapshot)` | `RoomBackupWriter` (une transaction Room, puis les réglages DataStore) |
| `CrashLog` | `fun crashes(): List<Instant>`, `fun append(t: Instant)`, `fun clear()` | `SharedPrefsCrashLog` (écrit de façon synchrone depuis le handler de plantage, donc pas DataStore) |

### 5.4 Cas d'usage et règles (entrants)

Chaque cas d'usage est une classe avec une méthode `operator fun invoke(...)`, ce qui garde une seule responsabilité par classe.

| Cas d'usage / règle | Rôle |
|---|---|
| `ComputeFavoriteCapacity(availableHeightDp: Float, fontScale: Float): Int` | `floor(h / (48 × fontScale))` borné à [5, 10] |
| `SortAndSizeFavorites(apps, scores): List<SizedFavorite>` | score croissant de haut en bas, taille `20 + 20 × score / maxScore` ; égalité départagée par libellé (Collator français) ; tous à 20 sp si `maxScore == 0` |
| `ComputeHomeLayout(...)` | assemble capacité, favoris visibles/masqués, dock (si ≥ 6 favoris visibles) |
| `ObserveHomeLayout` | combine `AppCatalog`, `FavoriteStore`, `LaunchEventStore.scoresSince(now − 30 j)`, profil actif, réglages |
| `LaunchApp(key, origin)` | passe par `PauseGate` ; si pas de pause, lance et enregistre l'ouverture |
| `PurgeOldLaunchEvents` | supprime les ouvertures de plus de 30 jours (appelé à chaque retour sur l'accueil, au plus une fois par jour) |
| `CleanUpUninstalledApp(pkg)` | retire favoris, règle de pause et ouvertures d'une app désinstallée |
| `AddFavorite` / `RemoveFavorite` / `UndoRemoveFavorite` | retrait différé de 5 s |
| `BuildDrawerSections(apps, recents)` | groupement par lettre (Collator français, insensible aux accents), récents en tête |
| `Search(query): Flow<List<SearchSection>>` | lance les `SearchProvider` en parallèle, trie par score, groupe par section |
| `Calculator.evaluate(expr): BigDecimal?` | analyseur à descente récursive : `+ − × ÷ * / ( ) ^` et `%` (pourcentage), virgule ou point décimal ; division par zéro ou saisie invalide → `null` |
| `UnitConverter.convert(query): Conversion?` | longueur, masse, volume, température, vitesse |
| `CurrencyConverter` | EUR ↔ XOF à 655,957 |
| `PauseDelayPolicy.delayFor(opensToday: Int, base: Duration): Duration` | `base + 2 s × opensToday`, plafonné à 30 s ; « aujourd'hui » = depuis minuit local |
| `PauseGate.check(key, origin): GateDecision` | `Launch` ou `ShowPause(delay)` ; une session acceptée et non expirée laisse passer |
| `CompletePause(key, outcome, intention, duration)` | enregistre l'événement, programme le rappel si ouvert |
| `ShouldInterceptForeground(key, now)` | pour « Pause partout » : règle active, pas de session en cours, pas lancé par Evenstar dans les 2 dernières secondes |
| `UrgencyClassifier.isUrgent(item): Boolean` | catégorie `msg`/`call`, conversation, ou importance haute |
| `SummaryPolicy.visibleSummary(items, now, summaryTime): SummaryBadge?` | pastille « Résumé de 18:00 · N non urgentes » si l'heure est passée |
| `ActiveProfileResolver.resolve(profiles, now, manualOverride): FavoriteProfile` | gère les plages qui passent minuit ; un choix manuel tient jusqu'au prochain changement de plage |
| `ExportBackup` / `PlanImport` / `ApplyImport` | instantané → JSON ; aperçu de ce qui sera remplacé ; application en une transaction, apps absentes ignorées et comptées |
| `CrashLoopDetector.shouldEnterSafeMode(crashes, now): Boolean` | 2 plantages en 60 s |

## 6. Présentation

- **Un seul `Activity`** (`MainActivity`, `singleTask`, `MAIN + HOME + DEFAULT`, thème `Theme.Wallpaper`). Le retour arrière ne quitte jamais l'accueil.
- **Navigation par état** : `HomeViewModel` expose `overlay: Overlay` (`None`, `Drawer`, `Search`, `LongPress(app)`, `Pause(app)`, `Settings(page)`, `ManageFavorites`, `NotificationSummary`). `BackHandler` ferme la surcouche ouverte, compatible avec le retour prédictif.
- **Un ViewModel par écran** : `HomeViewModel`, `DrawerViewModel`, `SearchViewModel`, `PauseViewModel`, `SettingsViewModel`, `OnboardingViewModel`, `BackupViewModel`. Chacun expose un `StateFlow<XxxUiState>` immuable et des fonctions `onXxx()`.
- **Constantes visuelles** dans `ui/theme/EvenstarDimens.kt`, alignées sur le prototype.
- **Icônes** : chargées hors du fil principal, `LruCache` en mémoire, affichées seulement dans le dock et le tiroir.

## 7. Données

### 7.1 Base Room `evenstar.db`

| Table | Colonnes | Index |
|---|---|---|
| `launch_event` | `id` PK, `package`, `activity`, `profile`, `at` (epoch ms) | `(package, activity, profile)`, `at` |
| `favorite` | `package`, `activity`, `profile`, `profile_id` FK, `added_at` ; PK composite | |
| `favorite_profile` | `id` PK, `name`, `days` (masque de bits), `start_minute`, `end_minute`, `enabled` | |
| `pause_rule` | `package`, `activity`, `profile`, `active` ; PK composite | |
| `pause_event` | `id`, clé d'app, `at`, `outcome`, `intention`, `duration_minutes` | `at` |
| `search_keyword` | `keyword` PK, `template`, `label`, `kind` (URL ou APP) | |
| `search_history` | `id`, `text`, `result_type`, `at` | `at` |

Pas de table de totaux : un `COUNT … GROUP BY` sur `launch_event` donne tous les scores. Le profil par défaut (id 1, « Tous les jours ») est créé à la création de la base. Les mots-clés `y` (YouTube), `m` (Maps), `w` (Wikipédia) sont insérés à la création. Schéma exporté (`room.schemaLocation`) et migrations testées dès la version 2.

### 7.2 DataStore `settings`

Thème (clair, sombre, système), accent (4 valeurs), fond (système, uni, « Vivant »), taille du texte, dock activé, opt-in contacts, opt-in réglages système, aperçus de notifications, heure du résumé (18:00), historique activé, délai de base de la pause, horaires de la pause, « Pause partout » activée, premier lancement terminé, profil choisi à la main (+ plage où le choix a été fait).

### 7.3 Fichier de sauvegarde

JSON versionné (`schemaVersion: 1`) : réglages (sauf le choix manuel de profil), favoris, profils, règles de pause, mots-clés. Exclut l'historique, les compteurs, les notifications et les contacts. Nom proposé `evenstar-AAAA-MM-JJ.json`. À l'import : version inconnue ou fichier illisible → refus avec message, rien n'est modifié ; app absente → ignorée et comptée dans la confirmation.

## 8. Fonctions, écran par écran

Rappel des comportements validés dans les maquettes ; le « comment » est dans les ports et cas d'usage ci-dessus.

- **Devenir le launcher** : premier lancement en 4 écrans, demande du rôle via `RoleManager.createRequestRoleIntent(ROLE_HOME)` ; refus → écran « Choisir l'écran par défaut » vers les réglages Android. Les 4 écrans : bienvenue, écran d'accueil (sauté si Evenstar l'est déjà), favoris (jusqu'à `FAVORITES_MAX`, « Passer »), « C'est prêt. ». L'agenda reste dans les réglages. `onboardingDone` est un état de l'appareil : jamais sauvegardé ni importé ; une installation qui a déjà des réglages le considère comme fait. `<queries>` sur `MAIN/LAUNCHER`, pas de `QUERY_ALL_PACKAGES`.
- **Accueil** : favoris triés (plus utilisé en bas, près du pouce) et dimensionnés de 20 à 40 sp, capacité 5 à 10 calculée avec `BoxWithConstraints`, favoris en trop masqués (les moins utilisés), « Gérer les favoris » affiche « 5 / 7 », retrait annulable 5 s. Dock de 4 apps si ≥ 6 favoris visibles. Pas de rangée d'apps fréquentes : les apps hors favoris s'ouvrent par le tiroir ou la recherche. Agenda : prochain événement des 24 h si `READ_CALENDAR`.
- **Appui long** : raccourcis de l'app (si Evenstar est l'accueil par défaut), puis favori, infos, désinstaller.
- **Tiroir A-Z** : `LazyColumn` + `stickyHeader`, 5 récents en tête (masqués si vide), rampe de lettres avec bulle et vibration légère.
- **Recherche** : focus et clavier à l'ouverture, débounce 30 ms avec `flatMapLatest`, Entrée = action principale, menu « Actions » (appeler, écrire, ajouter aux favoris). Fournisseurs : apps (flou, initiales), calcul, unités, FCFA, mots-clés, contacts (opt-in, chargés à l'ouverture), réglages système (opt-in), historique (champ vide), web (toujours en dernier).
- **Notifications** : en mémoire seulement ; urgentes en aperçu sous l'app favorite ; les autres au résumé de 18:00 (aucune tâche planifiée : la pastille s'affiche au moment où on regarde) ; réponse rapide via `RemoteInput` ; effacer via `cancelNotification(key)`.
- **Pause consciente** : délai croissant, respiration 4 s / 4 s (cercle fixe si « Supprimer les animations »), intention, durée 5/10/20 min, rappel de fin par `AlarmManager` exact, compteurs du jour. « Pause partout » : le service d'accessibilité ne lit que le paquet au premier plan (`TYPE_WINDOW_STATE_CHANGED`) ; renoncer ramène à l'accueil ; une session acceptée n'est pas interrompue.
- **Profils** : recalculés à chaque retour sur l'accueil, choix manuel par la pastille.
- **Sauvegarde** : `ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`, aperçu avant import.
- **Thème et réglages** : clair/sombre/système, 4 accents, fond système visible ou fonds Compose (« Vivant » recalculé toutes les 15 min), taille du texte, lien « Bien-être numérique » (repli sur les réglages Android).
- **Écran de secours** : après 2 plantages en 60 s, tiroir seul + lien vers le choix du launcher.

## 9. Autorisations et confidentialité

Pas de permission `INTERNET` : c'est vérifié par un test sur le manifeste fusionné (voir le plan, PR 1). `allowBackup="false"`.

| Autorisation | Quand | Si refusée |
|---|---|---|
| Rôle écran d'accueil | premier lancement | app normale, raccourcis masqués |
| `READ_CONTACTS` | opt-in « Contacts » | état « contacts refusés », lien réglages |
| `READ_CALENDAR` | premier lancement ou réglages | ligne d'agenda masquée |
| Accès aux notifications | opt-in « Aperçus » | ni aperçus ni résumé |
| `POST_NOTIFICATIONS` | activation de la pause | pas de rappel de fin |
| `USE_EXACT_ALARM` | déclarée | sans objet |
| `REQUEST_DELETE_PACKAGES` | déclarée | pas de désinstallation |
| Service d'accessibilité | opt-in « Pause partout », depuis les réglages Android après un écran d'explication | la pause ne couvre que les ouvertures depuis Evenstar |

`CALL_PHONE` n'est pas demandée : « Appeler » ouvre le composeur (`ACTION_DIAL`).

## 10. Adaptation, accessibilité, performance

- Tailles de référence : 360×640, 390×844, 600×1000 dp, portrait et paysage. Petit écran : heure réduite, agenda et pastille masqués. Grand écran : dock centré, 10 favoris au plus.
- Cibles tactiles ≥ 48 dp (sauf la rampe A-Z), interrupteurs `Modifier.toggleable` avec rôle « switch », favoris lus par TalkBack avec le nombre de notifications, contrastes vérifiés sur 2 thèmes × 4 accents.
- Accueil affiché en moins de 300 ms au retour. Aucun accès disque sur le fil principal (vérifié avec `StrictMode` en debug). R8 en release.

## 11. Stratégie de test

| Niveau | Où | Outils | Exemples |
|---|---|---|---|
| Règles et cas d'usage | `:domain/test` | JUnit 4, coroutines-test, Turbine, fakes | capacité, tri, délai, calculatrice, profils |
| Contrats de ports | `:domain/testFixtures` (abstrait) + `:domain/test` (fake) + `:app/test` (réel) | JUnit 4, Robolectric | `LaunchEventStoreContract`, `SettingsStoreContract` |
| Adaptateurs | `:app/test` | Robolectric | codec JSON, mapping des notifications, catalogue de réglages |
| ViewModels | `:app/test` | Turbine, fakes du domaine | `HomeViewModelTest` |
| Écrans | `:app/test` | Compose UI Test sous Robolectric, Roborazzi | parcours recherche, appui long, pause ; captures 3 tailles + texte à 200 % |
| Manuel | S24 Ultra | checklist dans le PR | rôle d'accueil, raccourcis, réponse rapide, accessibilité sous One UI |

Les tests tournent tous sur la JVM : la CI n'a pas besoin d'émulateur.

## 12. Build, CI, livraison

- **CI** (`.github/workflows/ci.yml`, à chaque push et PR) : `ktlintCheck`, `lint`, `:domain:test`, `:app:testDebugUnitTest`, `verifyRoborazziDebug`, `assembleDebug`, APK publié en artefact du workflow.
- **Signature** : une seule clé pour tous les APK, debug compris, dès le PR 1 (changer de clé obligerait à désinstaller et ferait perdre favoris et compteurs). Clé en base64 dans les secrets GitHub (`SIGNING_KEYSTORE_B64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) ; une copie gardée hors de GitHub. En local sans clé, le build retombe sur la clé debug d'Android Studio.
- **Release** : sur tag `v*`, APK signé publié dans les Releases GitHub. `versionCode` incrémenté à chaque release.
- **Dépôt** : `evenstar-launcher`, public pour l'instant.

## 13. Risques

| Risque | Parade |
|---|---|
| Evenstar plante alors qu'il est l'accueil | Écran de secours dès le PR 3 ; garder le launcher Samsung installé. |
| One UI coupe le service d'accessibilité ou le listener de notifications | État « service coupé » visible dans les réglages, lien pour le réactiver ; tests sur le S24 Ultra. |
| Usage compté seulement depuis Evenstar | Assumé en v1. |
| Réponse rapide variable selon les apps | « Ouvrir » toujours disponible. |
| Seuils non mesurés (48 dp, 20–40 sp) | Regroupés dans `EvenstarRules`, ajustables. |

## 14. Écarts avec la spec d'origine

1. **Deux modules** (`:domain` Kotlin pur + `:app`) au lieu d'un, pour que la Clean Architecture soit garantie par le compilateur.
2. **Ports et tests de contrat** explicites pour chaque accès extérieur, avec fakes partagés via `testFixtures`.
3. **Signature unique dès le premier APK** et **écran de secours** avancé au tout début, puisque tu installes Evenstar comme accueil dès les premiers PR.
4. Journal des plantages en `SharedPreferences` (écriture synchrone obligatoire dans le handler de plantage).
