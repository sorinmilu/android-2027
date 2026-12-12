# 17-Accelerometer

<!-- TOC -->

- [17-Accelerometer](#17-accelerometer)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **Accelerometer (elementary)** (concept #17): **`SensorManager`**, **`SensorEventListener`**, **`SensorEvent`** și **`Sensor.TYPE_ACCELEROMETER`**. Valorile **x, y, z** (m/s²) și **`timestamp`** (nanosecunde, timp de eveniment senzor) se actualizează pe ecran cât timp activitatea este în **onResume**. La **onPause** ascultătorul este dezînregistrat (economie baterie).

Nu există listă de senzori, grafice sau alte tipuri (giroscop, magnetometru) — acestea apar în sesiunea Weather (**#46** descoperire, **#47** evenimente în profunzime, **#48+** alte senzori).

## Structură

```
17-Accelerometer/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/accelerometer/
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
cd android-2027/Concepts/17-Accelerometer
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

Inclinați telefonul sau lăsați-l pe masă; observați axa Z ~ 9.8 m/s² când e așezat plat. Apăsați Home — valorile nu se mai actualizează până reveniți în aplicație.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
