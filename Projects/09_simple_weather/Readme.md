# Simple Weather — variantă minimală

<!-- TOC -->

- [Simple Weather — variantă minimală](#simple-weather-variantă-minimală)
  - [Scop didactic](#scop-didactic)
  - [Structura fișierelor](#structura-fișierelor)
  - [Ce rămâne în MainActivity](#ce-rămâne-în-mainactivity)
  - [Ce rămâne separat](#ce-rămâne-separat)
  - [Comparație cu 08\_weather](#comparație-cu-08_weather)
  - [Dependențe](#dependențe)
  - [Configurare](#configurare)
  - [Documentație detaliată](#documentație-detaliată)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

Proiectul reprezintă varianta minimală a aplicației de vreme din [08_weather](../08_weather/Readme.md): aceeași idee funcțională (prognoză OpenWeatherMap, listă pe zile, ecran de detaliu), cu logica concentrată în puține clase, pentru contrast arhitectural.


## Scop didactic

Arhitectura pe multe clase din `08_weather` poate părea „supra-inginată” la prima vedere. Acest proiect arată ce se întâmplă când aproape toată logica se plasează în `MainActivity`: aplicația rămâne funcțională, însă citirea, testarea și modificarea pe componente individuale devin dificile.

## Structura fișierelor

```
simple_weather/
├── app/
│   ├── src/main/
│   │   ├── java/ro/makore/simple_weather/
│   │   │   ├── MainActivity.java
│   │   │   └── WeatherDetailActivity.java
│   │   ├── res/layout/
│   │   │   ├── activity_main.xml
│   │   │   ├── activity_weather_detail.xml
│   │   │   └── item_weather.xml
│   │   ├── assets/api_key.json
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Ce rămâne în MainActivity

În `MainActivity` apar, inline, responsabilități care în `08_weather` sunt clase distincte:

- apeluri HTTP către OpenWeatherMap (echivalent `WeatherAPI`);
- parsarea JSON și gruparea pe zile (echivalent `WeatherParser` / modele);
- adaptorul pentru `RecyclerView` (clasă interioară);
- persistența orașului selectat (`SharedPreferences`);
- fluxul GPS / ultima locație cunoscută, cu timeout și fallback.

## Ce rămâne separat

Platforma Android impune totuși câteva separări:

- **`WeatherDetailActivity`** — fiecare ecran lansabil este o Activity distinctă;
- **`RecyclerView.Adapter`** — clasa abstractă trebuie extinsă (aici ca tip interior);
- **layout-uri XML** — interfața rămâne declarativă, în afara fișierelor Java.

## Comparație cu 08_weather

| Aspect | 08_weather | 09_simple_weather |
| --- | --- | --- |
| Fișiere Java | multe clase pe pachete (`api`, `parser`, `model`, `adapter`, `util`, `dialog`) | două clase în același pachet |
| Separarea responsabilităților | o clasă, un rol | logică amestecată în `MainActivity` |
| Testare pe componente | posibilă pe API, parser, adaptor | dificilă fără extragere prealabilă |
| GPS și oraș curent | `LocationService` / utilitare dedicate | flux GPS inline în `MainActivity` |
| Grafice MPAndroidChart, dialog de adăugare locație, spinner complex | prezente | absente sau simplificate |

Comparația detaliată, inclusiv diagrame de pornire și discuții de proiectare, se află în [docs/architecture_comparison.md](docs/architecture_comparison.md). Pentru motivația arhitecturii pe componente din varianta „profesională”, vezi [../08_weather/docs/Architecture.md](../08_weather/docs/Architecture.md).

## Dependențe

Dependențele rămân reduse față de `08_weather`, dar includ totuși ce este necesar pentru rețea, JSON, listă și locație:

```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'androidx.recyclerview:recyclerview:1.3.0'
implementation 'androidx.cardview:cardview:1.0.0'
implementation 'com.google.android.material:material:1.9.0'
implementation 'com.squareup.okhttp3:okhttp:4.10.0'
implementation 'com.google.code.gson:gson:2.8.8'
implementation 'com.google.android.gms:play-services-location:21.0.1'
```

## Configurare

1. Cheia OpenWeatherMap se plasează în `simple_weather/app/src/main/assets/api_key.json`.
2. Proiectul Gradle se deschide din directorul `simple_weather/`.
3. După sincronizarea dependențelor, aplicația se rulează pe emulator sau pe dispozitiv fizic (`adb devices`, apoi instalare pe serialul ales).

## Documentație detaliată

- [docs/MainActivity.java.md](docs/MainActivity.java.md)
- [docs/MainActivity.java_PART2.md](docs/MainActivity.java_PART2.md)
- [docs/WeatherDetailActivity.java.md](docs/WeatherDetailActivity.java.md)
- [docs/architecture_comparison.md](docs/architecture_comparison.md)
- [docs/ADD_EXIT_BUTTON.md](docs/ADD_EXIT_BUTTON.md)
- [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)

## Legături în depozit

- [Proiecte (index)](../Readme.md)
- [08_weather](../08_weather/Readme.md)
- [08_weather — Architecture](../08_weather/docs/Architecture.md)
- [Documentație Docs](../../Docs/Readme.md)
- [Concepte](../../Concepts/Readme.md)
