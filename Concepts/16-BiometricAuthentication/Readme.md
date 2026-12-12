# 16-BiometricAuthentication

<!-- TOC -->

- [16-BiometricAuthentication](#16-biometricauthentication)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **Biometric authentication** (concept #16): **`BiometricManager.canAuthenticate`** (verificare disponibilitate) și **`BiometricPrompt`** cu **`AuthenticationCallback`**. Jurnalul pe ecran înregistrează codul `canAuthenticate`, apoi evenimentele `onAuthenticationSucceeded`, `onAuthenticationFailed` și `onAuthenticationError`. Nu implementează criptografie sau stocare de secrete — doar fluxul UI biometric.

Folosește **`BIOMETRIC_STRONG`**. Pe emulator: **Settings → Security → Fingerprint** (sau echivalent) pentru a înregistra o amprentă înainte de test.

## Structură

```
16-BiometricAuthentication/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/biometric/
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
cd android-2027/Concepts/16-BiometricAuthentication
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

Apăsați **Autentificare biometrica** și urmați dialogul sistem.

Alternativ: Android Studio, **Run** pe modulul `app`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
