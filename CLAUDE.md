# Evenstar Launcher

Launcher Android personnel (Kotlin, Jetpack Compose), cible Samsung S24 Ultra. Toutes les données restent sur l'appareil.

- **Spec (référence du code)** : [docs/spec-technique.md](docs/spec-technique.md). Noms de types, ports, constantes : on les prend là, on n'en invente pas.
- **Plan (22 PR)** : [docs/plan-implementation.md](docs/plan-implementation.md). Lire la tâche en cours avant de coder.

## Architecture (Clean Architecture + DIP)

- `:domain` : Kotlin pur. Entités, règles, cas d'usage, ports. Seule dépendance : `kotlinx-coroutines-core`. Jamais `android.*`, `androidx.*`, Room ni Compose.
- `:app` : adaptateurs (système, Room, DataStore, fichiers), ViewModels, Compose, services Android.
- Les dépendances pointent vers le domaine. Un cas d'usage reçoit ses ports par constructeur et ne crée jamais d'adaptateur.
- Seule la racine de composition `AppContainer` connaît les classes concrètes. Pas de Hilt/Koin.
- Un port seulement pour un accès extérieur (système, stockage, horloge). Pas d'interface pour du code interne au domaine.
- Règle : si un test du domaine a besoin de Robolectric, il manque un port.

## TDD

Rouge → vert → refactor, sans exception pour le domaine et les adaptateurs.

1. Test du cas d'usage avec des fakes (`domain/src/testFixtures/.../fakes/`).
2. Implémentation minimale.
3. Port avec adaptateur réel → contrat abstrait `XxxContract` (`testFixtures/.../contracts/`), exécuté contre le fake (`:domain/test`) et contre l'adaptateur (`:app/test`, Robolectric).
4. Écran en dernier : ViewModel (Turbine), puis Compose UI Test et Roborazzi.

Ordre dans un PR : domaine → contrats → adaptateurs → ViewModel → écran.

## Clean Code

- Un cas d'usage = une classe, `operator fun invoke`.
- Aucun nombre magique : toute constante chiffrée vient de `EvenstarRules`. Constantes visuelles dans `EvenstarDimens`.
- Tout texte affiché est en français, dans `strings.xml`.
- Noms explicites, fonctions courtes, pas de code « pour plus tard ».

## Contraintes dures

- Pas de permission `INTERNET` (test sur le manifeste). Pas de bibliothèque tierce à l'exécution.
- Pas de Navigation Compose ni WorkManager.
- Aucun accès disque sur le fil principal (`StrictMode` en debug).
- `minSdk 35`, `compileSdk`/`targetSdk 37`, JDK 21 partout (Robolectric l'exige pour l'API 37 ; `minSdk 35` garantit les API Java 21 à l'exécution). Paquet `app.evenstar`, `applicationId` `app.evenstar.launcher`.
- Une seule clé de signature pour tous les APK. Ne jamais la changer.

## Workflow

- **Un PR = un incrément fonctionnel** : CI verte et APK installable qui apporte quelque chose de visible sur le téléphone.
- Branche `feat/NN-nom-court` depuis `main`. Titre du PR : `[NN] Nom`. Fusion en squash.
- Corps du PR : objectif, ce que les tests couvrent, checklist manuelle S24 Ultra, captures Roborazzi modifiées.
- Commits : `feat:`, `test:`, `refactor:`, `chore:`, `ci:`, `docs:`.

## Commandes

| But | Commande |
|---|---|
| Tests domaine | `./gradlew :domain:test` |
| Tests app | `./gradlew :app:testDebugUnitTest` |
| Captures | `./gradlew :app:verifyRoborazziDebug` (`recordRoborazziDebug` pour les mettre à jour) |
| Style | `./gradlew ktlintCheck lint` |
| APK | `./gradlew :app:assembleDebug` |

Avant de dire qu'une tâche est finie, ces commandes doivent passer.
