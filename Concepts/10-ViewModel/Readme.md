# 10-ViewModel

<!-- TOC -->

- [10-ViewModel](#10-viewmodel)
  - [Concept](#concept)
    - [Ideea ViewModel](#ideea-viewmodel)
    - [Arhitectură (roluri)](#arhitectură-roluri)
    - [Trei locuri pentru stare (în acest demo)](#trei-locuri-pentru-stare-în-acest-demo)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Aplicația ilustrează **ViewModel** și **ViewModelProvider**: starea `score` și nota din `EditText` sunt în `CounterLessonViewModel` și **supraviețuiesc** recreării Activity la rotire (vezi [#02-Activity](../02-Activity)). `bundleTally` este salvat manual în **`onSaveInstanceState`** și restaurat din `Bundle` — același efect la rotire, alt mecanism. `ephemeralClicks` există doar ca **câmp în Activity** și **se pierde** la rotire. UI-ul se actualizează manual în cod (fără LiveData — concept #11). În [#07-ViewBinding](../07-ViewBinding) apare deja un ViewModel minimal; aici este lecția dedicată.

### Ideea ViewModel

La o schimbare de configurație (de exemplu rotirea ecranului), platforma **distruge** instanța curentă de Activity și creează una nouă: ierarhia de componente View și câmpurile din Activity se pierd. Datele de care ecranul are nevoie după recreare — scor, text din notă, rezultate deja încărcate — nu aparțin „ferestrei” care dispare, ci **stării ecranului** pe durata sesiunii vizibile.

`ViewModel` este containerul AndroidX pentru această stare: un obiect legat de **owner** (Activity sau Fragment) care **supraviețuiește recreării** owner-ului, dar se eliberează când owner-ul se termină definitiv (închidere, finish) sau când procesul moare. ViewModel-ul **nu** înlocuiește baza de date și **nu** păstrează referințe la `View`, `Activity` sau `Context` de tip Activity (ar bloca eliberarea memoriei).

### Arhitectură (roluri)

Separarea tipică pe ecran:

| Rol | Responsabilitate |
| --- | --- |
| **Activity / Fragment** | Ciclul de viață al ferestrei, `inflate` / binding, evenimente UI, afișarea stării pe ecran |
| **ViewModel** | Starea și logica asociată ecranului care trebuie să rămână peste recreare; se obține prin `ViewModelProvider` |
| **View / layout** | Prezentare; se reconstruiește la fiecare `onCreate` |

`ViewModelProvider(this).get(CounterLessonViewModel.class)` întoarce **aceeași instanță** de `CounterLessonViewModel` pentru același owner cât timp acesta există logic: după rotire, noul `onCreate` primește obiectul vechi, nu unul gol. Contorul `activityOnCreateCount` din demo crește la fiecare `onCreate`, tocmai pentru a arăta că Activity-ul e nou, iar ViewModel-ul e același.

### Trei locuri pentru stare (în acest demo)

1. **ViewModel** (`score`, `note`) — rămân după rotire, fără cod manual de salvare.
2. **`Bundle` / `onSaveInstanceState`** (`bundleTally`) — rămân după rotire prin serializare în `Bundle`; util și când procesul e omorât și sistemul recreează Activity cu starea salvată (ViewModel-ul din memorie, în schimb, se pierde la moartea procesului).
3. **Câmp pe Activity** (`ephemeralClicks`) — doar pentru instanța curentă; la recreare revine la 0.

## Structură

```
10-ViewModel/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/viewmodel/
        │   ├── CounterLessonViewModel.java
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
cd android-2027/Concepts/10-ViewModel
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

Valorile se modifică pe ecran, dispozitivul se rotește (trecere clară **înalt ↔ lat**; vezi notele despre emulator din [#02-Activity](../02-Activity) și [#07-ViewBinding](../07-ViewBinding)), apoi raportul se verifică: ViewModel și Bundle păstrează datele, `ephemeralClicks` revine la 0.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
