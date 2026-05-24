# LAB 16 : Service Chronomètre Java (Foreground & Bound Service)

Ce projet est une application Android développée entièrement en **Java** qui illustre la mise en œuvre et le cycle de vie des **Services** Android. Elle combine un **Foreground Service** pour assurer la persistance de l'exécution et un **Bound Service** pour une communication bidirectionnelle en temps réel avec l'activité.

<img width="373" height="833" alt="image" src="https://github.com/user-attachments/assets/1a60d6df-8559-45dc-9d7f-9539b7a3dc6b" />

---

## Fonctionnalités

1. **Foreground Service (Service de Premier Plan) :**
   - Assure la continuité du chronomètre même lorsque l'application est fermée ou mise en arrière-plan.
   - Affiche une notification persistante (obligatoire depuis Android 8.0 / API 26+) indiquant le temps écoulé.
   - Supporte le type de service `dataSync` requis par Android 14+ (API 34+).

2. **Bound Service (Service Lié) :**
   - Permet à l'activité (`MainActivity`) de s'attacher au service pour récupérer l'état actuel et s'abonner aux mises à jour du timer.
   - Synchronise l'affichage à la reconnexion (ex: lors d'une rotation d'écran).

3. **Mise à Jour en Temps Réel (Bonus) :**
   - Utilise une interface de callback pour rafraîchir le `TextView` de l'activité à chaque seconde sans dépendre de BroadcastReceivers lourds.

4. **Interface Graphique Premium :**
   - Design moderne avec un fond dégradé ardoise/indigo.
   - Compteur de temps centré dans un conteneur au style *glassmorphism*.
   - Boutons Material 3 stylisés pour démarrer et arrêter le service.

---

## Structure du Projet

Les fichiers principaux modifiés ou créés sont :

* **[AndroidManifest.xml](file:///c:/Users/HP%20PRO/AndroidStudioProjects/LAB_16_SAS_Houda/app/src/main/AndroidManifest.xml) :** Déclarations des permissions (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`, `POST_NOTIFICATIONS`) et déclaration du service.
* **[ChronometreService.java](file:///c:/Users/HP%20PRO/AndroidStudioProjects/LAB_16_SAS_Houda/app/src/main/java/com/example/lab_16_sas_houda/ChronometreService.java) :** Logique du chronomètre, gestion du cycle de vie du service (`onStartCommand`, `onBind`, `onDestroy`), exécution en tâche de fond et notification persistante.
* **[MainActivity.java](file:///c:/Users/HP%20PRO/AndroidStudioProjects/LAB_16_SAS_Houda/app/src/main/java/com/example/lab_16_sas_houda/MainActivity.java) :** Demande de permission dynamique (Android 13+), liaison avec le service (`ServiceConnection`), écoute du callback et mise à jour de l'affichage.
* **[activity_main.xml](file:///c:/Users/HP%20PRO/AndroidStudioProjects/LAB_16_SAS_Houda/app/src/main/res/layout/activity_main.xml) :** Layout de l'interface utilisateur.
* **[colors.xml](file:///c:/Users/HP%20PRO/AndroidStudioProjects/LAB_16_SAS_Houda/app/src/main/res/values/colors.xml) :** Palette de couleurs premium.

---

## Instructions d'Installation et d'Exécution

### Prérequis
- **Android Studio** (Koala ou plus récent recommandé).
- **JDK 11** ou supérieur.
- Un émulateur ou appareil physique avec **API 24** au minimum (API 26+ recommandé pour les notifications de Foreground Service).

### Compilation et Lancement
1. Ouvrez le projet dans Android Studio :
   `File -> Open -> Sélectionner LAB_16_SAS_Houda`
2. Compilez le projet via le terminal Gradle de votre choix :
   ```bash
   .\gradlew assembleDebug
   ```
3. Exécutez l'application sur votre appareil de test.

---

## Concepts Clés Illustrés

### 1. Démarrage vs Liaison
L'application utilise une approche mixte :
- `startForegroundService()` permet au service de vivre indépendamment du cycle de vie des activités.
- `bindService()` permet à l'activité de s'y connecter pour une communication directe.

### 2. Permissions Android 13+ & 14+
- **Post Notifications (API 33+) :** L'utilisateur doit accepter explicitement la réception des notifications pour que la notification persistante s'affiche.
- **Service Type (API 34+) :** Le service est typé `dataSync` dans le Manifest et nécessite l'autorisation associée `FOREGROUND_SERVICE_DATA_SYNC`.
