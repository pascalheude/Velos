# VELOS

Application Android privée de détection des radars de vitesse, écrite en Java.

## Compilation

Ouvrir le projet dans Android Studio Rabbit 3 ou supérieur, puis exécuter la tâche Gradle `:app:assembleDebug`.

En ligne de commande :

```bash
./gradlew :app:assembleDebug
```

La procédure complète d’installation, de configuration des permissions et de fabrication de l’APK signé est disponible dans [PROCEDURE_ANDROID_STUDIO.md](PROCEDURE_ANDROID_STUDIO.md).

## Configuration

- `compileSdk 36`
- `targetSdk 36`
- `minSdk 26`
- Java 17
- Gradle 8.14.3
- Android Gradle Plugin 8.13.0
