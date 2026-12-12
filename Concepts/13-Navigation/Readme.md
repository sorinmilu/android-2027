# 13-Navigation

<!-- TOC -->

- [13-Navigation](#13-navigation)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **Navigation** (concept #13): **Navigation Component**, **`NavController`**, graful `nav_graph.xml` și legarea **BottomNavigationView** prin `NavigationUI.setupWithNavController`. Destinațiile sunt fragmente declarate în XML; `MainActivity` găzduiește **NavHostFragment** și afișează destinția curentă. Spre deosebire de conceptul #12 (`FragmentManager` / tranzacții manuale), aici navigarea este declarată în graf și orchestrată de **NavController**.

## Structură

```
13-Navigation/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/navigation/
        │   ├── AltNavFragment.java
        │   ├── HomeNavFragment.java
        │   └── MainActivity.java
        └── res/
            ├── layout/
            │   ├── activity_main.xml
            │   ├── fragment_alt_nav.xml
            │   └── fragment_home_nav.xml
            ├── menu/bottom_nav_menu.xml
            ├── navigation/nav_graph.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/13-Navigation
gradle build
```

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

Dacă doriți să porniți emulatorul în starea lui inițială, rulați comanda:

```bash
emulator -avd medium_phone -wipe-data &
```

Instalarea țintește explicit serialul ales cu `-s`. Exemplu pentru emulator, respectiv pentru telefonul din listă:

```bash
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s ZY224F8Q2G install -r app/build/outputs/apk/debug/app-debug.apk
```

Comutați între **Acasa** și **Alternativ** în bara de jos; raportul NavController se actualizează. Logcat: tag `ORLIKO_13`. Back poate reveni la destinația anterioară în graf.

Alternativ: Android Studio, **Run** pe modulul `app`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
