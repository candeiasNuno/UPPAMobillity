# UPPA Mobility — Compilation, Execution, Tests et Notes

Ce fichier regroupe les commandes nécessaires pour compiler, exécuter et tester le projet **UPPA Mobility** (L3 TOO, 2026-2027).
Auteurs : 
- Candeias Nuno
- Gayraud Romain

## Prérequis

- **Java** : JDK 21+ (testé avec JDK 25).
- **Dépendances** (dans le dossier `lib/`) :
  - `junit-platform-console-standalone-1.14.5.jar`
  - `sqlite-jdbc-3.55.0.0.jar`
- **Outils optionnels** : `make`, `sqlite3`

## Differentes facon de compile : 
- **Makefile** : On a cree un fichier Makefile pour facilite la compilation et gagne du temps
- **javac** : Compilation de base

## Fichier a compile : 
- Main.java : Comporte 1 scenario qui se charge/sauvegarde sur un fichie .txt `stationsTp7.txt`
- MainJdb.java : Comporte le meme scenario qui se cherge/sauvegarde sur un fichier .db `mobility_demo.db`.
  C'est notre base de donnees en local
- test : Tous les test J-Unit

## Note Scenario: 
 - Pour rejouer le scénario initial à l'identique, supprimez `stationsTp7.txt` (mode texte) ou `mobility_demo.db` (mode SQLite) avant de relancer.
 - Cela permettra de ne jamais vide 1 station de velo. Sinon le scenaio se lancera pas si 1 des 2 staions est vide.

## Note Affichage Base de Donnees:
- Je vous conseille d'installe l'extension "SQLite Viewer" sur vscode.
- Cela vous permettra d'ouvrir notre fichier `mobility_demo.db` et d'y voir les tables de notre BD


## 1. Via le `Makefile` (recommandé)

```bash
# Compiler les sources principales dans bin/
make compile

# Lancer la démonstration en mode fichier texte (Main -> stationsTp7.txt)
make run

# Lancer la démonstration en mode base de données SQLite (MainJdb -> mobility_demo.db)
make run-jdbc

# Compiler et exécuter les tests JDBC (JUnit 5)
make test-jdbc

# Nettoyer le dossier de compilation (bin/)
make clean
```

## 2. Compilation et exécution directes avec `javac` / `java` (sans `make`)

### Compilation des sources principales

```bash
mkdir -p bin
javac -d bin -sourcepath src -cp "lib/*" $(find src -name '*.java' ! -path 'src/mobility/test/*')
```

### Exécution des deux points d'entrée

**Mode fichier texte (`stationsTp7.txt`) :**

```bash
java --enable-native-access=ALL-UNNAMED -cp "bin:lib/sqlite-jdbc-3.55.0.0.jar" Main
```

**Mode base de données SQLite (`mobility_demo.db`) :**

```bash
java --enable-native-access=ALL-UNNAMED -cp "bin:lib/sqlite-jdbc-3.55.0.0.jar" MainJdb
```

## 3. Compilation et lancement de tous les tests JUnit 5

```bash
# Compiler les classes de test
javac -d bin -sourcepath src \
  -cp "bin:lib/junit-platform-console-standalone-1.14.5.jar:lib/sqlite-jdbc-3.55.0.0.jar" \
  $(find src/mobility/test -name '*.java')

# Exécuter l'ensemble de la suite JUnit 5
java --enable-native-access=ALL-UNNAMED \
  -jar lib/junit-platform-console-standalone-1.14.5.jar execute \
  --class-path "bin:lib/sqlite-jdbc-3.55.0.0.jar" \
  --scan-class-path
