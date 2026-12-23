# TTN RideLab

[TTN-RideLab-2.16.apk](https://github.com/starbase64/TTN-RideLab/releases/download/v2.16/TTN-RideLab-2.16.apk) · [Änderungsprotokoll](CHANGELOG.md)

[English](#english) · [Deutsch](#deutsch)

## English

TTN RideLab is an Android GPS speedometer for testing e-scooters and bicycles. It shows speed, road gradient and GPS reception. Record an acceleration or braking run, then compare two vehicles on the same distance axis.

**Language:** The app reads the first language in Android’s system language list. German (including German as used in Austria and Switzerland) selects German. Every other language selects English.

**Getting started**

1. Mount the phone in portrait orientation with its right edge facing the right side of the vehicle. Allow precise location access.
2. Hold the vehicle upright and still on level ground, then tap **Calibrate on level ground**.
3. Choose an acceleration or brake test and tap **Start**. After the run, scroll below the map to save it or load a reference run. You can also export the elevation profile and map as a PNG or the GPS route as KML.

**Build on Linux:** Use JDK 17 or 21, Bash, `zip`, Android SDK Platform 35 and Android Build Tools 35. Set `ANDROID_JAR` to the platform’s `android.jar`, `BUILD_TOOLS` to the build-tools directory and `SIGN_DIR` to a private directory containing `release.p12` and its password file `pass`. Run `bash build.sh` from the repository root. The signed APK is written to `../TTN-RideLab-2.4.apk`. Updating an existing installation requires the same signing key.

**Project layout:** The dashboard and charts are in `src/Dashboard.java`, `src/Ocean.java` and `src/Terrain.java`. As in version 2.2, the GPS and measurement logic ships as compiled bytecode in `basis/classes.dex`. The build uses `stub/Tacho.java` only during compilation. Signing credentials are kept outside the repository.

## Deutsch

TTN RideLab ist ein Android-GPS-Tacho für E-Scooter- und Fahrradtests. Die App zeigt Geschwindigkeit, Steigung und GPS-Empfang. Du kannst einen Beschleunigungs- oder Bremstest aufzeichnen und anschließend zwei Fahrzeuge über dieselbe Streckenachse vergleichen.

**Sprache:** Die App liest die erste Sprache in der Android-Systemsprachenliste aus. Bei Deutsch (auch in Österreich und der Schweiz) erscheint die Oberfläche auf Deutsch. Bei jeder anderen Systemsprache erscheint sie auf Englisch.

**Erste Fahrt**

1. Montiere das Handy im Hochformat mit der rechten Handykante zur rechten Fahrzeugseite. Erlaube den Zugriff auf den genauen Standort.
2. Halte das Fahrzeug auf ebener Fläche aufrecht und ruhig. Tippe auf **Auf ebener Fläche nullen**.
3. Wähle den Beschleunigungs- oder Bremstest und tippe auf **Start**. Nach der Fahrt kannst du unter der Karte den Lauf speichern oder einen Referenzlauf laden. Streckenprofil und Karte lassen sich zusammen als PNG exportieren, die GPS-Spur als KML.

**Unter Linux bauen:** Du brauchst JDK 17 oder 21, Bash, `zip`, Android SDK Platform 35 und Android Build Tools 35. Setze `ANDROID_JAR` auf die `android.jar` der Plattform, `BUILD_TOOLS` auf das Build-Tools-Verzeichnis und `SIGN_DIR` auf einen privaten Ordner mit `release.p12` und der Passwortdatei `pass`. Führe im Projektverzeichnis `bash build.sh` aus. Die signierte APK liegt anschließend unter `../TTN-RideLab-2.4.apk`. Für ein Update einer vorhandenen Installation wird derselbe Signierschlüssel benötigt.

**Projektaufbau:** Die Oberfläche und die Diagramme liegen in `src/Dashboard.java`, `src/Ocean.java` und `src/Terrain.java`. Die GPS- und Messlogik liegt wie in Version 2.2 als kompilierter Bytecode in `basis/classes.dex` vor. `stub/Tacho.java` dient nur der Kompilierung. Die Signierdaten werden außerhalb des Repositorys aufbewahrt.

## Version 2.4

Unter Testläufe steuert eine zweite Taste denselben Test wie der Tacho. „Stoppen & speichern“ beendet den aktiven Lauf und öffnet bei vorhandenen Messpunkten den Speicherdialog. Jeden Test vor dem Wechsel zum nächsten speichern. Die separat installierbare Test-APK trägt den Namen „TTN RideLab 2.4“ und verwendet einen eigenen App-Speicher.

The Runs section mirrors the main test control. Stop & save ends an active run before opening the existing save flow. Save each run before switching tests. The standalone test build installs beside the original app.
