# 12-Fragment

<!-- TOC -->

- [12-Fragment](#12-fragment)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **Fragment** și **ciclul său de viață**: `Fragment`, `FragmentManager`, în special `onCreateView` și `onDestroyView`. `MainActivity` găzduiește un container și conduce tranzacții manuale (**Add** / **Replace** / **Remove**). `DemoFragment` construiește UI-ul programatic în `onCreateView` și scrie fiecare callback în jurnalul de pe ecran și în Logcat (tag `ORLIKO_12`).

Un Fragment este o porțiune de ecran cu ciclu de viață propriu, legat de Activity-ul gazdă. `FragmentManager` ține evidența Fragment-elor și aplică tranzacțiile. `onCreateView` creează ierarhia de componente View a Fragment-ului; `onDestroyView` o eliberează — de exemplu la **Remove**, la **Replace** (instanța veche) sau când Activity-ul se recreează la rotație, iar apoi `onCreateView` rulează din nou pentru același Fragment păstrat în `FragmentManager`.

Spre deosebire de [#13-Navigation](../13-Navigation), aici **nu** apare Navigation Component: navigarea este o secvență explicită de `beginTransaction().add|replace|remove(...).commit()`.

## Structură

```
12-Fragment/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/fragment/
        │   ├── DemoFragment.java
        │   └── MainActivity.java
        └── res/
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/12-Fragment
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

Se deschide **Fragment Lifecycle** din launcher. **Add** plasează Fragment-ul în container; **Replace** îl înlocuiește cu o instanță nouă (se văd `onDestroyView` / `onDestroy` pe cel vechi, apoi crearea celui nou); **Remove** îl scoate. Rotirea **înalt ↔ lat** (vezi notele despre emulator din [#02-Activity](../02-Activity)) recreează view-ul Fragment-ului dacă acesta era deja adăugat. Filtru Logcat:

```bash
adb logcat -s ORLIKO_12:I
```

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
