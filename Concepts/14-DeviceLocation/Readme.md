# 14-DeviceLocation

<!-- TOC -->

- [14-DeviceLocation](#14-devicelocation)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **Device location (no map)** (concept #14): **`FusedLocationProviderClient`**, apel **`getCurrentLocation`**, revenire la **`getLastLocation`** dacă este nevoie, și afișarea obiectului **`Location`** (latitudine, longitudine, acuratețe). Nu folosește hartă (conceptele #32–#33 din sesiunea Photo Map). Permisiunea `ACCESS_FINE_LOCATION` este cerută prin **`ActivityResultContracts.RequestPermission`** — lecția completă despre permisiuni este conceptul #28.

## Structură

```
14-DeviceLocation/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/devicelocation/
        │   └── MainActivity.java
        └── res/
            ├── layout/activity_main.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/14-DeviceLocation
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

Pe emulator: **Extended controls → Location** și setați coordonate. Acordați permisiunea la prima rulare, apoi **Citeste locatia**.

Alternativ: Android Studio, **Run** pe modulul `app`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
