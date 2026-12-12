# 01-ApplicationConfiguration

<!-- TOC -->

- [01-ApplicationConfiguration](#01-applicationconfiguration)
  - [Concept](#concept)
  - [Flux (acest proiect)](#flux-acest-proiect)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **configurarea aplicației** prin `AndroidManifest.xml`: permisiuni, caracteristici, blocul `<application>`, activități, `activity-alias`, `<meta-data>`, `<queries>` și alte intrări didactice. La pornire, `MainActivity` citește prin `PackageManager` ce s-a înregistrat după îmbinarea manifestelor la instalare și afișează raportul pe ecran — complementar observației din documentația teoretică că, în mod obișnuit, aplicația nu reîncarcă XML-ul manifestului la fiecare rulare.

**Cadru teoretic (definiții, tabele de elemente, exemplu minimal hello_world):** [AndroidManifest.xml](../../Docs/Concepts-tools/AndroidManifest.md).

## Flux (acest proiect)

```mermaid
flowchart TD
  A[Instalare pe dispozitiv] --> B{Pornire din launcher}
  B -->|MAIN + LAUNCHER| C[MainActivity]
  B -->|MAIN + LAUNCHER pe alias| D[MainActivityAlias]
  D -->|targetActivity| C
  C --> E[onCreate]
  E --> F[buildManifestReport]
  F --> G[PackageManager.getPackageInfo<br/>activitati, permisiuni, meta-data, ...]
  G --> H[Text derulabil pe ecran]
  C -.->|configChanges declarat| I[Rotire / limba / uiMode:<br/>aceeasi instanta + onConfigurationChanged]
  C -.->|fara configChanges| J[Sistemul distruge Activity<br/>si creeaza una noua]
```

Pe lângă intrarea principală din launcher, manifestul declară un **`activity-alias`** (a doua iconiță, același ecran) și un **deep link** (`manifestdemo://info`) pe `MainActivity`; atributele `configChanges` pe Activity permit observarea recreării versus `onConfigurationChanged` la rotire.

## Structură

Proiect Gradle cu un singur modul `app`. Codul Java este redus la `MainActivity`; restul resurselor există pentru că manifestul le referă (șiruri, temă, iconițe launcher, reguli XML).

```
01-ApplicationConfiguration/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/applicationconfiguration/
        │   └── MainActivity.java
        └── res/
            ├── drawable/ic_launcher.png
            ├── drawable/ic_launcher_round.png
            ├── values/strings.xml
            ├── values/themes.xml
            └── xml/
                ├── backup_rules.xml
                ├── data_extraction_rules.xml
                ├── locales_config.xml
                └── network_security_config.xml
```

Fișierul didactic principal pentru manifest este `app/src/main/AndroidManifest.xml` (comentarii în XML); pentru parcurgerea elementelor în ordinea din tabelele teoretice, se folosește [AndroidManifest.xml](../../Docs/Concepts-tools/AndroidManifest.md).

## Compilare, instalare și rulare

Presupune JDK 17 sau mai nou, Gradle-ul din ghidul de instrumente, `ANDROID_HOME` setat către SDK-ul Android și platforma **android-36** plus **build-tools** instalate.

Din directorul proiectului:

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/01-ApplicationConfiguration
gradle build
```

APK-ul rezultat este `app/build/outputs/apk/debug/app-debug.apk`.

Se inspectează dispozitivele conectate (emulatoare și telefoane):

```bash
adb devices
```

Exemplu de ieșire cu un emulator și un telefon:

```
List of devices attached
emulator-5554	device
ZY224F8Q2G	device
```

Dacă lista este goală, se listează AVD-urile disponibile, se pornește emulatorul cu un nume explicit din acea listă (exemplu: `medium_phone`), se așteaptă pornirea completă, apoi se reapelează `adb devices` pentru serialul atribuit (de obicei `emulator-5554`):

```bash
emulator -list-avds
emulator -avd medium_phone &
adb devices
```

Pentru pornirea emulatorului de pe imaginea inițială (date de utilizator resetate):

```bash
emulator -avd medium_phone -wipe-data &
```

Instalarea țintește explicit serialul ales cu `-s`. Exemplu pentru emulator, respectiv pentru telefonul din listă:

```bash
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s ZY224F8Q2G install -r app/build/outputs/apk/debug/app-debug.apk
```

În launcher apar **Manifest Demo** și **Alias Manifest Demo**; ecranul afișează raportul generat din manifestul instalat.

Alternativ: proiectul se deschide în Android Studio și se folosește **Run** pe modulul `app`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
- [AndroidManifest.xml](../../Docs/Concepts-tools/AndroidManifest.md)

