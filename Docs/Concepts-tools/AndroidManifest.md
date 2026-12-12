# AndroidManifest.xml

<!-- TOC -->

- [AndroidManifest.xml](#androidmanifestxml)
  - [Ce este](#ce-este)
  - [Unde apare în proiect și ce se întâmplă la build](#unde-apare-în-proiect-și-ce-se-întâmplă-la-build)
  - [Cine îl citește și ce consecințe are](#cine-îl-citește-și-ce-consecințe-are)
  - [Structură tipică](#structură-tipică)
  - [Elemente și atribute frecvente](#elemente-și-atribute-frecvente)
    - [Rădăcina elementului manifest](#rădăcina-elementului-manifest)
    - [Permisiuni și cerințe de hardware](#permisiuni-și-cerințe-de-hardware)
    - [Blocul application](#blocul-application)
    - [Activity și intent-filter](#activity-și-intent-filter)
    - [Alte tipuri de componente](#alte-tipuri-de-componente)
    - [Elementul meta-data](#elementul-meta-data)
    - [Elementul queries (vizibilitate pachete)](#elementul-queries-vizibilitate-pachete)
  - [Exemplu minimal](#exemplu-minimal)
  - [Proiect demonstrativ în curs](#proiect-demonstrativ-în-curs)

<!-- /TOC -->

## Ce este

`AndroidManifest.xml` este fișierul XML din APK care **descrie aplicația față de platforma Android**: eticheta și iconița, componentele (Activity, Service, …), permisiunile cerute, eventual cerințele de hardware și metadatele folosite de biblioteci sau de sistem.

Consecința practică: o clasă Activity prezentă în cod, dar **absentă din manifest**, nu poate fi lansată de Android. Nu este o eroare de compilare — componenta rămâne necunoscută pentru PackageManager și pentru mecanismele de pornire.

## Unde apare în proiect și ce se întâmplă la build

În proiectele Gradle tipice, sursa principală este:

`app/src/main/AndroidManifest.xml`

La build, Gradle combină acest fișier cu manifeste din dependențe (dacă există) și îl include în APK. La instalare, sistemul citește conținutul și înregistrează aplicația: pachet, componente, permisiuni.

Identificatorul aplicației pe dispozitiv (`applicationId`) este definit de obicei în `build.gradle`. Tot acolo apar `minSdk`, `targetSdk` și `compileSdk`. Manifestul fixează **ce componente și ce drepturi** există; Gradle fixează **pentru ce niveluri de API** se compilează și se comportă aplicația.

## Cine îl citește și ce consecințe are

| Componentă | Moment | Efect |
|------------|--------|--------|
| Instrumentele de build (Gradle / aapt2) | Compilare, împachetare | Validează XML-ul, combină manifeste, includ rezultatul în APK. |
| PackageManager (pe dispozitiv) | Instalare și după | Ține evidența pachetului, a componentelor, a permisiunilor și a activității de tip launcher. |
| Sistemul de lansare (ActivityManager etc.) | Pornirea unei Activity, a unui service, a unui broadcast | Selectează componenta pe baza `intent-filter`, verifică `exported` și drepturile asociate. |
| Magazinul de aplicații (dacă e cazul) | Distribuție | Verifică, printre altele, permisiunile și compatibilitatea cu versiuni de Android. |

Aplicația, în timpul rulării obișnuite, **nu parsează** fișierul manifest din APK ca document XML. Conținutul a fost deja interpretat la instalare; politicile (permisiuni, componente exportate, intrări launcher) se aplică prin API-uri de sistem. **Excepție didactică:** o aplicație poate interoga **PackageManager** (`getPackageInfo`, `queryIntentActivities` etc.) pentru a afișa ce s-a înregistrat după îmbinarea manifestelor — exact ce face proiectul [01-ApplicationConfiguration](../../Concepts/01-ApplicationConfiguration/Readme.md).

## Structură tipică

```text
<manifest>
    <uses-permission ... />
    <uses-feature ... />
    <queries> ... </queries>          <!-- Android 11+, vizibilitate pachete -->

    <application ...>
        <activity ...>
            <intent-filter>...</intent-filter>
        </activity>
        <activity-alias ... />        <!-- intrare launcher alternativă -->
        <meta-data ... />
    </application>
</manifest>
```

## Elemente și atribute frecvente

### Rădăcina elementului manifest

Aici apar spațiile de nume XML ale elementului `<manifest>`:

- `xmlns:android` — atributele standard (`android:name`, `android:label`, …)
- `xmlns:tools` — atribute folosite la build (ex. `tools:targetApi`); nu sunt politici aplicate direct de runtime pe telefon

### Permisiuni și cerințe de hardware

| Element | Efect |
|---------|--------|
| `<uses-permission android:name="..." />` | Declară o permisiune cerută de aplicație (internet, cameră, locație etc.). Unele se acordă la instalare; altele, pe API 23+, necesită și confirmare la runtime. |
| `<uses-permission-sdk-23 android:name="..." />` | Permisiune declarată doar de la API 23 în sus (ex. notificări pe generații noi de API). |
| `<uses-feature android:name="..." android:required="..." />` | Leagă aplicația de un tip de hardware (cameră, GPS). Cu `required="false"`, instalarea pe dispozitive fără acel hardware rămâne posibilă; cu `required="true"`, magazinele pot filtra dispozitivele incompatibile. |

### Blocul application

Atribute care influențează prezentarea și comportamentul global al aplicației în elementul `<application>`:

| Atribut | Efect |
|---------|--------|
| `android:label` | Numele afișat (launcher, setări) |
| `android:icon` / `android:roundIcon` | Iconița |
| `android:theme` | Tema vizuală implicită |
| `android:allowBackup` | Dacă datele aplicației pot intra în backup-ul Android |
| `android:supportsRtl` | Dacă layout-urile țin cont de scrierea de la dreapta la stânga |

### Activity și intent-filter

Fiecare Activity lansabilă de sistem (sau din launcher) trebuie să apară ca element `<activity>`.

| Element / atribut | Efect |
|-------------------|--------|
| `android:name` | Clasa Activity (ex. `.MainActivity`, relativ la pachetul aplicației) |
| `android:exported` | Dacă componenta poate fi lansată din afara aplicației. Pentru ecranul din launcher, valoarea tipică este `true`. De la Android 12, componentele cu `intent-filter` trebuie să declare explicit `true` sau `false`. |
| `android:screenOrientation` | Orientare forțată (portret / peisaj) |
| `android:configChanges` | Schimbări de configurare pe care Activity le tratează fără recreare completă |
| `<intent-filter>` | Condițiile în care sistemul (sau altă aplicație) poate deschide componenta |

Perechea tipică pentru ecranul din launcher:

- `android.intent.action.MAIN`
- `android.intent.category.LAUNCHER`

Fără această pereche, aplicația se poate instala, dar **nu apare** în lista de pe ecranul principal.

`<activity-alias>` definește o **a doua intrare** în launcher (altă etichetă sau iconiță) care redirecționează către aceeași Activity țintă (`android:targetActivity`), util pentru lecții despre componente declarative fără clasă Java suplimentară.

### Alte tipuri de componente

La începutul cursului predomină Activity. În proiecte mai avansate apar și:

- `<service>` — execuție în fundal
- `<receiver>` — recepție de broadcast-uri
- `<provider>` — expunere de date către alte aplicații

Aceeași consecință: **componentă nedeclarată în manifest = necunoscută pentru Android**.

### Elementul meta-data

Perechi nume–valoare atașate la `<application>`, `<activity>` sau alte componente prin `<meta-data>`. Sunt incluse în APK la build; la instalare apar în `PackageManager`. Bibliotecile (ex. chei API pentru hărți) le citesc prin `PackageManager` sau prin `metaData` din `ApplicationInfo` / `ActivityInfo`. Nu sunt afișate utilizatorului în mod obișnuit.

### Elementul queries (vizibilitate pachete)

De la Android 11, lista completă de pachete instalate nu mai este vizibilă implicit pentru toate aplicațiile. Elementul `<queries>` declară ce interogări de pachete sau de intent-uri sunt permise (browsere pentru `https`, un anumit pachet precum Play Store etc.), astfel încât `PackageManager` să poată răspunde în limitele declarate.

## Exemplu minimal

Manifest pe modelul proiectului **hello_world**: o singură Activity de tip launcher.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:label="HelloWorld"
        android:theme="@style/Theme.AppCompat.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

Pentru aplicații care folosesc rețeaua sau camera, apar și elemente `<uses-permission>` (eventual `<uses-feature>`) deasupra lui `<application>`, pe aceeași schemă: componente declarate + filtre de intenție + drepturi asociate.

## Proiect demonstrativ în curs

Manifest **extins**, comentat în sursă, și aplicație care afișează raportul din **PackageManager** după instalare: [01-ApplicationConfiguration](../../Concepts/01-ApplicationConfiguration/Readme.md) (flux, structură proiect, compilare și instalare).
