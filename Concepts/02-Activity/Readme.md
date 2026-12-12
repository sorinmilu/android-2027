# 02-Activity

<!-- TOC -->

- [02-Activity](#02-activity)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
    - [Rotație: telefon vs butonul din emulator](#rotație-telefon-vs-butonul-din-emulator)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația este un exemplu minimal dedicat conceptului **Activity** (și secvenței de **lifecycle**) din sesiunea 2. `AndroidManifest.xml` declară doar o activitate principală; tot codul este concentrat în `MainActivity`, care suprascrie callback-urile standard de ciclu de viață, le înregistrează în **Logcat** (tag `ORLIKO_02`) și le afișează într-un jurnal pe ecran, astfel încât tranzițiile (pornire, Home, revenire, rotație, închidere) să poată fi observate live.

## Structură

Proiect Gradle cu un singur modul `app`, fără `gradlew`. Nu există layout XML: UI-ul este construit în `onCreate`. Manifestul este minim.

```
02-Activity/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/activity/
        │   └── MainActivity.java
        └── res/
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

Presupune JDK 17 sau mai nou, Gradle-ul din ghidul de instrumente, `ANDROID_HOME` setat către SDK-ul Android și platforma **android-36** plus **build-tools** instalate.

Din directorul proiectului:

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/02-Activity
gradle build
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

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

Rulare: deschideți **Activity Lifecycle** din launcher. Pentru a declanșa evenimente suplimentare: rotați dispozitivul, apăsați Home și reveniți, sau folosiți butonul **Inchide**. În paralel, filtrați Logcat după tag-ul `ORLIKO_02`:

```bash
adb logcat -s ORLIKO_02:I
```

### Rotație: telefon vs butonul din emulator

Android recreează Activity când se schimbă forma utilă a ecranului (**înalt ↔ lat**): atunci se schimbă configurația (orientation / screen size) și apar `onPause` … `onDestroy`, apoi `onCreate` cu `savedInstanceState`.

Pe un **telefon**, înclinarea tipică face exact asta (portrait ↔ landscape).

**Butonul Rotate din bara emulatorului nu emulează gestul „am înclinat telefonul”.** El schimbă rotația display-ului virtual din 90° în 90° (0° / 90° / 180° / 270°). Unele pași sunt tot „lat” (landscape pe o parte → landscape pe cealaltă) sau tot „înalt”: aceleași dimensiuni, aceeași clasă de orientation → **Activity nu e distrusă**, Logcat poate rămâne gol (cel mult `onWindowFocusChanged`). Următorul click care chiar trece înalt ↔ lat va arăta ciclul complet.

Regulile Activity sunt aceleași pe device și pe emulator; diferă controlul: pe emulator e o scurtătură pe unghiul display-ului, nu o simulare completă a senzorului + auto-rotate. Pentru lecție: apăsați Rotate până vedeți trecerea clară portrait ↔ landscape; verificați în Logcat, nu doar pe jurnalul de pe ecran (la recreate buffer-ul din Activity e unul nou).

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
- [Activitate (Activity)](../../Docs/Concepts-tools/Activity.md)
- [Ciclul de viață](../../Docs/Concepts-tools/lifecycle.md)

