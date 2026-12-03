# Dépôt

Les applis Android de [VGioM](https://github.com/VGioM), installées et tenues à jour depuis leurs versions publiées sur GitHub. Sans compte, sans publicité, sans pistage.

<p>
<img src="docs/screenshots/liste.png" width="260" alt="Liste des applis et mises à jour">
<img src="docs/screenshots/detail.png" width="260" alt="Détail d'une appli">
<img src="docs/screenshots/reglages.png" width="260" alt="Réglages">
</p>

| | |
|---|---|
| 📦 **Toutes les applis** | Dépôt lit les dépôts Kotlin, Java ou Flutter des comptes GitHub suivis (à ajouter ou retirer dans les réglages) qui publient un APK : Fichiers, MéloDyx, Nuage, Pellicule… et toutes celles qui seront publiées plus tard, sans rien changer. |
| 🔄 **Mises à jour** | Version installée et dernière version côte à côte, « Mettre à jour » ou « Tout mettre à jour », nouveautés de chaque version. |
| 📊 **Progression** | Pourcentage et barre pendant le téléchargement, puis « Installation… » jusqu'à la confirmation d'Android. Annulable à tout moment. |
| ⚡ **En parallèle** | Jusqu'à 6 applis téléchargées en même temps (réglable de 1 à 6) ; chacune s'installe dès qu'elle est prête, Android les installant une par une. |
| 🤫 **Sans confirmation** | Une fois une appli installée par Dépôt, Android accepte ses mises à jour suivantes sans demander (Android 12 et plus). |
| 🌙 **En arrière-plan** | Vérification environ deux fois par jour ; en Wi-Fi, les mises à jour s'installent seules, les autres sont signalées par une notification. |
| 🧰 **Pratique** | Ouvrir, désinstaller, voir la version sur GitHub ; liste gardée hors connexion ; Dépôt se met lui-même à jour depuis sa propre liste. |
| ⏱️ **Vérifications espacées** | Délai réglable entre deux vérifications à la main (aucun, 5, 10 ou 15 s), pour ne pas atteindre la limite de GitHub. |
| 🪶 **Léger** | Une vérification ne relit que les dépôts qui ont changé : une seule demande à GitHub par compte suivi, au lieu d'une par appli. |
| 🔆 **Écran allumé** | Comme un GPS, l'écran reste allumé pendant les téléchargements et installations (réglable) ; la demande d'installation d'Android revient d'elle-même si on a quitté Dépôt. |

## Installer

Télécharge l'APK de la [dernière version](https://github.com/VGioM/Depot/releases/latest), ouvre-le et autorise l'installation. Sur GrapheneOS, laisse l'autorisation « Réseau » activée.

## Pour les applis publiées

Une appli apparaît dans Dépôt si son dépôt GitHub (public, en Kotlin, Java ou Flutter) a une release avec un fichier `.apk`. L'identifiant Android est lu dans `app/build.gradle.kts` ou `android/app/build.gradle(.kts)` (`applicationId`). Avec un APK par architecture, Dépôt choisit celui du téléphone (`…-arm64-v8a.apk`).

## Compiler

JDK 21, puis `./gradlew assembleDebug`. Publication : `scripts/release.sh x.y.z "notes"` (APK signé localement).

## Licence

GPL 3.0.
