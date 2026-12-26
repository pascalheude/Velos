# Journal des modifications

## [Non publié]

### Ajouté
- Ajout de tests JUnit pour les calculs géodésiques, la détection des radars et la validation des paramètres.
- Ajout du workflow GitHub Actions Android CI pour compiler l’APK debug et exécuter les tests unitaires.

### Modifié
- Mise à jour du wrapper Gradle vers 9.6.0 et d’Android Gradle Plugin vers 9.5.3.
- Mise à jour des actions GitHub vers `actions/checkout@v7` et `actions/setup-java@v6`.
- Limitation du déclencheur `push` de la CI à `main` pour éviter les exécutions dupliquées sur les branches de PR.

### Corrigé
- Renommage de la ressource `import` en `button_import`, car `import` est un mot réservé Java.
