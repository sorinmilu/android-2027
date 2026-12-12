# 04-ViewsAndLayouts

<!-- TOC -->

- [04-ViewsAndLayouts](#04-viewsandlayouts)
  - [Concept](#concept)
    - [View](#view)
    - [Layout (ViewGroup)](#layout-viewgroup)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează conceptul **Views and layouts** din sesiunea 2: ierarhia `View` / `ViewGroup`, resursa de tip layout și poziționarea prin `ConstraintLayout`. Fișierul didactic principal este `activity_main.xml`. `MainActivity` încarcă layout-ul prin `setContentView` și afișează în `infoFromCode` lista elementelor subordonate ale rădăcinii (`ViewGroup#getChildCount()`, `getChildAt`). Manifestul și codul Java rămân minime.

### View

În Android, orice element vizibil pe ecran este o instanță a clasei `View` (sau a unei subclase). Un `View` ocupă un dreptunghi pe ecran, desenează conținut (text, imagine, culoare) și poate primi evenimente de interacțiune (atingere, focus). Subclasele uzuale — `TextView`, `ImageView`, `Button`, `EditText` — specializează desenul și comportamentul, păstrând același contract de bază: măsurare, aranjare, desen.

Clasa `View` însăși poate apărea direct în XML (exemplu aici, separatorul `divider`): un dreptunghi fără text, folosit ca linie sau spațiu vizual.

### Layout (ViewGroup)

Un layout este un `ViewGroup`: un `View` care conține alte `View`-uri (elemente subordonate) și decide unde și cât de mari apar acestea pe ecran. Elementele subordonate pot fi la rândul lor `ViewGroup`-uri, astfel încât interfața formează o ierarhie de componente View. Rădăcina ierarhiei pentru o Activity se declară de obicei într-un fișier XML din `res/layout/` și se leagă de ecran prin `setContentView(R.layout.…)`.

`LinearLayout` aranjează elementele subordonate pe o singură axă (orizontală sau verticală). `ConstraintLayout` poziționează fiecare element subordonat prin constrângeri față de containerul care îl conține, față de alte elemente de pe același nivel, față de linii-ghid (`Guideline`), bariere (`Barrier`) sau lanțuri (`chain`). În demo, rădăcina este un `ConstraintLayout`; panoul din dreapta este un `LinearLayout` imbricat.

Layout-ul XML descrie structura și relațiile de poziționare; la rulare, sistemul construiește din XML ierarhia de componente `View` (operația `inflate`) și o atașează ferestrei Activity.

## Structură

```
04-ViewsAndLayouts/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/viewslayouts/
        │   └── MainActivity.java
        └── res/
            ├── drawable/ic_sample.xml
            ├── layout/activity_main.xml
            └── values/
                ├── colors.xml
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

Presupune JDK 17 sau mai nou, Gradle-ul din ghidul de instrumente, `ANDROID_HOME` și platforma **android-36** cu **build-tools**.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/04-ViewsAndLayouts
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

Deschideți **Views si Layouts** din launcher. Pe ecran apar elementele din `activity_main.xml`; zona monospace listează tipurile și id-urile elementelor subordonate direct ale `ConstraintLayout`-ului rădăcină.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
