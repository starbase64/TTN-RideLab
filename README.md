# TTN RideLab 2.3

Die Oberfläche liegt in src/Dashboard.java, src/Ocean.java und src/Terrain.java. Die GPS- und Messlogik liegt wie in Version 2.2 kompiliert in basis/classes.dex vor. stub/Tacho.java dient nur der Kompilierung.

Mit JDK 17 oder 21 und Android Build Tools 35 unter Linux die Umgebungsvariablen ANDROID_JAR (android.jar der Plattform 35), BUILD_TOOLS (Verzeichnis der Build Tools) und SIGN_DIR (privater Ordner mit release.p12 und pass) setzen und bash build.sh aufrufen. Signaturmaterial ist nicht im Archiv enthalten. Eigene Schlüssel erzeugen eine abweichende Signatur.
