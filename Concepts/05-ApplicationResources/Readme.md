# 05-ApplicationResources

<!-- TOC -->

- [05-ApplicationResources](#05-applicationresources)
  - [Concept](#concept)
    - [Resursele aplicației](#resursele-aplicației)
    - [Clasa `R`](#clasa-r)
    - [Calificatori și `values-ro`](#calificatori-și-values-ro)
    - [Stiluri și teme](#stiluri-și-teme)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează conceptul **Application resources** din sesiunea 2: arborul `res/`, clasa generată `R`, tipurile uzuale de resurse (șiruri, plurals, string-array, culori, dimensiuni, drawables, stiluri și teme) și selecția pe baza calificatorilor de configurație (exemplu: `values-ro`). Conținutul didactic principal se află în `res/`. Ecranul afișează resursele ca elemente de interfață (text, imagini, culori, dimensiuni), nu ca un jurnal tehnic. `MainActivity` actualizează forma de plural și completează lista din `string-array`. Manifestul rămâne minimal.

### Resursele aplicației

În Android, valorile care definesc aspectul și textele interfeței — șiruri, imagini, culori, dimensiuni, layout-uri, stiluri — se declară ca **resurse** în directorul `res/`, nu ca literale împrăștiate în cod. Fiecare tip de resursă are un subdirector convențional (`values/`, `drawable/`, `layout/`, `xml/` ș.a.). La compilare, sistemul de build indexează aceste fișiere și le împachetează în APK; la rulare, framework-ul le rezolvă în funcție de configurația dispozitivului (limbă, densitate, orientare).

Această separare permite ca aceeași logică Java să afișeze texte și aspecte diferite fără modificarea surselor, doar prin adăugarea de variante de resurse.

### Clasa `R`

La fiecare compilare, Android generează clasa `R` (în pachetul aplicației), cu constante întregi pe tipuri: `R.string.…`, `R.drawable.…`, `R.layout.…`, `R.color.…`, `R.dimen.…`, `R.style.…`, `R.id.…`. Codul și XML-ul se referă la resurse prin aceste identificatoare; `Resources` (obținut de obicei prin `getResources()` pe un `Context`) întoarce valoarea concretă pentru configurația curentă.

Pe ecran, referințele apar ca conținut vizibil: titlu și subtitrare din `@string`, iconiță și fundal din `@drawable`, eșantioane din `@color`, spațieri și mărimi din `@dimen`, aspectul titlurilor din `@style`, forma de plural prin `getQuantityString`, iar lista de API-uri din `R.array.api_levels`.

### Calificatori și `values-ro`

Directoarele de resurse pot purta **calificatori** în nume (`values-ro`, `drawable-hdpi`, `layout-land` ș.a.). Când există mai multe variante pentru aceeași cheie, sistemul alege varianta care se potrivește cel mai bine cu configurația curentă.

În acest proiect, `values/strings.xml` conține textele implicite (engleză), iar `values-ro/strings.xml` aceleași chei în română. La o configurație de limbă română, titlurile, subtitrarea și formele de plural provin din `values-ro`; eticheta din launcher folosește același `app_name`.

### Stiluri și teme

Un **stil** grupează atribute de `View` sub un nume reutilizabil (`TextAppearance.ResourcePreview` în demo). O **temă** este un stil aplicat la nivelul aplicației sau al unei Activity (`Theme.ApplicationResources` în manifest) și stabilește culori și atribute implicite pentru întreaga ierarhie vizuală.

## Structură

```
05-ApplicationResources/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/appresources/
        │   └── MainActivity.java
        └── res/
            ├── drawable/
            │   ├── bg_panel.xml
            │   ├── bg_swatch_bordered.xml
            │   └── ic_badge.xml
            ├── layout/
            │   └── activity_main.xml
            ├── values/
            │   ├── colors.xml
            │   ├── dimens.xml
            │   ├── strings.xml
            │   ├── styles.xml
            │   └── themes.xml
            ├── values-ro/
            │   └── strings.xml
            └── xml/
                └── locales_config.xml
```

## Compilare, instalare și rulare

Presupune JDK 17 sau mai nou, Gradle-ul din ghidul de instrumente, `ANDROID_HOME` și platforma **android-36** cu **build-tools**.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/05-ApplicationResources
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

Deschideți **Application Resources** din launcher. Pe ecran apar resursele ca interfață: panou cu drawable și text stilizat, eșantioane de culoare, caption pentru dimensiuni, contor de plural și lista din string-array. Linia de locale arată configurația activă.

Pentru calificatorul **`values-ro`**, limba dispozitivului (sau a aplicației) se setează pe **română**, apoi aplicația se repornește: textele vizibile provin din `values-ro/strings.xml`.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
