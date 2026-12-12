# 09-JsonSerialization

<!-- TOC -->

- [09-JsonSerialization](#09-jsonserialization)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **JSON serializare/deserializare** (concept #9): același document JSON din **`res/raw/sample.json`** este interpretat în două moduri — manual cu **`org.json.JSONObject`** / **`JSONArray`**, apoi cu **Gson** pe un POJO **`SampleCourse`** (`fromJson`, `toJson` round-trip). Logica didactică este în **`JsonSerializationLab`**; **`MainActivity`** citește resursa raw și afișează raportul.

Nu se folosește rețeaua (vezi **#08-HttpClient** pentru JSON obținut prin HTTP).

## Structură

```
09-JsonSerialization/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/jsonserialization/
        │   ├── JsonSerializationLab.java
        │   ├── SampleCourse.java
        │   └── MainActivity.java
        └── res/
            ├── raw/sample.json
            ├── layout/activity_main.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/09-JsonSerialization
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

Deschideți aplicația — raportul apare imediat, fără internet.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
