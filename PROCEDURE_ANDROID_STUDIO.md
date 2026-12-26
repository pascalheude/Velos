# PROCÉDURE ANDROID STUDIO — VELOS

## 1. Prérequis

- Android Studio Rabbit 3 ou version ultérieure.
- JDK 17.
- Android SDK Platform 36 et Build Tools 36.0.0.
- Un téléphone Android 8.0 (API 26) ou supérieur pour les tests.

Le projet utilise :

- Gradle 9.6.0 via le wrapper inclus ;
- Android Gradle Plugin 9.5.3 ;
- `compileSdk 36` ;
- `targetSdk 36` ;
- `minSdk 26`.

## 2. Ouvrir le projet

1. Installer ou mettre à jour Android Studio Rabbit 3 ou supérieur.
2. Ouvrir Android Studio.
3. Dans l’écran d’accueil, choisir **Open**.
4. Sélectionner le dossier du dépôt cloné `Velos`, celui qui contient `settings.gradle`.
5. Laisser Android Studio synchroniser le projet avec Gradle.
6. Si la synchronisation ne démarre pas automatiquement, choisir **File > New > Sync Project with Gradle Files**.
7. Si Android Studio demande l’emplacement du SDK, choisir **Configure > SDK Manager**, installer la plateforme Android 36 et les Build Tools 36.0.0, puis indiquer ce dossier dans **File > Project Structure > SDK Location**.

## 3. Structure du projet

- `app/src/main/java/com/pascalheude/velos/` : code source Java modulaire.
- `app/src/main/res/` : layouts, couleurs, textes et drawable de l’application.
- `app/src/main/AndroidManifest.xml` : activités, service, permissions et type de service de premier plan.
- `app/build.gradle` : configuration du module application.
- `gradle/wrapper/` : wrapper Gradle inclus.
- `PROCEDURE_ANDROID_STUDIO.md` : cette procédure.

## 4. Compiler l’application

1. Dans Android Studio, ouvrir le panneau **Gradle**.
2. Développer **Velos > Tasks > build**.
3. Exécuter la tâche **assembleDebug**.
4. Vérifier que la build se termine sans erreur.
5. Retrouver l’APK dans :
   `app/build/outputs/apk/debug/app-debug.apk`.

En ligne de commande, depuis la racine du projet :

```bash
./gradlew :app:assembleDebug
```

Pour exécuter les tests unitaires :

```bash
./gradlew :app:testDebugUnitTest
```

## 5. Installer et configurer l’application sur le téléphone

1. Installer l’APK debug sur le téléphone.
2. Ouvrir **VELOS**.
3. Cliquer sur **Importer** et sélectionner le fichier `radars.csv`.
4. Attendre le message demandant de redémarrer l’application.
5. Fermer puis rouvrir **VELOS** pour charger la nouvelle base SQLite.
6. Ouvrir **Paramètres** et vérifier les cinq valeurs :
   - fréquence entre 1 et 4 Hz ;
   - temps de prévenance entre 15 et 90 s ;
   - vitesse maximale entre 150 et 200 km/h ;
   - couloir entre 0 et 100 m ;
   - temps de maintien entre 0 et 10 s.
7. Cliquer sur **Enregistrer**.

## 6. Autorisations nécessaires

1. Au premier démarrage, autoriser la localisation précise.
2. Sur Android 10 ou supérieur, autoriser aussi la localisation en arrière-plan pour continuer la détection pendant l’utilisation de Waze.
3. Sur Android 13 ou supérieur, autoriser les notifications pour le service de détection.
4. Au premier appui sur **Démarrer**, si la superposition n’est pas autorisée, ouvrir les réglages de superposition et autoriser **VELOS**.
5. Revenir dans **VELOS** et cliquer à nouveau sur **Démarrer**.

Les permissions de stockage sont déclarées pour les versions Android concernées, mais l’import utilise le sélecteur de fichiers du système et les paramètres sont enregistrés dans le stockage privé de l’application.

## 7. Utiliser la détection

1. Cliquer sur **Démarrer**.
2. Laisser **VELOS** en arrière-plan et ouvrir Waze ou une autre application.
3. Quand un radar est sélectionné sur la trajectoire, le bandeau noir à cadre blanc arrondi apparaît en haut de l’écran.
4. Le bandeau affiche la limite de vitesse, la vitesse actuelle, la distance et le type du radar, puis le sens sur la seconde ligne.
5. Cliquer sur **Arrêter** dans **VELOS** pour interrompre la détection et retirer le bandeau.

## 8. Générer un APK de release signé

1. Dans Android Studio, choisir **Build > Generate Signed Bundle / APK**.
2. Choisir **APK**.
3. Créer ou sélectionner un keystore de signature.
4. Choisir le variant **release**.
5. Lancer la génération.
6. Retrouver l’APK signé dans `app/build/outputs/apk/release/`.

## 9. Icônes

Les icônes fournies dans cette version sont des éléments génériques :

- l’icône de l’application est `app/src/main/res/drawable/ic_launcher.xml` ;
- le panneau de vitesse est dessiné dynamiquement par `SpeedLimitView`, pour toute vitesse entière, y compris `0` ;
- l’icône du type de radar est dessinée dynamiquement par `RadarTypeIconView` avec le numéro du type.

Ces éléments peuvent être remplacés par les icônes définitives sans modifier le moteur de détection.
