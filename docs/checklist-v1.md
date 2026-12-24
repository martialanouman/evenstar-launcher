# Recette v1.0.0 (S24 Ultra)

APK : `app-release.apk` de la CI (R8, clé Evenstar). À cocher avant le tag `v1.0.0`.

## Automatique (CI)

- [x] Tests domaine, adaptateurs, ViewModels et écrans ; captures Roborazzi relues face au prototype à chaque PR.
- [x] Contrastes : texte des favoris et accents sur 2 thèmes × 4 accents, chaque fond, toute la journée (`ContrastTest`).
- [x] Migration de bout en bout : base v1 → dernière version, compteurs de lancement conservés (`MigrationV1ToLatestTest`).
- [x] Pas de permission `INTERNET` ; R8 garde la base, les services et le récepteur.

## Performance

Retour à l'accueil depuis une autre app, objectif < 300 ms :

```
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME
```

| Mesure | TotalTime |
|---|---|
| 1 | 57 ms (HOT, S24 Ultra, APK release) |
| 2 | 61 ms (HOT) |
| 3 | 39 ms (HOT) |

## Parcours

- [ ] Premier lancement : 4 écrans, demande du rôle d'accueil, favoris choisis visibles.
- [ ] Accueil : horloge, favoris, aperçus de notifications, profil actif.
- [ ] Tiroir : lettres, rampe A-Z, appui long (infos, désinstaller, favori).
- [ ] Recherche : apps, contacts, calculatrice, mots-clés, historique.
- [ ] Pause consciente : respiration, intention, « Pause partout ».
- [ ] Résumé de 18:00 et réponse rapide.
- [ ] Agenda, profils de favoris, réglages (thème, accent, fond, taille du texte).
- [ ] Sauvegarde : export puis import, aperçu avant import.
- [ ] Mode secours après un plantage.

## Accessibilité (TalkBack)

- [ ] Accueil : chaque favori lu avec son nombre de notifications.
- [ ] Tiroir : sections et apps lues dans l'ordre, appui long accessible.
- [ ] Pause : mots de respiration et boutons lus.
- [ ] Interrupteurs des réglages annoncés comme « interrupteur ».
- [ ] Taille du texte Android au maximum : rien de coupé sur l'accueil.
