# 07-ViewBinding

<!-- TOC -->

- [07-ViewBinding](#07-viewbinding)
  - [Concept](#concept)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
    - [Rotație: telefon vs butonul din emulator](#rotație-telefon-vs-butonul-din-emulator)
    - [Ieșire din aplicație și revenire](#ieșire-din-aplicație-și-revenire)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

Platforma Android **recrează** Activity-ul și **ierarhia de componente View** la schimbări de configurație (de ex. rotire) sau în alte situații descrise în [#02-Activity](../02-Activity): vechiul ecran și referințele la `View` nu mai sunt valabile. La fiecare `onCreate`, layout-ul se încarcă din nou prin `inflate`, iar controalele se leagă din nou. În [#06-EventHandling](../06-EventHandling) același pas folosește `findViewById`; aici, în acest proiect, același pas folosește **View Binding**: clase generate (`ActivityMainBinding`, `PanelStatsBinding` la `include`, `ItemActionRowBinding` pentru rânduri create prin `inflate`) cu câmpuri tipizate după `inflate`, nu o convenție „implicită” a platformei.

**ViewModel** (doar exemplu minim aici) păstrează `recreationCount` și textul din notă după rotire. **Rândurile efemere** adăugate cu butonul din ecran și contorul lor **nu** sunt în ViewModel — dispar la **recrearea** Activity (rotire înalt ↔ lat, nu la simpla ieșire din aplicație). Detaliile ViewModel sunt conceptul #10.

## Structură

Proiectul folosește View Binding.

```
07-ViewBinding/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/viewbinding/
        │   ├── BindingDemoViewModel.java
        │   └── MainActivity.java
        └── res/
            ├── layout/
            │   ├── activity_main.xml
            │   ├── item_action_row.xml
            │   └── panel_stats.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/07-ViewBinding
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

În câmpul de text se scrie o notă, se apasă „Adauga rand efemer” de câteva ori, apoi dispozitivul se rotește. Nota și `recreationCount` rămân (ViewModel); rândurile și contorul efemer se resetează, iar raportul arată un nou `onCreate` cu binding recreat prin `inflate`.

### Rotație: telefon vs butonul din emulator

Android recreează Activity (și odată cu ea ierarhia de componente View și binding-ul) când se schimbă forma utilă a ecranului (**înalt ↔ lat**). Pe un **telefon**, înclinarea tipică produce această trecere (portrait ↔ landscape).

**Butonul Rotate din bara emulatorului nu emulează gestul „am înclinat telefonul”.** El rotește display-ul virtual din 90° în 90° (0° / 90° / 180° / 270°). Unele pași rămân tot „lat” sau tot „înalt”: aceleași dimensiuni, aceeași clasă de orientation → **Activity nu se recreează**, `recreationCount` și rândurile efemere rămân neschimbate. Următorul pas care trece clar înalt ↔ lat declanșează recrearea și efectele descrise mai sus.

Detaliile despre ciclul de viață la rotație apar în [#02-Activity](../02-Activity). Pentru această lecție: butonul Rotate se apasă până apare trecerea portrait ↔ landscape; verificarea se face pe raportul de pe ecran (`recreationCount`, dispariția rândurilor efemere).

### Ieșire din aplicație și revenire

Trecerea la o altă aplicație (Home, Recent Apps, lansarea altui APK) pune de obicei Activity-ul în `onPause` / `onStop`. **Procesul rămâne în memorie**, aceeași instanță de Activity și aceeași ierarhie de componente View rămân intacte: rândurile efemere **se păstrează**, iar `onCreate` **nu** se apelează din nou. Pe emulator, cu memorie generoasă, sistemul rareori omoară procesul în fundal; pe un telefon încărcat, procesul poate fi distrus, iar la revenire totul se reconstruiește (rândurile efemere dispar, ViewModel-ul legat de Activity se recreează doar dacă procesul a murit — în practică, pentru demo, contrastul clar rămâne **rotirea** înalt ↔ lat).

Rândurile efemere dispar când Activity-ul **se recreează**, nu când aplicația doar iese din prim-plan.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
