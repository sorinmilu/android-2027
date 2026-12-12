# 06-EventHandling

<!-- TOC -->

- [06-EventHandling](#06-eventhandling)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **Event handling** din sesiunea 2: **ascultători de evenimente** și **callback-uri** pe `View`. Manifestul, tema și layout-urile sunt minime; lecția este în `MainActivity`, care încarcă șablonul `panel_event.xml` în `panelContainer` prin `LayoutInflater.inflate`, adaugă controale în cod și le leagă de `OnClickListener`, `OnLongClickListener`, `OnCheckedChangeListener`, `TextWatcher` și `OnTouchListener`. Un buton din `activity_main.xml` folosește `android:onClick` pentru contrast cu legarea din Java.

## Structură

```
06-EventHandling/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/eventhandling/
        │   └── MainActivity.java
        └── res/
            ├── layout/
            │   ├── activity_main.xml
            │   └── panel_event.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/06-EventHandling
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

Deschideți aplicația: apăsați butoanele, comutați switch-ul, scrieți în câmpul de text, atingeți zona gri. Jurnalul din partea de sus listează fiecare callback cu oră. Butonul de la baza ecranului demonstrează `onDeclaredInXmlClick` declarat în XML.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
