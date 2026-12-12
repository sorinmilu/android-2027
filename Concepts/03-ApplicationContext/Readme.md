# 03-ApplicationContext

<!-- TOC -->

- [03-ApplicationContext](#03-applicationcontext)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează conceptul **Application context** din sesiunea 2: clasa `Context` și diferența dintre contextul unei **Activity** și contextul la nivel de **Application**. Manifestul declară explicit clasa `ContextDemoApplication`. `MainActivity` construiește un raport pe ecran (și mesaje în Logcat, tag `ORLIKO_03`) cu identitatea contextelor, pachetul, resursele, căile de stocare, serviciile de sistem și alte API-uri accesibile prin `Context`.

Relația dintre Context, Activity și Application este o improvizație, nu un model curat de polimorfism. Într-o ierarhie corectă, dacă două clase extind același părinte (Context), ele ar trebui să fie interschimbabile; în Android însă, tipul comun ascunde două lucruri incompatibile — o fereastră vizuală (Activity) și întregul proces (Application) — astfel încât compilatorul permite amestecul lor, dar aplicația crapă la rulare (când afișezi un dialog cu contextul aplicației) sau blochează memoria (memory leak, când reții un ecran închis).

Această scurtătură a fost introdusă între 2005 și 2008 de echipa originală Android (condusă de Andy Rubin și arhitecți precum Dianne Hackborn) pentru Android 1.0, când telefoanele aveau 64–128 MB RAM și fiecare clasă suplimentară consuma memorie prețioasă. În loc să separe curat rolurile în două tipuri distincte, au înghesuit totul într-o singură clasă-umbrelă (Context), lăsând pe umerii programatorului grija de a ști pe ascuns ce tip concret se află în spatele ei.


## Structură

Proiect Gradle cu un singur modul `app`, fără `gradlew`. UI programatic, fără layout XML.

```
03-ApplicationContext/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/applicationcontext/
        │   ├── ContextDemoApplication.java
        │   └── MainActivity.java
        └── res/
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

Presupune JDK 17 sau mai nou, Gradle-ul din ghidul de instrumente, `ANDROID_HOME` și platforma **android-36** cu **build-tools**.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/03-ApplicationContext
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

Deschideți **Application Context** din launcher. Pentru mesajele de la pornirea procesului:

```bash
adb logcat -s ORLIKO_03:I
```

Alternativ: Android Studio, **Run** pe modulul `app`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
