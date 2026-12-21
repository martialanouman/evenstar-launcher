# Evenstar Launcher

Launcher Android personnel (Kotlin, Jetpack Compose). Spec : [docs/spec-technique.md](docs/spec-technique.md), plan : [docs/plan-implementation.md](docs/plan-implementation.md).

## Compiler

Prérequis : JDK 17 ou plus pour lancer Gradle (le JDK 21 du build est téléchargé tout seul), SDK Android avec la plateforme 37.

```sh
./gradlew :app:assembleDebug   # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew ktlintCheck lint :domain:test :app:verifyRoborazziDebug
./gradlew :app:recordRoborazziDebug   # met à jour les captures après un changement visuel voulu
```

## Installer

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Puis Réglages > Applications > Applications par défaut > Écran d'accueil > Evenstar. Garder le launcher Samsung installé en secours.

## Signer

Tous les APK (debug compris) sont signés avec **une seule clé**. En changer oblige à désinstaller Evenstar, donc à perdre favoris et compteurs.

1. Générer la clé une fois, hors du dépôt :
   ```sh
   keytool -genkeypair -v -keystore evenstar.jks -alias evenstar -keyalg RSA -keysize 4096 -validity 36500
   ```
2. En garder une copie hors de GitHub (gestionnaire de mots de passe).
3. La déclarer dans les secrets du dépôt :
   ```sh
   base64 -i evenstar.jks | gh secret set SIGNING_KEYSTORE_B64
   gh secret set SIGNING_STORE_PASSWORD
   gh secret set SIGNING_KEY_ALIAS --body evenstar
   gh secret set SIGNING_KEY_PASSWORD
   ```
4. En local, exporter `SIGNING_KEYSTORE_PATH`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` et `SIGNING_KEY_PASSWORD` avant de compiler.

Sans ces variables, le build utilise la clé debug de la machine. Un tel APK ne pourra pas être mis à jour par un APK signé avec la vraie clé : ne pas l'installer sur le téléphone.
