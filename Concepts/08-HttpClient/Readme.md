# 08-HttpClient

<!-- TOC -->

- [08-HttpClient](#08-httpclient)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **HTTP client** (concept #8): biblioteca **OkHttp**. Conținutul didactic principal este clasa `OkHttpTextClient`: construirea unui `Request` GET către `https://httpbin.org/robots.txt`, apelul sincron `client.newCall(request).execute()`, citirea răspunsului (`Response`, cod HTTP, antet `Content-Type`) și a corpului ca **text** prin `response.body().string()`. Manifestul, layout-ul și `MainActivity` sunt minime.

Apelul de rețea rulează pe un thread de fundal; rezultatul este afișat cu `runOnUiThread`. Aceeași aplicație acoperă partea de **execuție rețea** din conceptul #8 (împreună cu OkHttp); codul clientului rămâne centrul didactic.

## Structură

```
08-HttpClient/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/httpclient/
        │   ├── HttpTextResult.java
        │   ├── MainActivity.java
        │   └── OkHttpTextClient.java
        └── res/
            ├── layout/activity_main.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/08-HttpClient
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

Dispozitivul sau emulatorul trebuie să aibă acces la internet. Deschideți aplicația și apăsați **Descarca text (GET)**; corpul `robots.txt` apare în zona de jos, iar statusul arată rezumatul cererii și răspunsului.

Alternativ: Android Studio, **Run** pe modulul `app`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
