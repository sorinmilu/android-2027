# 09_simple_weather — rezumat

## Ce conține proiectul

O aplicație Android de vreme **minimală**: prognoză OpenWeatherMap, listă pe zile, ecran de detaliu și flux GPS inline, cu logica concentrată în două clase Java. Scopul este contrastul față de arhitectura pe componente din [08_weather](../08_weather/Readme.md).

## Structura directorului

```
09_simple_weather/
├── Readme.md
├── PROJECT_SUMMARY.md
├── docs/
│   ├── architecture_comparison.md
│   ├── MainActivity.java.md
│   ├── MainActivity.java_PART2.md
│   ├── WeatherDetailActivity.java.md
│   └── ADD_EXIT_BUTTON.md
└── simple_weather/                 # rădăcina proiectului Gradle
    └── app/src/main/java/ro/makore/simple_weather/
        ├── MainActivity.java
        └── WeatherDetailActivity.java
```

## Observații

- `MainActivity` reunește apeluri HTTP, parsare JSON, adaptor `RecyclerView`, persistență și locație.
- `WeatherDetailActivity` rămâne obligatorie ca Activity distinctă.
- Comparația detaliată cu `08_weather` se află în [docs/architecture_comparison.md](docs/architecture_comparison.md).
- Motivația arhitecturii pe multe clase: [../08_weather/docs/Architecture.md](../08_weather/docs/Architecture.md).

## Documentație

- [Readme.md](Readme.md) — prezentare, dependențe, configurare
- [docs/architecture_comparison.md](docs/architecture_comparison.md) — comparație alăturată cu `08_weather`
- [../08_weather/docs/Architecture.md](../08_weather/docs/Architecture.md) — de ce există separarea pe componente

## Concluzie

Proiectul demonstrează că o aplicație funcțională poate fi scrisă cu foarte puține fișiere, însă separarea responsabilităților din `08_weather` rămâne alegerea potrivită pentru mentenanță, testare și lucru în echipă.
