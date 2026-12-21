# Evenstar Launcher : plan d'implémentation v1

> **Pour les agents qui exécutent ce plan :** sous-skill requise : `superpowers:subagent-driven-development` ou `superpowers:executing-plans`, tâche par tâche. Les étapes utilisent des cases à cocher (`- [ ]`).

**Objectif :** livrer la v1 d'Evenstar en 22 incréments, chacun fusionné par un PR et installable sur le S24 Ultra.

**Architecture :** Clean Architecture en deux modules : `:domain` (Kotlin pur : entités, règles, cas d'usage, ports) et `:app` (adaptateurs Android, ViewModels, Compose, racine de composition `AppContainer`). Les dépendances pointent vers le domaine ; chaque accès extérieur passe par un port.

**Pile :** Kotlin 2.4.21, AGP 9.5, Compose BOM 2026.08.00, Room (KSP), DataStore, kotlinx.serialization, JUnit 4, Turbine, Robolectric, Roborazzi, ktlint, GitHub Actions.

**Spec :** [spec-technique.md](spec-technique.md). Lis-la avant chaque PR : les noms de types, ports et constantes viennent de là.

## Contraintes globales

- `minSdk 35`, `compileSdk 37`, `targetSdk 37`, JDK 21.
- Pas de permission `INTERNET`. Pas de bibliothèque tierce à l'exécution. Pas de Hilt/Koin, Navigation Compose, WorkManager.
- `:domain` n'importe jamais `android.*`, `androidx.*`, Room ni Compose. Seule dépendance : `kotlinx-coroutines-core`.
- Toute constante chiffrée vient de `EvenstarRules` (spec §5.2). Aucun nombre magique ailleurs.
- Tout texte affiché est en français, dans `app/src/main/res/values/strings.xml`.
- Paquet racine `app.evenstar` ; `applicationId` `app.evenstar.launcher`.
- Aucun accès disque sur le fil principal (`StrictMode` actif en debug à partir du PR 1).
- Un PR = un incrément. Chaque PR laisse la CI verte et produit un APK installable.

## Conventions de travail

### Cycle TDD (s'applique à chaque tâche)

1. Écrire le test qui échoue (noms et assertions donnés dans la tâche).
2. Le lancer, constater l'échec pour la bonne raison (`./gradlew :domain:test --tests "<Classe>"`).
3. Écrire le code minimal pour le faire passer.
4. Relancer, constater le succès.
5. Refactorer si besoin, tests toujours verts.
6. Commit (`feat:`, `test:`, `refactor:`, `chore:`, `ci:`, `docs:`).

L'ordre des tâches dans un PR suit les cercles : **domaine → contrats → adaptateurs → ViewModel → écran**.

### Commandes

| But | Commande | Succès |
|---|---|---|
| Tests domaine | `./gradlew :domain:test` | `BUILD SUCCESSFUL` |
| Tests app | `./gradlew :app:testDebugUnitTest` | `BUILD SUCCESSFUL` |
| Captures | `./gradlew :app:verifyRoborazziDebug` (`recordRoborazziDebug` pour les mettre à jour) | aucune différence |
| Style | `./gradlew ktlintCheck lint` | aucune erreur |
| APK | `./gradlew :app:assembleDebug` | `app/build/outputs/apk/debug/app-debug.apk` |

### Branches et PR

- Branche `feat/NN-nom-court` depuis `main` (ex. `feat/04-suivi-usage`).
- Titre du PR : `[NN] Nom de l'incrément`.
- Corps du PR : objectif, ce qui est testé automatiquement, **checklist manuelle sur le S24 Ultra**, captures Roborazzi modifiées.
- Fusion en squash après CI verte et ta relecture.

### Doubles de test

Les fakes vivent dans `domain/src/testFixtures/kotlin/app/evenstar/domain/fakes/` et sont réutilisés par `:app` (`testImplementation(testFixtures(project(":domain")))`). Chaque port qui a un adaptateur réel a un contrat abstrait dans `domain/src/testFixtures/kotlin/app/evenstar/domain/contracts/`, avec une sous-classe pour le fake (dans `:domain/test`) et une pour l'adaptateur (dans `:app/test`, Robolectric).

## Points d'attention en revue

Cas que la spec implique sans les nommer, et qui casseraient l'usage réel. Chacun a un test dans la tâche indiquée.

1. **Premier jour, aucun usage** : tous les scores à 0. Ordre stable (libellé, Collator français), toutes les tailles à 20 sp, pas de division par zéro. → PR 5, tâche 5.2.
2. **App désinstallée** alors qu'elle est favorite, sous pause, dans le dock ou les récents ; et même paquet dans les profils perso et travail. → PR 4, tâche 4.3 ; PR 5, tâche 5.4.
3. **Saisie bizarre dans la recherche** : `12,5*2`, `1/0`, `((`, 300 caractères, `5 km en kg`. Pas de plantage, pas de résultat faux. → PR 10, tâches 10.1 et 10.2.
4. **Changement de jour et d'heure** : délai de pause remis à zéro à minuit local, profil « Soir » 19:00–02:00 qui passe minuit, passage à l'heure d'été. → PR 13, tâche 13.1 ; PR 18, tâche 18.1.
5. **Fichier d'import invalide** : JSON corrompu, `schemaVersion` inconnue, fichier vide. Refus clair et aucune donnée modifiée. → PR 20, tâche 20.2.

---

## Vue d'ensemble des incréments

| PR | Incrément | Livrable visible sur le téléphone |
|---|---|---|
| 1 | Squelette, CI et signature | Evenstar peut être choisi comme accueil, affiche l'heure |
| 2 | Catalogue d'apps et tiroir A-Z | Tiroir complet avec rampe de lettres, lancement d'apps |
| 3 | Filet de sécurité | Écran de secours après plantages répétés |
| 4 | Suivi d'usage | Récents dans le tiroir, ouvertures comptées |
| 5 | Favoris sur l'accueil | Favoris triés et dimensionnés, « Gérer les favoris » |
| 6 | Dock et apps fréquentes | Dock adaptatif, 2 apps fréquentes |
| 7 | Appui long et raccourcis d'app | Menu avec raccourcis, infos, désinstaller |
| 8 | Réglages et thème | Thème, accent, fonds, taille du texte |
| 9 | Recherche : socle, apps et web | Recherche d'apps façon Raycast |
| 10 | Recherche : calcul, unités, FCFA | « 12*3 », « 12 km en mi », « 50 € » |
| 11 | Recherche : mots-clés et historique | « y lofi », historique désactivable |
| 12 | Recherche : contacts et réglages système | Opt-in contacts et réglages |
| 13 | Pause consciente depuis Evenstar | Respiration, intention, durée, compteurs |
| 14 | Rappel de fin de pause | Notification à la fin de la durée |
| 15 | Pause partout | Pause aussi depuis notifications et récents |
| 16 | Aperçus de notifications | Aperçus sous les favoris |
| 17 | Résumé de 18:00 et réponse rapide | Pastille du résumé, réponse depuis l'accueil |
| 18 | Profils de favoris | Travail, Soir, Week-end |
| 19 | Agenda | Prochain événement sur l'accueil |
| 20 | Sauvegarde et import | Export/import JSON |
| 21 | Premier lancement | Parcours en 4 écrans |
| 22 | Finitions et release v1.0 | APK signé dans les Releases |

Les PR 2 à 22 dépendent du PR 1. Ensuite, l'ordre est celui du tableau ; les dépendances fortes sont : 4 → 5 → 6 → 7, 8 → 9 → 10/11/12, 4 + 8 → 13 → 14 → 15, 8 → 16 → 17, 5 → 18, tous → 20 → 21 → 22.

---

## PR 1 : Squelette, CI et signature

**Objectif :** un projet qui compile, testé en CI, signé avec la clé définitive, qu'Android accepte comme écran d'accueil.

### Tâche 1.1 : projet Gradle à deux modules

**Fichiers :**
- Créer : `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, wrapper Gradle 9.6
- Créer : `domain/build.gradle.kts` (`kotlin("jvm")`, `java-test-fixtures`, `jvmToolchain(21)`)
- Créer : `app/build.gradle.kts` (`com.android.application`, `kotlin-compose`, `ksp`, `kotlinx-serialization`, ktlint, Roborazzi)
- Créer : `.editorconfig`, `.gitignore`, `README.md` (comment compiler, installer, signer)

**Interfaces :**
- Produit : `app.evenstar.domain.common.Clock` (`fun now(): Instant`, `fun zone(): ZoneId`), `EvenstarRules` (toutes les constantes de la spec §5.2), `FakeClock(var instant: Instant, val zoneId: ZoneId = ZoneId.of("Europe/Paris"))` avec `fun advanceBy(d: Duration)`.

- [ ] **Test** `domain/src/test/.../common/EvenstarRulesTest.kt` :
```kotlin
@Test fun `favorites bounds match spec`() {
    assertEquals(5, EvenstarRules.FAVORITES_MIN); assertEquals(10, EvenstarRules.FAVORITES_MAX)
}
@Test fun `pause cap is 30 seconds`() = assertEquals(Duration.ofSeconds(30), EvenstarRules.PAUSE_MAX)
```
- [ ] Implémenter `EvenstarRules`, `Clock`, `FakeClock`. `./gradlew :domain:test` → PASS.
- [ ] Commit `chore: gradle skeleton with domain and app modules`.

### Tâche 1.2 : activité d'accueil, racine de composition, thème minimal

**Fichiers :**
- Créer : `app/src/main/AndroidManifest.xml` (`MainActivity` `singleTask`, filtres `MAIN`+`HOME`+`DEFAULT` et `MAIN`+`LAUNCHER`, `<queries>` `MAIN/LAUNCHER`, `allowBackup="false"`, thème `Theme.Evenstar` parent `Theme.Wallpaper.NoTitleBar`)
- Créer : `EvenstarApplication.kt` (crée `AppContainer`, active `StrictMode` en debug), `di/AppContainer.kt`, `adapter/system/SystemClock.kt`, `MainActivity.kt`, `ui/theme/EvenstarTheme.kt`, `ui/theme/EvenstarDimens.kt`, `ui/home/HomeScreen.kt` (heure seule), `ui/home/HomeViewModel.kt`
- Test : `app/src/test/.../ManifestTest.kt`, `app/src/test/.../home/HomeViewModelTest.kt`

**Interfaces :**
- Produit : `HomeUiState(val time: LocalTime)` ; `HomeViewModel(clock: Clock)` ; `AppContainer` avec `val clock: Clock`.

- [ ] **Tests** (Robolectric) :
```kotlin
@Test fun `app does not request INTERNET`() {
    val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
    assertFalse(info.requestedPermissions.orEmpty().contains(Manifest.permission.INTERNET))
}
@Test fun `main activity answers HOME intent`() {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(context.packageName)
    assertNotNull(context.packageManager.resolveActivity(intent, 0))
}
@Test fun `home state shows clock time`() = runTest {
    val vm = HomeViewModel(FakeClock(Instant.parse("2026-12-21T08:15:00Z")))
    assertEquals(LocalTime.of(9, 15), vm.state.value.time) // Europe/Paris
}
```
- [ ] Implémenter. Le retour arrière sur l'accueil ne fait rien (`BackHandler(enabled = true) {}`). → PASS.
- [ ] Commit `feat: home activity with clock`.

### Tâche 1.3 : CI, captures et signature unique

**Fichiers :**
- Créer : `.github/workflows/ci.yml` (déclencheurs `push`, `pull_request`, tags `v*` ; JDK 21 ; cache Gradle ; étapes `ktlintCheck lint :domain:test :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug` ; artefact `app-debug.apk`)
- Modifier : `app/build.gradle.kts` : `signingConfigs.create("evenstar")` lue depuis les variables d'environnement `SIGNING_KEYSTORE_PATH`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD` ; appliquée à `debug` **et** `release` quand elles existent, sinon clé debug locale
- Créer : `app/src/test/.../home/HomeScreenshotTest.kt` (Roborazzi, 3 tailles : 360×640, 390×844, 600×1000 dp, et `fontScale = 2f`)
- Modifier : `README.md` : générer la clé (`keytool -genkeypair -v -keystore evenstar.jks -alias evenstar -keyalg RSA -keysize 4096 -validity 36500`), l'encoder en base64 dans le secret `SIGNING_KEYSTORE_B64`, la garder hors de GitHub

- [ ] `recordRoborazziDebug`, vérifier les 4 captures à l'œil face au prototype, les committer.
- [ ] Pousser la branche, CI verte, télécharger l'APK de l'artefact.
- [ ] Commit `ci: build, test and sign APK`.

**Checklist manuelle (S24 Ultra) :** installer l'APK ; Réglages > Applications > Applications par défaut > Écran d'accueil > Evenstar ; le bouton Accueil revient sur Evenstar ; l'heure s'affiche sur le fond d'écran ; revenir au launcher Samsung.

---

## PR 2 : Catalogue d'apps et tiroir A-Z

**Objectif :** voir toutes les apps (perso et travail) triées A-Z, les lancer, mise à jour en direct.

### Tâche 2.1 : groupement A-Z (domaine)

**Fichiers :** Créer `domain/.../common/AppKey.kt` (`AppKey`, `UserProfileKind`), `domain/.../apps/InstalledApp.kt`, `domain/.../drawer/BuildDrawerSections.kt`, `domain/.../common/FrenchCollation.kt`. Test : `BuildDrawerSectionsTest.kt`.

**Interfaces :**
- Produit : `data class DrawerSection(val letter: Char, val apps: List<InstalledApp>)` ; `class BuildDrawerSections { operator fun invoke(apps: List<InstalledApp>, recents: List<AppKey>): DrawerContent }` ; `data class DrawerContent(val recents: List<InstalledApp>, val sections: List<DrawerSection>)` ; `object FrenchCollation { val comparator: Comparator<String> }` (`java.text.Collator.getInstance(Locale.FRENCH)`, force `PRIMARY`).

- [ ] **Tests** :
  - `accented labels sort with their base letter` : `["Zoom", "Éditeur", "Agenda"]` → sections `A`, `E` (contenant « Éditeur »), `Z`.
  - `non letter labels go to hash section` : « 1Password » → section `'#'`, placée en dernier.
  - `recents keep order and skip unknown keys` : récents `[k3, kInconnue, k1]` → `[app3, app1]`.
  - `no recents gives empty list`.
- [ ] Implémenter, PASS, commit `feat(domain): A-Z drawer grouping`.

### Tâche 2.2 : ports `AppCatalog` et `AppLauncher` + adaptateurs

**Fichiers :** Créer `domain/.../apps/AppCatalog.kt`, `AppLauncher.kt`, `LaunchOrigin.kt` ; fakes `FakeAppCatalog` (`MutableStateFlow`), `RecordingAppLauncher` (`val launched: List<Pair<AppKey, LaunchOrigin>>`) ; `app/.../adapter/system/LauncherAppsCatalog.kt`, `LauncherAppsLauncher.kt`, `UserProfileMapper.kt`. Test : `LauncherAppsCatalogTest.kt` (Robolectric, `ShadowLauncherApps`).

**Interfaces :**
- Produit : `interface AppCatalog { val apps: StateFlow<List<InstalledApp>> }` ; `interface AppLauncher { fun launch(key: AppKey, origin: LaunchOrigin) }` ; `UserProfileMapper.kindOf(user: UserHandle): UserProfileKind` (profil principal = `PERSONAL`, autres = `WORK`) et `handleOf(kind): UserHandle?`.

- [ ] **Tests** :
  - `lists launcher activities of all profiles` : 2 apps perso + 1 travail dans l'ombre → 3 `InstalledApp`, celle du profil travail avec `UserProfileKind.WORK`.
  - `emits again when a package is added` : `callback.onPackageAdded(...)` → nouvelle émission avec l'app.
  - `emits again when a package is removed`.
- [ ] Implémenter : lecture sur `Dispatchers.IO`, `LauncherApps.Callback` enregistré dans l'`appScope` du conteneur. Lancement via `startMainActivity(component, user, sourceBounds, ActivityOptions.makeClipRevealAnimation(...).toBundle())`.
- [ ] PASS, commit `feat: LauncherApps catalog and launcher adapters`.

### Tâche 2.3 : écran du tiroir, rampe de lettres, icônes

**Fichiers :** Créer `ui/drawer/DrawerViewModel.kt`, `DrawerScreen.kt`, `LetterRail.kt`, `adapter/system/IconCache.kt` (`LruCache<AppKey, ImageBitmap>`, chargement sur `Dispatchers.Default`). Modifier `HomeViewModel` (`overlay: Overlay` avec `None` et `Drawer`), `HomeScreen` (glisser vers le haut ou bouton « Toutes les apps » ouvre le tiroir). Tests : `DrawerViewModelTest.kt`, `DrawerScreenTest.kt` (Compose UI Test), captures.

**Interfaces :**
- Consomme : `AppCatalog`, `AppLauncher`, `BuildDrawerSections`.
- Produit : `DrawerUiState(val content: DrawerContent)`, `DrawerViewModel.onAppClick(key)` → `AppLauncher.launch(key, DRAWER)` (sera remplacé par `LaunchApp` au PR 4) ; `sealed interface Overlay` dans `ui/home/Overlay.kt`.

- [ ] **Tests** :
  - `DrawerViewModelTest.state groups catalog apps` (Turbine).
  - `DrawerViewModelTest.click launches with DRAWER origin` : `RecordingAppLauncher.launched == [(key, DRAWER)]`.
  - `DrawerScreenTest.dragging rail to E scrolls to section E` : `onNodeWithTag("rail").performTouchInput { swipeDown(...) }` puis `onNodeWithText("Éditeur").assertIsDisplayed()`.
  - `DrawerScreenTest.back closes drawer`.
- [ ] Implémenter (`LazyColumn` + `stickyHeader`, bulle de lettre, `HapticFeedbackType.TextHandleMove` à chaque lettre). PASS. Captures. Commit `feat: A-Z drawer with letter rail`.

**Checklist manuelle :** toutes les apps visibles, y compris celles du dossier sécurisé/profil travail ; installer puis désinstaller une app, le tiroir suit ; la rampe vibre légèrement.

---

## PR 3 : Filet de sécurité

**Objectif :** si Evenstar plante deux fois en une minute, il s'ouvre sur un écran de secours au lieu de laisser le téléphone sans accueil.

### Tâche 3.1 : détection (domaine)

**Fichiers :** `domain/.../safety/CrashLoopDetector.kt`, `CrashLog.kt` (port) ; fake `InMemoryCrashLog`. Test : `CrashLoopDetectorTest.kt`.

**Interfaces :** `class CrashLoopDetector(private val log: CrashLog, private val clock: Clock) { fun recordCrash(); fun shouldEnterSafeMode(): Boolean; fun reset() }` ; `interface CrashLog { fun crashes(): List<Instant>; fun append(t: Instant); fun clear() }`.

- [ ] **Tests** : `two crashes within 60 s enter safe mode` ; `two crashes 61 s apart do not` ; `one crash does not` ; `reset clears history` ; `only crashes in the last 60 s count` (3 plantages : t−200 s, t−30 s, t → vrai).
- [ ] Implémenter, PASS, commit.

### Tâche 3.2 : handler de plantage et écran de secours

**Fichiers :** `adapter/safety/SharedPrefsCrashLog.kt` (`commit()` synchrone), `adapter/safety/CrashHandler.kt` (enveloppe le `Thread.UncaughtExceptionHandler` par défaut), `ui/safety/SafeModeScreen.kt` (tiroir seul + bouton « Choisir un autre écran d'accueil » → `Settings.ACTION_HOME_SETTINGS` + bouton « Réessayer Evenstar » qui appelle `reset()`). Modifier `MainActivity` : si `shouldEnterSafeMode()`, afficher `SafeModeScreen`. Tests : `CrashLogContract` (fake + SharedPrefs), `SafeModeScreenTest`.

- [ ] **Tests** : contrat `appended crashes are returned in order`, `clear empties log` ; `SafeModeScreenTest.shows drawer and home settings button`.
- [ ] Ajouter en debug un réglage caché « Simuler un plantage » (menu développeur, `BuildConfig.DEBUG` uniquement) pour la checklist.
- [ ] PASS, commit `feat: crash loop safe mode`.

**Checklist manuelle :** en debug, simuler deux plantages → écran de secours ; le tiroir y fonctionne ; « Réessayer » rend l'accueil normal.

---

## PR 4 : Suivi d'usage

**Objectif :** chaque ouverture depuis Evenstar est comptée ; le tiroir affiche les 5 récents.

### Tâche 4.1 : port et contrat `LaunchEventStore`

**Fichiers :** `domain/.../usage/LaunchEvent.kt`, `UsageScores.kt`, `LaunchEventStore.kt` ; `testFixtures/.../InMemoryLaunchEventStore.kt`, `contracts/LaunchEventStoreContract.kt` ; `domain/test/.../InMemoryLaunchEventStoreTest.kt` (étend le contrat).

**Interfaces :** voir spec §5.3. `recent(limit)` renvoie des clés distinctes, la plus récente d'abord.

- [ ] **Contrat** : `scores count events since given instant` (3 ouvertures de A dont 1 avant `since` → A = 2) ; `recent returns distinct keys newest first` ; `purgeBefore removes only older events` ; `deleteFor removes every event of a package in all profiles` ; `same package in two profiles is two keys`.
- [ ] Implémenter le fake, PASS, commit.

### Tâche 4.2 : Room v1 et adaptateur

**Fichiers :** `adapter/persistence/room/EvenstarDatabase.kt` (version 1, `exportSchema = true`, `app/schemas/`), `LaunchEventEntity.kt`, `LaunchEventDao.kt`, `RoomLaunchEventStore.kt`, `AppKeyColumns.kt` (colonnes `package`, `activity`, `profile`). Test : `RoomLaunchEventStoreTest` étend `LaunchEventStoreContract` (Robolectric, base en mémoire).

- [ ] `scoresSince` = `SELECT package, activity, profile, COUNT(*) FROM launch_event WHERE at >= :since GROUP BY 1,2,3`, renvoyé en `Flow`.
- [ ] Contrat PASS sur Room, commit `feat: Room launch event store`.

### Tâche 4.3 : `LaunchApp`, purge, nettoyage à la désinstallation

**Fichiers :** `domain/.../apps/LaunchApp.kt`, `domain/.../usage/PurgeOldLaunchEvents.kt`, `domain/.../apps/CleanUpUninstalledApp.kt`, `domain/.../apps/PackageEvents.kt` (port : `val removedPackages: Flow<String>`, implémenté par `LauncherAppsCatalog` sur `onPackageRemoved`). Modifier `DrawerViewModel` (utilise `LaunchApp` et affiche les récents), `HomeViewModel` (appelle la purge à chaque `ON_RESUME`).

**Interfaces :**
- Produit : `class LaunchApp(launcher: AppLauncher, events: LaunchEventStore, clock: Clock) { suspend operator fun invoke(key: AppKey, origin: LaunchOrigin) }` (le paramètre `gate: PauseGate` s'ajoutera au PR 13) ; `class PurgeOldLaunchEvents(store, clock, lastRun: LastRunStore)` qui ne purge qu'une fois par jour local ; `class CleanUpUninstalledApp(vararg cleaners: PackageCleaner)` avec `fun interface PackageCleaner { suspend fun removePackage(pkg: String) }`, que `LaunchEventStore`, `FavoriteStore` et `PauseRuleStore` implémenteront chacun.

- [ ] **Tests** : `launch records event with clock time and starts app` ; `purge deletes events older than 30 days` ; `purge runs at most once per local day` ; `cleanup calls every cleaner with package name` ; `uninstalled app disappears from recents`.
- [ ] Implémenter, PASS, commit `feat: record launches, recents and purge`.

**Checklist manuelle :** ouvrir 3 apps depuis le tiroir → elles apparaissent en tête, la dernière d'abord ; désinstaller l'une → elle disparaît des récents.

---

## PR 5 : Favoris sur l'accueil

**Objectif :** l'accueil affiche les favoris triés et dimensionnés selon l'usage ; on les gère depuis « Gérer les favoris ».

### Tâche 5.1 : capacité

**Fichiers :** `domain/.../home/ComputeFavoriteCapacity.kt`, test associé.

**Interfaces :** `class ComputeFavoriteCapacity { operator fun invoke(availableHeightDp: Float, fontScale: Float): Int }`.

- [ ] **Tests** : `(480f, 1f) → 10` ; `(480f, 2f) → 5` ; `(200f, 1f) → 5` (plancher) ; `(1000f, 1f) → 10` (plafond) ; `(0f, 1f) → 5`.
- [ ] Implémenter, PASS, commit.

### Tâche 5.2 : tri et taille

**Fichiers :** `domain/.../home/SortAndSizeFavorites.kt`, `SizedFavorite.kt`, test.

**Interfaces :** `class SortAndSizeFavorites { operator fun invoke(apps: List<InstalledApp>, scores: UsageScores): List<SizedFavorite> }` : ordre croissant de score (le plus utilisé en dernier), taille `MIN + (MAX − MIN) × score / maxScore`.

- [ ] **Tests** :
  - `most used is last` : scores A=1, B=9, C=4 → `[A, C, B]`.
  - `sizes are proportional to max score` : B=10 → 40 sp, C=5 → 30 sp, A=0 → 20 sp.
  - `all zero scores give min size and label order` : `["Notes", "Agenda", "Écran"]` → `[Agenda, Écran, Notes]`, toutes à 20 sp *(point d'attention 1)*.
  - `ties are broken by label`.
- [ ] Implémenter, PASS, commit.

### Tâche 5.3 : `FavoriteStore`, Room v2, profil par défaut

**Fichiers :** `domain/.../favorites/Favorite.kt`, `FavoriteStore.kt` ; fake + `FavoriteStoreContract` ; `FavoriteEntity`, `FavoriteProfileEntity`, `FavoriteDao`, `RoomFavoriteStore`, migration `1→2` (crée `favorite`, `favorite_profile` et insère le profil id 1 « Tous les jours », 7 jours, 00:00–00:00). Tests : contrat (fake + Room), `Migration1To2Test` (`MigrationTestHelper`).

**Interfaces :** `interface FavoriteStore : PackageCleaner { fun favorites(profileId: Long): Flow<List<Favorite>>; suspend fun add(key: AppKey, profileId: Long, at: Instant); suspend fun remove(key: AppKey, profileId: Long) }` ; `const val DEFAULT_PROFILE_ID = 1L` dans `domain/.../profiles/`.

- [ ] **Contrat** : `added favorite is listed` ; `adding twice keeps one` ; `remove only affects that profile` ; `removePackage removes from all profiles`. **Migration** : `launch events survive migration 1 to 2` ; `default profile exists after migration`.
- [ ] PASS, commit.

### Tâche 5.4 : `ObserveHomeLayout` et écran d'accueil

**Fichiers :** `domain/.../home/ComputeHomeLayout.kt`, `HomeLayout.kt`, `ObserveHomeLayout.kt`, `domain/.../favorites/AddFavorite.kt`, `RemoveFavorite.kt` ; `ui/home/FavoritesColumn.kt`, `ui/favorites/ManageFavoritesScreen.kt`, `ManageFavoritesViewModel.kt`. Modifier `HomeViewModel`, `HomeScreen` (`BoxWithConstraints` → hauteur disponible, `LocalDensity.current.fontScale`).

**Interfaces :**
- Produit : `class ComputeHomeLayout(capacity: ComputeFavoriteCapacity, sortAndSize: SortAndSizeFavorites) { operator fun invoke(input: HomeInput): HomeLayout }` avec `data class HomeInput(val installed: List<InstalledApp>, val favorites: List<Favorite>, val scores: UsageScores, val availableHeightDp: Float, val fontScale: Float, val dockEnabled: Boolean)` ; `ObserveHomeLayout(catalog, favorites, events, clock)` : `operator fun invoke(heightDp: Flow<Float>, fontScale: Flow<Float>): Flow<HomeLayout>`. `RemoveFavorite` expose `pending: StateFlow<AppKey?>`, supprime réellement après `UNDO_WINDOW`, `undo()` annule.

- [ ] **Tests** :
  - `hides least used favorites beyond capacity` : 7 favoris, capacité 5 → 5 visibles (les plus utilisés), `hiddenFavoriteCount == 2`.
  - `favorite of uninstalled app is skipped` *(point d'attention 2)*.
  - `remove is applied after 5 s` (avec `TestScope.advanceTimeBy`) ; `undo within 5 s keeps favorite`.
  - `ManageFavoritesViewModel shows "5 / 7"`.
  - `HomeScreenTest.tapping favorite launches with FAVORITE origin`.
- [ ] Implémenter, PASS, captures (accueil 3 tailles + texte agrandi), commit `feat: usage-sorted favorites on home`.

**Checklist manuelle :** ajouter 7 favoris, voir 5 ou plus selon la taille du texte Samsung ; ouvrir souvent une app → elle descend et grossit ; retirer un favori puis « Annuler ».

---

## PR 6 : Dock et apps fréquentes

### Tâche 6.1 : règles du dock et des fréquentes

**Fichiers :** Modifier `ComputeHomeLayout.kt` ; `domain/.../home/DockSelection.kt`, `FrequentSelection.kt`, tests.

**Interfaces :** `class DockSelection { operator fun invoke(dockApps: List<AppKey>, visibleFavoriteCount: Int, enabled: Boolean): List<AppKey>? }` (null = masqué) ; `class FrequentSelection { operator fun invoke(installed, favorites: Set<AppKey>, shownDock: Set<AppKey>, scores): List<InstalledApp> }`. Le dock par défaut : téléphone, messages, appareil photo, navigateur (résolus par intent dans un adaptateur `DefaultDockResolver`, port `DefaultDockApps`).

- [ ] **Tests** : `dock hidden when fewer than 6 visible favorites` ; `dock shown with 6` ; `dock hidden when disabled` ; `frequent excludes favorites and shown dock` ; `hidden dock apps become eligible for frequent` ; `frequent ignores zero score apps` ; `at most 2 frequent`.
- [ ] Implémenter, PASS, commit.

### Tâche 6.2 : affichage

**Fichiers :** `ui/home/Dock.kt`, `ui/home/FrequentRow.kt`, `adapter/system/DefaultDockResolver.kt`. Tests UI et captures (grand écran : dock centré à écart fixe).

- [ ] `HomeScreenTest.dock apps launch with DOCK origin`, `frequent apps launch with FREQUENT origin`. PASS, captures, commit `feat: adaptive dock and frequent apps`.

---

## PR 7 : Appui long et raccourcis d'app

### Tâche 7.1 : ports et cas d'usage

**Fichiers :** `domain/.../apps/AppShortcuts.kt`, `AppShortcut.kt` (`id`, `label`, `key`), `AppUninstaller.kt`, `HomeRole.kt`, `AppInfoOpener.kt` ; `domain/.../apps/BuildLongPressMenu.kt` ; fakes ; test.

**Interfaces :** `class BuildLongPressMenu(shortcuts: AppShortcuts, role: HomeRole, favorites: FavoriteStore) { suspend operator fun invoke(key: AppKey, profileId: Long): LongPressMenu }` ; `data class LongPressMenu(val shortcuts: List<AppShortcut>, val isFavorite: Boolean, val canUninstall: Boolean)`.

- [ ] **Tests** : `shortcuts hidden when not default home` ; `shortcuts listed when host permission granted` ; `menu says remove when already favorite` ; `system app cannot be uninstalled` (`InstalledApp.isSystem`, ajouté à l'entité).
- [ ] PASS, commit.

### Tâche 7.2 : adaptateurs et menu

**Fichiers :** `adapter/system/LauncherAppsShortcuts.kt` (`ShortcutQuery` dynamiques + manifestes + épinglés), `IntentUninstaller.kt` (`ACTION_DELETE`), `RoleManagerHomeRole.kt`, `ui/longpress/LongPressSheet.kt`. Manifeste : `REQUEST_DELETE_PACKAGES`. Tests Robolectric des adaptateurs (ombres `LauncherApps`, `RoleManager`), `LongPressSheetTest`.

- [ ] Appui long sur favori, dock, fréquente, tiroir → même feuille. PASS, captures, commit `feat: long press menu with app shortcuts`.

**Checklist manuelle :** raccourcis de WhatsApp, Maps, Chrome ; désinstaller une app de test via la fenêtre système ; Evenstar non par défaut → section raccourcis masquée.

---

## PR 8 : Réglages et thème

### Tâche 8.1 : `SettingsStore`

**Fichiers :** `domain/.../settings/Settings.kt` (toutes les clés de la spec §7.2, avec valeurs par défaut), `SettingsStore.kt` ; fake + `SettingsStoreContract` ; `adapter/persistence/datastore/DataStoreSettingsStore.kt`. Tests contrat (fake + DataStore sous Robolectric).

**Interfaces :** `data class Settings(val theme: ThemeMode = SYSTEM, val accent: Accent = Accent.DEFAULT, val wallpaper: WallpaperMode = SYSTEM, val textScale: Float = 1f, val dockEnabled: Boolean = true, val contactsOptIn: Boolean = false, val systemSettingsOptIn: Boolean = false, val notificationPreviews: Boolean = false, val summaryTime: LocalTime = LocalTime.of(18, 0), val historyEnabled: Boolean = true, val pauseBaseDelay: Duration = Duration.ofSeconds(5), val pauseSchedule: PauseSchedule = PauseSchedule.ALWAYS, val pauseEverywhere: Boolean = false, val onboardingDone: Boolean = false, val manualProfile: ManualProfileChoice? = null)`.

> Le délai de base de la pause n'est pas chiffré dans la spec : 5 s est une proposition, à confirmer.

- [ ] **Contrat** : `defaults when empty` ; `update persists` ; `concurrent updates do not lose writes` (deux `update` parallèles sur deux champs).
- [ ] PASS, commit.

### Tâche 8.2 : thème, fonds, écran de réglages

**Fichiers :** Modifier `EvenstarTheme.kt` (couleurs des maquettes, 4 accents, `textScale` appliqué à la typographie) ; `ui/wallpaper/LivingWallpaper.kt` (teinte selon l'heure, recalculée toutes les 15 min) ; `domain/.../settings/LivingTint.kt` (`fun tintAt(time: LocalTime): Hue` pur) ; `ui/settings/SettingsScreen.kt`, `SettingsViewModel.kt` ; `adapter/system/IntentExternalActions.kt` (`openDigitalWellbeing` avec repli `Settings.ACTION_SETTINGS`).

- [ ] **Tests** : `LivingTintTest` (bornes : 00:00, 12:00, 23:59 donnent des teintes attendues, continuité à minuit) ; `SettingsViewModelTest.changing accent updates settings` ; `wellbeing falls back to settings when missing` (Robolectric) ; captures 2 thèmes × 4 accents ; vérif contraste (`ContrastTest` : ratio ≥ 4,5 pour le texte des favoris sur chaque fond uni).
- [ ] PASS, commit `feat: settings, themes and wallpapers`.

---

## PR 9 : Recherche, socle, apps et web

### Tâche 9.1 : moteur de recherche (domaine)

**Fichiers :** `domain/.../search/SearchProvider.kt`, `SearchResult.kt`, `SearchSection.kt`, `Search.kt`, `AppSearchProvider.kt`, `FuzzyMatcher.kt`, `WebSearchProvider.kt`, tests.

**Interfaces :** `fun interface SearchProvider { suspend fun search(query: String): List<SearchResult> }` ; `class Search(providers: List<SearchProvider>, debounce: Duration = SEARCH_DEBOUNCE) { operator fun invoke(queries: Flow<String>): Flow<List<SectionResults>> }` (`debounce` + `mapLatest` + providers en parallèle `coroutineScope { map { async } }`) ; `FuzzyMatcher.score(query, label): Int?` (préfixe > initiales > sous-chaîne > sous-séquence ; insensible aux accents et à la casse).

- [ ] **Tests** :
  - `FuzzyMatcher` : `"wa"` sur « WhatsApp » (préfixe) > `"gm"` sur « Google Maps » (initiales) > `"map"` sur « Google Maps » ; `"ecr"` trouve « Écran » ; `"xyz"` → null.
  - `Search.new query cancels previous` (provider lent + nouvelle requête → seul le dernier résultat sort).
  - `Search.web result is always last`.
  - `Search.provider failure does not break others` (un provider lève une exception → les autres sections restent).
  - `blank query returns no app results`.
- [ ] PASS, commit.

### Tâche 9.2 : écran de recherche

**Fichiers :** `ui/search/SearchViewModel.kt`, `SearchScreen.kt`, `SearchActionsSheet.kt`. `ExternalActions.webSearch` (`ACTION_WEB_SEARCH`). Test : `SearchScreenTest` (focus à l'ouverture, Entrée lance le premier résultat, menu Actions).

- [ ] Ouverture de la recherche depuis l'accueil (geste ou bouton des maquettes). PASS, captures, commit `feat: Raycast-like search for apps and web`.

---

## PR 10 : Recherche, calcul, unités, FCFA

### Tâche 10.1 : calculatrice

**Fichiers :** `domain/.../search/calc/Calculator.kt`, `Tokenizer.kt`, `CalcSearchProvider.kt`, tests.

**Interfaces :** `object Calculator { fun evaluate(input: String): BigDecimal? }` (descente récursive, `MathContext.DECIMAL64`) ; `fun looksLikeExpression(input: String): Boolean`.

- [ ] **Tests** : `12*3 = 36` ; `2+3×4 = 14` ; `(2+3)*4 = 20` ; `12,5*2 = 25` ; `10 / 4 = 2.5` ; `2^10 = 1024` ; `20% = 0.2` (`%` = pourcentage, à confirmer) ; `1/0 → null` ; `(( → null` ; `300 caractères → null sans exception` ; `"whatsapp" n'est pas une expression` *(point d'attention 3)*.
- [ ] PASS, commit.

### Tâche 10.2 : unités et FCFA

**Fichiers :** `domain/.../search/convert/UnitTable.kt`, `UnitConverter.kt`, `CurrencyConverter.kt`, `ConversionSearchProvider.kt`, tests.

**Interfaces :** `object UnitConverter { fun parse(query: String): Conversion? }` (motif `<nombre> <unité> (en|to|in) <unité>`) ; `data class Conversion(val value: BigDecimal, val from: Unit, val to: Unit, val result: BigDecimal)`.

- [ ] **Tests** : `12 km en mi = 7,456` (3 décimales) ; `0 °C en °F = 32` ; `100 km/h en m/s = 27,778` ; `1 l en ml = 1000` ; `5 km en kg → null` *(point d'attention 3)* ; `50 € = 32 797,85 FCFA` ; `10000 fcfa en € = 15,24` ; `50 eur` et `50€` acceptés.
- [ ] Affichage au format français (`NumberFormat.getInstance(Locale.FRENCH)`, dans l'adaptateur UI). PASS, commit `feat: calculator, units and EUR/XOF in search`.

---

## PR 11 : Recherche, mots-clés et historique

### Tâche 11.1 : mots-clés

**Fichiers :** `domain/.../search/keywords/Keyword.kt`, `KeywordStore.kt`, `KeywordSearchProvider.kt` ; Room v3 (`search_keyword`, `search_history`, avec `y`, `m`, `w` insérés) ; `RoomKeywordStore` ; `ui/settings/KeywordsScreen.kt`. Tests : provider, contrat (fake + Room), `Migration2To3Test`.

**Interfaces :** `data class Keyword(val keyword: String, val template: String, val label: String, val kind: KeywordKind)` ; le modèle contient `{q}` remplacé par la requête encodée (`URLEncoder` dans l'adaptateur `IntentExternalActions.openUrl`).

- [ ] **Tests** : `"y lofi" gives YouTube result with query lofi` ; `"y" alone gives no keyword result` ; `unknown first word gives nothing` ; `keyword match is case insensitive` ; contrat CRUD ; migration conserve les données.
- [ ] PASS, commit.

### Tâche 11.2 : historique

**Fichiers :** `domain/.../search/history/SearchHistoryStore.kt`, `HistorySearchProvider.kt`, `RecordSearch.kt` ; `RoomSearchHistoryStore`. Tests.

- [ ] **Tests** : `empty query shows history newest first` ; `history disabled records nothing` ; `disabling history clears it` ; `duplicate entries are merged`.
- [ ] PASS, commit `feat: search keywords and history`.

---

## PR 12 : Recherche, contacts et réglages système

### Tâche 12.1 : contacts (opt-in)

**Fichiers :** `domain/.../search/contacts/Contact.kt`, `ContactsSource.kt`, `ContactSearchProvider.kt` (charge une fois à l'ouverture, puis filtre en mémoire) ; `adapter/system/ContactsContractSource.kt` ; `domain/.../permissions/PermissionStatus.kt` ; écran d'explication avant la demande. Tests.

- [ ] **Tests** : `provider loads contacts once per search session` ; `opt-in off returns nothing` ; `permission denied exposes denied state` ; actions `Appeler` → `ExternalActions.dial`, `Écrire` → `sms`.
- [ ] PASS, commit.

### Tâche 12.2 : réglages système (opt-in)

**Fichiers :** `domain/.../search/settings/SystemSettingEntry.kt` (`id`, `label`, `keywords`), `SystemSettingsCatalog.kt`, `SystemSettingSearchProvider.kt` ; `adapter/system/AndroidSettingsCatalog.kt` (~40 `Settings.ACTION_*` avec mots-clés français : « wifi », « bluetooth », « luminosité », « batterie », « son », « notifications »…). Tests.

- [ ] **Tests** : `"wi" finds Wi-Fi` ; `"lumi" finds Affichage` ; `every catalog action resolves on device` (Robolectric : chaque intent a un nom et un libellé non vides) ; `opt-in off returns nothing`.
- [ ] PASS, commit `feat: opt-in contacts and system settings search`.

**Checklist manuelle :** chaque réglage ouvert depuis la recherche s'ouvre bien sous One UI (noter ceux qui manquent).

---

## PR 13 : Pause consciente depuis Evenstar

### Tâche 13.1 : règles de délai et barrière

**Fichiers :** `domain/.../pause/PauseRule.kt`, `PauseEvent.kt`, `PauseRuleStore.kt`, `PauseEventStore.kt`, `PauseDelayPolicy.kt`, `PauseGate.kt`, `CompletePause.kt`, `PauseCounters.kt` ; fakes + contrats ; Room v4 (`pause_rule`, `pause_event`) + adaptateurs. Modifier `LaunchApp` (consulte `PauseGate`). Tests.

**Interfaces :**
- `object PauseDelayPolicy { fun delayFor(opensToday: Int, base: Duration): Duration }`.
- `class PauseGate(rules, events, settings, clock) { suspend fun check(key: AppKey): GateDecision }` ; `sealed interface GateDecision { data object Launch; data class ShowPause(val delay: Duration) }`.
- `LaunchApp` renvoie maintenant `LaunchResult` (`Launched` ou `PauseRequired(delay)`).
- `class CompletePause(events, reminder: PauseReminderScheduler?, clock) { suspend operator fun invoke(key, outcome, intention: String?, durationMinutes: Int?) }`.

- [ ] **Tests** :
  - `delay grows by 2 s per opening today` : base 5 s, 3 ouvertures → 11 s.
  - `delay is capped at 30 s`.
  - `opens are counted since local midnight` : ouverture à 23:59 hier ne compte pas aujourd'hui ; passage à l'heure d'été géré via `ZoneId` *(point d'attention 4)*.
  - `app without rule launches directly`.
  - `accepted session still running lets app through` (ouvert pour 10 min il y a 4 min → `Launch`).
  - `expired session asks again`.
  - `pause outside schedule launches directly`.
  - `gave up is counted`, `PauseCounters` : renoncements et ouvertures du jour.
- [ ] PASS, commit.

### Tâche 13.2 : surcouche de pause

**Fichiers :** `ui/pause/PauseViewModel.kt`, `PauseOverlay.kt`, `BreathingCircle.kt` (4 s / 4 s, INSPIRE/EXPIRE, cercle fixe si `Settings.Global.ANIMATOR_DURATION_SCALE == 0`), `IntentionStep.kt`, `DurationStep.kt` (5/10/20) ; `ui/settings/PauseSettingsScreen.kt` (choix des apps, délai de base, horaires, mention de la limite « seulement depuis Evenstar »). Tests : `PauseViewModelTest` (étapes, décompte avec temps virtuel), `PauseFlowTest` (Compose UI : appui sur favori sous pause → respiration → intention → durée → app lancée), captures.

- [ ] PASS, commit `feat: mindful pause from Evenstar`.

**Checklist manuelle :** pause sur Instagram ; délai qui grandit au fil des ouvertures ; « Supprimer les animations » de One UI → cercle fixe.

---

## PR 14 : Rappel de fin de pause

### Tâche 14.1 : programmation

**Fichiers :** `domain/.../pause/PauseReminderScheduler.kt` (port) + fake ; `adapter/pause/AlarmPauseReminder.kt` (`AlarmManager.setExactAndAllowWhileIdle`, `PendingIntent` vers `PauseReminderReceiver`) ; `PauseReminderReceiver.kt` (notification canal « Fin de session ») ; manifeste `USE_EXACT_ALARM`, `POST_NOTIFICATIONS`. Demande de `POST_NOTIFICATIONS` à l'activation de la pause dans les réglages (jamais pendant une pause). Tests.

- [ ] **Tests** : `opening for 10 min schedules reminder at now + 10 min` ; `giving up schedules nothing` ; `AlarmPauseReminderTest` (Robolectric `ShadowAlarmManager` : alarme exacte à la bonne heure) ; `receiver posts notification with app label`.
- [ ] PASS, commit `feat: end-of-session reminder`.

**Checklist manuelle :** session de 5 min → notification à l'heure même écran éteint ; vérifier que l'optimisation de batterie Samsung ne la retarde pas.

---

## PR 15 : Pause partout

### Tâche 15.1 : décision d'interception (domaine)

**Fichiers :** `domain/.../pause/ForegroundAppEvents.kt` (port), `ShouldInterceptForeground.kt`, `PauseOverlayLauncher.kt` (port), `RecentEvenstarLaunches.kt` (mémoire des lancements faits par Evenstar). Tests.

**Interfaces :** `class ShouldInterceptForeground(gate: PauseGate, recent: RecentEvenstarLaunches, settings: SettingsStore, clock) { suspend operator fun invoke(pkg: String): Boolean }` ; `RecentEvenstarLaunches.markLaunched(key)` est appelé par `LaunchApp`.

- [ ] **Tests** : `app with rule opened outside Evenstar is intercepted` ; `app launched by Evenstar within 2 s is not` ; `running session is not interrupted` ; `pauseEverywhere off never intercepts` ; `Evenstar itself and system UI are never intercepted` ; `same package repeated events trigger once`.
- [ ] PASS, commit.

### Tâche 15.2 : service d'accessibilité

**Fichiers :** `adapter/pause/PauseAccessibilityService.kt` (écoute `TYPE_WINDOW_STATE_CHANGED`, lit **uniquement** `event.packageName`) ; `res/xml/pause_accessibility.xml` (`canRetrieveWindowContent="false"`, `accessibilityEventTypes="typeWindowStateChanged"`, description en français) ; `adapter/pause/ActivityPauseOverlayLauncher.kt` (ouvre `MainActivity` avec l'extra `pause_for`, renoncer → accueil) ; `ui/settings/PauseEverywhereScreen.kt` (explication, bouton vers `Settings.ACTION_ACCESSIBILITY_SETTINGS`, état « service coupé »). Tests : `config forbids window content` (lecture du XML), `service forwards package only` (Robolectric), `MainActivity opens pause overlay for extra`.

- [ ] PASS, commit `feat: pause everywhere via accessibility service`.

**Checklist manuelle :** ouvrir l'app sous pause depuis une notification et depuis les apps récentes → pause d'Evenstar par-dessus ; renoncer → accueil ; vérifier après un redémarrage et 24 h que One UI n'a pas coupé le service.

---

## PR 16 : Aperçus de notifications

### Tâche 16.1 : domaine

**Fichiers :** `domain/.../notifications/NotificationItem.kt`, `NotificationFeed.kt`, `NotificationActions.kt`, `UrgencyClassifier.kt`, `AttachPreviews.kt` (associe les urgentes aux favoris). Tests.

**Interfaces :** `object UrgencyClassifier { fun isUrgent(item: NotificationItem): Boolean }` ; `class AttachPreviews { operator fun invoke(layout: HomeLayout, items: List<NotificationItem>): Map<AppKey, NotificationPreview> }`.

- [ ] **Tests** : `msg category is urgent` ; `call category is urgent` ; `conversation is urgent` ; `high importance is urgent` ; `promo low importance is not` ; `preview attaches latest urgent item to its favorite` ; `non favorite urgent items are not attached` ; `count of notifications per app for TalkBack`.
- [ ] PASS, commit.

### Tâche 16.2 : listener et affichage

**Fichiers :** `adapter/notifications/EvenstarNotificationListener.kt` (publie dans un `MutableStateFlow` partagé via `AppContainer`, mémoire seulement, `connected` sur `onListenerConnected/Disconnected`), `NotificationMapper.kt` (`StatusBarNotification` → `NotificationItem`) ; `ui/home/NotificationPreview.kt` ; écran d'opt-in. Tests : `NotificationMapperTest` (Robolectric), `listener disconnect sets connected false`, captures.

- [ ] « Effacer » → `cancelNotification(key)`. PASS, commit `feat: notification previews`.

---

## PR 17 : Résumé de 18:00 et réponse rapide

### Tâche 17.1 : résumé

**Fichiers :** `domain/.../notifications/SummaryPolicy.kt`, test ; `ui/notifications/SummarySheet.kt`.

**Interfaces :** `object SummaryPolicy { fun badge(items: List<NotificationItem>, now: LocalDateTime, summaryTime: LocalTime): SummaryBadge? }` ; `data class SummaryBadge(val time: LocalTime, val count: Int)`.

- [ ] **Tests** : `no badge before 18:00` ; `badge after 18:00 counts non urgent items` ; `no badge when zero non urgent` ; `custom summary time respected`.
- [ ] PASS, commit.

### Tâche 17.2 : réponse rapide

**Fichiers :** `NotificationActions.reply` dans l'adaptateur (`RemoteInput.addResultsToIntent` + `PendingIntent.send`) ; `ui/notifications/QuickReplyField.kt`. Tests : `reply fills remote input and sends` (Robolectric), `no remote input shows only Open`.

- [ ] PASS, commit `feat: 18:00 summary and quick reply`.

**Checklist manuelle :** réponse WhatsApp et SMS Samsung ; Gmail → seulement « Ouvrir ».

---

## PR 18 : Profils de favoris

### Tâche 18.1 : choix du profil actif

**Fichiers :** `domain/.../profiles/FavoriteProfile.kt`, `ProfileStore.kt`, `ActiveProfileResolver.kt` ; fake + contrat ; `RoomProfileStore`. Modifier `ObserveHomeLayout` (favoris du profil actif). Tests.

**Interfaces :** `class ActiveProfileResolver { fun resolve(profiles: List<FavoriteProfile>, now: LocalDateTime, manual: ManualProfileChoice?): FavoriteProfile }` ; `data class ManualProfileChoice(val profileId: Long, val madeInSlotStartingAt: LocalDateTime)`.

- [ ] **Tests** : `weekday morning picks Travail` ; `Soir 19:00–02:00 active at 01:00 next day` *(point d'attention 4)* ; `Week-end on Saturday` ; `no match falls back to default profile` ; `manual choice wins until next slot change` ; `manual choice expires at next slot`.
- [ ] PASS, commit.

### Tâche 18.2 : pastille et gestion

**Fichiers :** `ui/home/ProfileChip.kt`, `ui/profiles/ProfilesScreen.kt`, `ProfilesViewModel.kt`. Recalcul à chaque `ON_RESUME`. Tests UI, captures.

- [ ] PASS, commit `feat: favorite profiles`.

---

## PR 19 : Agenda

**Fichiers :** `domain/.../calendar/CalendarEvent.kt`, `CalendarSource.kt`, `NextEventLine.kt` (format « 14:30 · Dentiste ») ; `adapter/system/CalendarContractSource.kt` (`CalendarContract.Instances`, 24 h) ; `ui/home/AgendaLine.kt`. Manifeste `READ_CALENDAR`.

- [ ] **Tests** : `next event within 24 h shown` ; `event in 25 h hidden` ; `all-day event shown as "Aujourd'hui"` ; `permission denied hides line` ; `small screen hides line` (capture 360×640) ; `CalendarContractSourceTest` (Robolectric, fournisseur simulé).
- [ ] PASS, commit `feat: next calendar event on home`.

---

## PR 20 : Sauvegarde et import

### Tâche 20.1 : instantané et export

**Fichiers :** `domain/.../backup/BackupSnapshot.kt`, `ExportBackup.kt`, `BackupFile.kt` (port) ; `adapter/backup/BackupJsonCodec.kt` (DTO `@Serializable`, `schemaVersion = 1`), `SafBackupFile.kt` ; `ui/backup/BackupScreen.kt`, `BackupViewModel.kt`. Tests.

**Interfaces :** `data class BackupSnapshot(val settings: Settings, val profiles: List<FavoriteProfile>, val favorites: List<Favorite>, val pauseRules: List<PauseRule>, val keywords: List<Keyword>)` ; `interface BackupCodec { fun encode(s: BackupSnapshot): String; fun decode(json: String): DecodeResult }` (port déclaré dans le domaine, implémenté par `BackupJsonCodec`).

- [ ] **Tests** : `round trip keeps everything` ; `export excludes history, counters and notifications` (le JSON ne contient pas les clés `launch_event`, `search_history`) ; `suggested name is evenstar-2026-12-21.json`.
- [ ] PASS, commit.

### Tâche 20.2 : import

**Fichiers :** `domain/.../backup/PlanImport.kt`, `ApplyImport.kt`, `BackupWriter.kt` (port transactionnel, implémenté par `RoomBackupWriter` avec `withTransaction` + DataStore). Tests.

**Interfaces :** `sealed interface DecodeResult { data class Ok(val snapshot: BackupSnapshot); data class UnsupportedVersion(val version: Int); data object Corrupt }` ; `data class ImportPlan(val replaces: ReplaceSummary, val missingApps: Int)`.

- [ ] **Tests** *(point d'attention 5)* : `corrupt json gives Corrupt` ; `empty file gives Corrupt` ; `schemaVersion 2 gives UnsupportedVersion(2)` ; `missing apps are skipped and counted` ; `failure during apply leaves data unchanged` (writer qui lève après les favoris → favoris d'origine intacts).
- [ ] Écran : aperçu « Ceci remplacera 7 favoris, 3 profils… », confirmation, toast avec le nombre d'apps ignorées. PASS, commit `feat: backup export and import`.

---

## PR 21 : Premier lancement

**Fichiers :** `ui/onboarding/OnboardingScreen.kt` (4 écrans des maquettes), `OnboardingViewModel.kt` ; `adapter/system/RoleManagerHomeRole.requestIntent()` (`createRequestRoleIntent(ROLE_HOME)`) ; écran « Choisir l'écran par défaut » si refus. Modifier `MainActivity` (affiche l'onboarding tant que `onboardingDone == false`).

- [ ] **Tests** : `OnboardingViewModelTest.finishing sets onboardingDone` ; `role refused shows default chooser screen` ; `calendar step can be skipped` ; parcours Compose UI complet ; captures des 4 écrans.
- [ ] PASS, commit `feat: first launch onboarding`.

**Checklist manuelle :** effacer les données d'Evenstar, relancer, parcourir les 4 écrans, accepter le rôle.

---

## PR 22 : Finitions et release v1.0

**Fichiers :** `.github/workflows/ci.yml` (job `release` sur tag `v*` : `assembleRelease` signé, `gh release create` avec l'APK) ; `app/proguard-rules.pro` (R8 : règles kotlinx.serialization) ; `docs/checklist-v1.md` (recette complète).

- [ ] Relire toutes les captures Roborazzi face au prototype, corriger les écarts.
- [ ] Audit accessibilité : TalkBack sur l'accueil, le tiroir, la pause ; tailles de cible ; contrastes (`ContrastTest` étendu aux 2 thèmes × 4 accents).
- [ ] Mesurer le retour à l'accueil sur le S24 Ultra (`adb shell am start -W` + Perfetto) : objectif < 300 ms ; noter le résultat dans `docs/checklist-v1.md`.
- [ ] Test de migration de bout en bout : base v1 → dernière version, compteurs conservés.
- [ ] `versionCode = 1`, `versionName = "1.0.0"`, tag `v1.0.0`, vérifier l'APK dans les Releases.
- [ ] Commit `chore: release v1.0.0`.

---

## Auto-revue

- **Couverture de la spec** : accueil (5, 6, 19), tiroir (2, 4), recherche (9 à 12), notifications (16, 17), pause (13 à 15), profils (18), raccourcis (7), sauvegarde (20), thème et réglages (8), premier lancement (21), secours (3), permissions (au fil des PR, `INTERNET` vérifiée au PR 1), CI et signature (1, 22), accessibilité et performance (22, plus captures dans chaque PR).
- **À confirmer avec toi** : délai de base de la pause (5 s proposé, PR 8) ; apps du dock par défaut (PR 6) ; sens de `%` dans la calculatrice (pourcentage proposé, PR 10).
