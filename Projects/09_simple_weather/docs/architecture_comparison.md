# Comparație arhitecturală: 08_weather și 09_simple_weather

Documentul compară cele două aplicații de vreme: cum sunt organizate fișierele, cum curge pornirea aplicației și ce se câștigă sau se pierde când logica stă în clase separate, respectiv când stă aproape toată în `MainActivity`.

<!-- TOC -->

- [Comparație arhitecturală: 08\_weather și 09\_simple\_weather](#comparație-arhitecturală-08_weather-și-09_simple_weather)
  - [Secvența de pornire (prioritate GPS)](#secvența-de-pornire-prioritate-gps)
  - [Rezumat](#rezumat)
  - [1. Structura fișierelor](#1-structura-fișierelor)
  - [2. Două stiluri de organizare](#2-două-stiluri-de-organizare)
  - [3. Comparație pe componente](#3-comparație-pe-componente)
  - [4. Secvența de pornire, pe pași](#4-secvența-de-pornire-pe-pași)
  - [5. Funcționalități](#5-funcționalități)
  - [6. Când merită fiecare variantă](#6-când-merită-fiecare-variantă)
  - [7. Indicatori pe scurt](#7-indicatori-pe-scurt)
  - [Concluzie](#concluzie)

<!-- /TOC -->

---

## Secvența de pornire (prioritate GPS)

După corectarea încărcării duble, ambele proiecte așteaptă întâi locația (sau timeout-ul) și abia apoi cer datele meteo. Diferența rămâne în *unde* stă codul: clase dedicate versus metode din `MainActivity`.

```
08_WEATHER (multe clase) — după corectare     09_SIMPLE (2 clase)
─────────────────────────────────────────     ────────────────────────────────
Utilizator                                    Utilizator
 │                                             │
 ├─► MainActivity.onCreate()                   ├─► MainActivity.onCreate()
 │    ├─► Mesaj: „Se determină locația…”       │    ├─► Mesaj: „Se determină locația…”
 │    ├─► LocationService.requestGPS() ┐       │    ├─► requestGPS() ┐
 │    │    ├─► furnizor GPS            │       │    │    (GPS în MainActivity) │
 │    │    ├─► Geocoder                │ WAIT  │    │    (Geocoder în MainActivity) │
 │    │    └─► timeout 10 s            │       │    │    └─► timeout 10 s │ WAIT
 │    │                                │       │    │                     │
 │    │  ┌───────────────────────────┐ │       │    │  ┌─────────────────┐ │
 │    │  │ Fără apel API imediat     │ │       │    │  │ Încă fără API   │ │
 │    │  │ (evită încărcarea dublă)  │ │       │    │  │ (întâi GPS)     │ │
 │    │  └───────────────────────────┘ │       │    │  └─────────────────┘ │
 │    │                                │       │    │                     │
 │    └─► callback(oraș) ◄────────────┘       │    └─► rezultat GPS ◄────┘
 │         ├─► LocationManager.save(oraș)      │         (salvare inline)
 │         ├─► Mesaj: „Se încarcă vremea…”     │         Mesaj: „Se încarcă vremea…”
 │         ├─► WeatherAPI.fetch(oraș) ◄─┐      │         (fetch inline) ◄─┐
 │         │    └─► OkHttp → JSON       │      │         (OkHttp inline)  │
 │         ├─► WeatherParser.parse()    │ 1    │         (parse inline)   │ 1
 │         │    └─► Listă pe zile       │ API  │         (modele inline)  │ API
 │         ├─► DailyWeatherAdapter      │      │         (adaptor inline) │
 │         └─► RecyclerView ◄───────────┘      │         RecyclerView ◄───┘
 │                                              │
 ▼                                              ▼
Orașul corect, un singur apel API              Orașul corect, un singur apel API
```

**Ce s-a îmbunătățit în ambele aplicații (după corectare):**

- întâi GPS (sau timeout), abia apoi vremea;
- un singur apel API la pornire;
- orașul afișat de la început este cel corect (fără „flash” cu alt oraș);
- după 10 secunde fără locație se folosește un oraș implicit (București);
- refuzul permisiunii duce tot la orașul implicit;
- mesaje clare pe ecran pe parcursul așteptării;
- fără curse între încărcarea inițială și răspunsul GPS (flag-uri de stare).

**Diferența de structură:**

| 08_weather — responsabilități separate | 09_simple — aproape totul în MainActivity |
| --- | --- |
| `LocationService` separat | GPS inline (~200 linii) |
| `WeatherAPI` separat | fetch inline (~80 linii) |
| `WeatherParser` separat | parsare inline (~120 linii) |
| `LocationManager` separat | salvare inline (~40 linii) |
| `DailyWeatherAdapter` separat | adaptor ca clasă interioară (~200 linii) |

Compromisul este între mentenanță pe termen lung și simplitate la citire.

---

## Rezumat

| Indicator | 08_weather | 09_simple_weather | Diferență |
| --- | --- | --- | --- |
| Fișiere Java | 13 clase | 2 clase | mult mai puține în 09 |
| Pachete | 7 | 1 | mult mai puține în 09 |
| Linii totale (ordin de mărime) | ~2535 | ~1091 | mai puțin cod total în 09 |
| `MainActivity` | ~420 linii | ~1039 linii | `MainActivity` mult mai mare în 09 |
| Dependențe | 9 biblioteci | 9 biblioteci | la fel |
| Stil | clase cu roluri clare | logică adunată în `MainActivity` | stiluri opuse |

Paradoxul didactic: varianta „simplă” poate avea funcționalități egale sau mai multe, dar cu mai puțin cod total, pentru că elimină boilerplate-ul dintre clase.

---

## 1. Structura fișierelor

### 08_weather

```
app/src/main/java/ro/makore/akrilki_08/
├── activity/
│   ├── MainActivity.java
│   └── WeatherDetailActivity.java
├── adapter/
│   └── WeatherAdapter.java
├── api/
│   └── WeatherAPI.java
├── model/
│   ├── WeatherItem.java
│   └── DailyWeather.java
├── parser/
│   └── WeatherParser.java
├── util/
│   ├── WeatherRepository.java
│   └── ChartHelper.java
└── location/
    └── GPSLocationProvider.java
```

Multe fișiere, multe pachete: fiecare zonă (rețea, parsare, locație, UI) are locul ei.

### 09_simple_weather

```
app/src/main/java/ro/makore/simple_weather/
├── MainActivity.java
│   ├── persistență (SharedPreferences)
│   ├── UI (Spinner, dialog)
│   ├── GPS (FusedLocationProviderClient)
│   ├── apel API (OkHttp)
│   ├── parsare JSON (Gson)
│   ├── modele (clase interioare)
│   ├── grafice (MPAndroidChart)
│   └── adaptor (clasă interioară)
└── WeatherDetailActivity.java
```

Două fișiere Java: ecranul de detaliu rămâne obligatoriu ca Activity separată; restul stă în `MainActivity`.

---

## 2. Două stiluri de organizare

### 08_weather: separarea responsabilităților

```
┌─────────────────────────────────────┐
│         Strat de prezentare         │
│  (Activity, Adapter, ajutor grafice)│
└──────────────┬──────────────────────┘
               │
┌──────────────┴──────────────────────┐
│         Strat de logică             │
│   (parser, repository)              │
└──────────────┬──────────────────────┘
               │
┌──────────────┴──────────────────────┐
│         Strat de date               │
│   (API meteo, furnizor GPS)         │
└──────────────┬──────────────────────┘
               │
┌──────────────┴──────────────────────┐
│         Modele                      │
│    (WeatherItem, DailyWeather)      │
└─────────────────────────────────────┘
```

**Avantaje**

- fiecare clasă are un rol ușor de numit;
- testarea pe bucăți este realistă (se pot înlocui dependențele);
- o clasă de API sau de parser se poate refolosi în alt proiect;
- în echipă, fișierele se pot modifica în paralel cu mai puține conflicte;
- o schimbare rămâne, de obicei, locală într-un fișier.

**Dezavantaje**

- fluxul complet trece prin multe fișiere;
- apar constructori, interfețe și metode de tip getter/setter;
- există un cost de organizare (cine creează ce, în ce ordine);
- pentru un începător, harta proiectului este mai greu de ținut minte.

### 09_simple_weather: o clasă mare care face aproape totul

```
┌──────────────────────────────────────┐
│          MainActivity.java           │
│  ┌────────────────────────────────┐  │
│  │  UI (onCreate)                 │  │
│  │  Persistență                   │  │
│  │  Locație GPS                   │  │
│  │  Rețea (API)                   │  │
│  │  Parsare JSON                  │  │
│  │  Modele (clase interioare)     │  │
│  │  Grafice                       │  │
│  └────────────────────────────────┘  │
└──────────────────────────────────────┘
```

**Avantaje**

- totul se citește într-un singur fișier, de sus în jos;
- fluxul de execuție este liniar, fără salturi între pachete;
- fără interfețe și fără injecție de dependențe;
- potrivit pentru demonstrații și prototipuri rapide.

**Dezavantaje**

- codul este legat de `MainActivity` și greu de mutat altundeva;
- testarea automată pe bucăți este grea;
- în echipă, toată lumea atinge același fișier → conflicte la unire;
- o clasă cu prea multe roluri se umflă rapid;
- la aplicații cu multe ecrane, modelul nu ține.

---

## 3. Comparație pe componente

### 3.1 Persistența orașelor

#### 08_weather: clasă tip repository (exemplu)

```java
public class WeatherRepository {
    private static WeatherRepository instance;
    private SharedPreferences prefs;
    private Gson gson;
    
    private WeatherRepository(Context context) {
        prefs = context.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE);
        gson = new Gson();
    }
    
    public static WeatherRepository getInstance(Context context) {
        if (instance == null) {
            instance = new WeatherRepository(context.getApplicationContext());
        }
        return instance;
    }
    
    public List<String> loadCities() {
        String json = prefs.getString("cities", null);
        if (json != null) {
            Type type = new TypeToken<List<String>>(){}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }
    
    public void saveCities(List<String> cities) {
        String json = gson.toJson(cities);
        prefs.edit().putString("cities", json).apply();
    }
}

// În MainActivity:
WeatherRepository repo = WeatherRepository.getInstance(this);
List<String> cities = repo.loadCities();
repo.saveCities(cities);
```

Ideea: o singură instanță (singleton) ține citirea și scrierea listei de orașe. Activity-ul doar cere „încarcă” / „salvează”.

#### 09_simple: metode direct în MainActivity

```java
private void loadCities() {
    SharedPreferences prefs = getSharedPreferences("weather_prefs", MODE_PRIVATE);
    String json = prefs.getString("cities", null);
    if (json != null) {
        cities = new Gson().fromJson(json, new TypeToken<List<String>>(){}.getType());
    }
    if (cities.isEmpty()) {
        cities.add("Bucharest");
    }
    currentCity = prefs.getString("current_city", cities.get(0));
}

private void saveCities() {
    SharedPreferences prefs = getSharedPreferences("weather_prefs", MODE_PRIVATE);
    String json = new Gson().toJson(cities);
    prefs.edit()
        .putString("cities", json)
        .putString("current_city", currentCity)
        .apply();
}

loadCities();
saveCities();
```

Ideea: aceleași operații pe `SharedPreferences`, dar fără clasă intermediară.

| Aspect | 08_weather | 09_simple | Observație |
| --- | --- | --- | --- |
| Volum de cod | mai mare | mai mic | 09 este mai scurt |
| Refolosire | da (singleton) | nu (legat de Activity) | 08 câștigă la refolosire |
| Testare | mai ușoară | mai grea | 08 câștigă la teste |
| Simplitate la citire | mai multe tipare | apeluri directe | 09 este mai direct |
| Durata de viață | instanța trăiește cu aplicația | moare odată cu Activity | 09 ocupă mai puțin pe termen lung |

---

### 3.2 Locația GPS

#### 08_weather: furnizor dedicat + callback

```java
public class GPSLocationProvider {
    private FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private LocationListener listener;
    
    public interface LocationListener {
        void onLocationFound(String cityName);
        void onLocationError(String error);
    }
    
    public GPSLocationProvider(Context context, LocationListener listener) {
        this.listener = listener;
        fusedClient = LocationServices.getFusedLocationProviderClient(context);
        setupLocationCallback();
    }
    
    public void requestLocation(Activity activity) {
        if (ContextCompat.checkSelfPermission(activity, 
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, 
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
            return;
        }
        getLastLocation();
    }
    
    // ... getLastLocation, processLocation (Geocoder pe thread), timeout etc.
}

// În MainActivity:
GPSLocationProvider gpsProvider = new GPSLocationProvider(this, 
    new GPSLocationProvider.LocationListener() {
        @Override
        public void onLocationFound(String cityName) {
            currentCity = cityName;
            loadWeather(cityName);
        }
        
        @Override
        public void onLocationError(String error) {
            Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            loadWeather(DEFAULT_CITY);
        }
    });
gpsProvider.requestLocation(this);
```

Activity-ul anunță „vreau locația”; furnizorul răspunde prin `onLocationFound` / `onLocationError`.

#### 09_simple: același flux, scris în MainActivity

```java
private FusedLocationProviderClient fusedLocationClient;

@Override
protected void onCreate(Bundle savedInstanceState) {
    fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    requestGPSLocation();
}

private void requestGPSLocation() {
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(this, 
            new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
        return;
    }
    getGPSLocation();
}

private void getGPSLocation() {
    final Handler timeoutHandler = new Handler();
    final Runnable timeoutRunnable = () -> {
        Log.w(TAG, "GPS timeout, using default city");
        loadDefaultCity();
    };
    
    timeoutHandler.postDelayed(timeoutRunnable, 10000);
    
    fusedLocationClient.getLastLocation()
        .addOnSuccessListener(this, location -> {
            if (location != null) {
                new Thread(() -> {
                    try {
                        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                        List<Address> addresses = geocoder.getFromLocation(
                            location.getLatitude(), location.getLongitude(), 1);
                        
                        if (addresses != null && !addresses.isEmpty()) {
                            String cityName = addresses.get(0).getLocality();
                            if (cityName != null) {
                                runOnUiThread(() -> {
                                    timeoutHandler.removeCallbacks(timeoutRunnable);
                                    if (!cities.contains(cityName)) {
                                        cities.add(0, cityName);
                                        saveCities();
                                    }
                                    currentCity = cityName;
                                    updateSpinner();
                                    loadWeather(cityName);
                                    Toast.makeText(this, "Current location: " + cityName, 
                                        Toast.LENGTH_SHORT).show();
                                });
                            }
                        }
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            timeoutHandler.removeCallbacks(timeoutRunnable);
                            loadDefaultCity();
                        });
                    }
                }).start();
            } else {
                requestCurrentLocation();
            }
        })
        .addOnFailureListener(e -> {
            timeoutHandler.removeCallbacks(timeoutRunnable);
            loadDefaultCity();
        });
}

@Override
public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == 1001) {
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getGPSLocation();
        } else {
            loadDefaultCity();
        }
    }
}
```

| Aspect | 08_weather | 09_simple | Observație |
| --- | --- | --- | --- |
| Volum | clasă lungă, izolată | metode lungi în Activity | 09 e mai scurt ca total pe această temă |
| Abstracție | interfață de callback | apeluri directe | 08 e mai ușor de înlocuit |
| Refolosire | da | nu | 08 |
| Timeout / erori | în clasă | în aceleași metode | echivalent funcțional |

---

### 3.3 Apelurile către API

#### 08_weather: clasă `WeatherAPI`

```java
public class WeatherAPI {
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";
    private OkHttpClient client;
    private String apiKey;
    
    public WeatherAPI(Context context) {
        client = new OkHttpClient();
        apiKey = readAPIKey(context);
    }
    
    public String fetchForecast(String cityName) throws IOException {
        String encodedCity = URLEncoder.encode(cityName, "UTF-8");
        String url = BASE_URL + "forecast?q=" + encodedCity + 
                     "&appid=" + apiKey + "&units=metric";
        
        Request request = new Request.Builder().url(url).get().build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API Error: " + response.code());
            }
            return response.body().string();
        }
    }
}

// În MainActivity, pe un thread de fundal:
WeatherAPI api = new WeatherAPI(this);
new Thread(() -> {
    try {
        String json = api.fetchForecast(cityName);
        // prelucrare...
    } catch (IOException e) {
        // eroare...
    }
}).start();
```

Cheia API și clientul HTTP trăiesc în instanța clasei; Activity-ul doar cere prognoza.

#### 09_simple: `fetchWeatherFromAPI` în MainActivity

```java
private void loadWeather(String city) {
    loadingView.setVisibility(View.VISIBLE);
    recyclerView.setVisibility(View.GONE);
    
    new Thread(() -> {
        try {
            String json = fetchWeatherFromAPI(city);
            List<DailyWeather> dailyList = parseWeatherJSON(json);
            
            runOnUiThread(() -> {
                loadingView.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                
                adapter = new WeatherAdapter(dailyList);
                recyclerView.setAdapter(adapter);
            });
        } catch (Exception e) {
            runOnUiThread(() -> {
                loadingView.setText("Error: " + e.getMessage());
                Toast.makeText(this, "Failed to load weather", Toast.LENGTH_SHORT).show();
            });
        }
    }).start();
}

private String fetchWeatherFromAPI(String cityName) throws Exception {
    OkHttpClient client = new OkHttpClient();
    String apiKey = readAPIKey();
    
    String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8.toString());
    String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + encodedCity + 
                 "&appid=" + apiKey + "&units=metric";
    
    Request request = new Request.Builder().url(url).get().build();
    
    try (Response response = client.newCall(request).execute()) {
        if (response.code() == 429) {
            throw new IOException("API Error: 429 - Too many requests");
        } else if (!response.isSuccessful()) {
            throw new IOException("API Error: " + response.code());
        }
        return response.body().string();
    }
}
```

| Aspect | 08_weather | 09_simple | Observație |
| --- | --- | --- | --- |
| Volum | clasă dedicată | metode în Activity | 09 e mai scurt |
| Refolosire | da | nu | 08 |
| Tratarea erorilor | detaliată | detaliată | similar |
| Reutilizarea clientului OkHttp | o instanță | client nou la fiecare cerere (în exemplul de mai sus) | 08 e mai econom |

---

### 3.4 Parsarea JSON

#### 08_weather: `WeatherParser` cu metode separate

```java
public class WeatherParser {
    public List<WeatherItem> parseWeatherList(String json) { /* ... */ }
    private WeatherItem parseWeatherItem(JsonObject item) { /* ... */ }
    public List<DailyWeather> groupByDay(List<WeatherItem> items) { /* ... */ }
}

WeatherParser parser = new WeatherParser();
List<WeatherItem> items = parser.parseWeatherList(json);
List<DailyWeather> dailyList = parser.groupByDay(items);
```

Mai întâi lista de intervale de 3 ore, apoi gruparea pe zile — pași vizibili și denumiți.

#### 09_simple: o metodă care face ambele

```java
private List<DailyWeather> parseWeatherJSON(String json) {
    // citește list[], construiește WeatherItem, grupează pe zi, calculează medii
    return result;
}
```

Același rezultat pe ecran, dar fără granițe clare între „parsează un element” și „grupează pe zile”.

| Aspect | 08_weather | 09_simple | Observație |
| --- | --- | --- | --- |
| Claritatea pașilor | metode separate | o metodă lungă | 08 se citește mai ușor pe roluri |
| Refolosire | da | nu | 08 |
| Acces la câmpuri | getter/setter | câmpuri publice pe modelele interioare | 08 e mai „încapsulat”; 09 e mai scurt |

---

### 3.5 Modelele de date

#### 08_weather: fișiere separate, câmpuri private

```java
public class WeatherItem implements Parcelable {
    private double temperature;
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    // ... Parcelable ...
}
```

#### 09_simple: clase interioare, câmpuri publice

```java
public static class WeatherItem implements Parcelable {
    public double temperature;
    // ... Parcelable ...
}
```

`Parcelable` rămâne necesar în ambele cazuri: Android cere serializare pentru a trimite obiectul prin `Intent` către ecranul de detaliu.

| Aspect | 08_weather | 09_simple | Observație |
| --- | --- | --- | --- |
| Fișiere | modele în pachet propriu | clase în `MainActivity` | 09 reduce numărul de fișiere |
| Acces | `getTemperature()` | `temperature` | 09 e mai scurt; 08 e mai sigur la refactări în IDE |
| Boilerplate | mulți getteri/setteri | aproape deloc | 09 |

---

## 4. Secvența de pornire, pe pași

### Varianta cu încărcare dublă (de evitat)

Într-o variantă greșită a fluxului din 08, aplicația încărca întâi vremea pentru orașul implicit și, când sosea GPS-ul, o încărca din nou. Rezultatul: două apeluri API și un moment în care pe ecran apare orașul greșit.

### Varianta corectă (prioritate GPS) — 09_simple, pe scurt

```
MainActivity.onCreate()
    ↓
pregătire client GPS + încărcare listă orașe
    ↓
cerere locație (sau permisiune)
    ↓
locație găsită SAU timeout / refuz permisiune
    ↓
un singur loadWeather(oraș)
    ↓
fetch → parse → adaptor → RecyclerView
```

**Puncte importante**

1. Un singur apel API la pornire.
2. Orașul afișat corespunde rezultatului GPS sau fallback-ului, nu unui „oraș de umplutură” încărcat prea devreme.
3. În 09, tot lanțul se urmărește în același fișier; în 08, același lanț corect trece prin clasele de locație, API, parser și adaptor.

| Aspect | Încărcare dublă (greșit) | GPS întâi (corect) |
| --- | --- | --- |
| Apeluri API la pornire | 2 | 1 |
| Oraș greșit pe ecran | posibil, scurt | evitat |
| Complexitate de citit | mai mare dacă e împrăștiată greșit | liniară dacă e clară |

---

## 5. Funcționalități

Tabelul de mai jos reflectă comparația didactică din acest document (setul exact de funcții poate varia pe măsură ce proiectele evoluează).

| Funcționalitate | 08_weather | 09_simple_weather |
| --- | --- | --- |
| Prognoză meteo | da | da |
| Prognoză pe ~5 zile | da | da |
| Intervale orare (din API) | da | da |
| Locație GPS | da | da |
| Mai multe orașe | în varianta pe componente, da (spinner / dialog) | da |
| Validare oraș la adăugare | da / după proiect | da |
| Grafice de temperatură | da | da |
| Ecran de detaliu | da | da |
| Timeout GPS | da (după corectare) | da |

Ideea utilă pentru curs nu este scorul „cine are mai multe bifuri”, ci faptul că **aceleași funcții** pot fi așezate fie pe multe clase, fie într-o Activity mare.

---

## 6. Când merită fiecare variantă

### Merită stilul 08_weather (clase separate) când

- aplicația are multe ecrane și crește în timp;
- lucrează mai mulți dezvoltatori pe același proiect;
- se așteaptă mentenanță lungă și schimbări frecvente;
- aceleași bucăți (API, parser) trebuie refolosite;
- se cer teste pe unități de cod;
- proiectul trece prin review-uri stricte.

### Merită stilul 09_simple (logică în MainActivity) când

- demonstrația sau laboratorul trebuie citite de sus în jos;
- este un prototip sau un MVP scurt;
- ecranele sunt puține;
- scopul este să se vadă clar lanțul GPS → API → JSON → listă;
- nu există încă nevoie de testare pe componente.

---

## 7. Indicatori pe scurt

| Indicator | 08_weather | 09_simple |
| --- | --- | --- |
| Număr de fișiere | mare | mic |
| Dimensiunea medie a unui fișier | mai mică | `MainActivity` foarte mare |
| Cuplare între părți | mai slabă (clase separate) | mai strânsă (totul în Activity) |
| Ușurința testării | mai mare | mai mică |
| Refolosirea codului | mai mare | aproape zero |
| Apeluri API la pornire (după corectare) | 1 | 1 |
| Potrivit pentru învățarea fluxului | mai greu de urmărit | mai ușor de urmărit |

---

## Concluzie

Cele două proiecte arată același tip de aplicație pe două drumuri diferite.

- **08_weather** împarte munca pe clase: citirea este mai grea la început, dar modificările și testele pe bucăți sunt mai naturale.
- **09_simple_weather** adună munca în `MainActivity`: citirea fluxului este mai simplă, dar fișierul crește, iar refolosirea și testarea pe bucăți suferă.

Paradoxul aparent („mai multe funcții, mai puțin cod total”) vine din eliminarea boilerplate-ului: getteri, clase-punte, fișiere care doar deleagă apelul mai departe.

Lecția pentru curs: Android **nu obligă** la o arhitectură cu zeci de clase. Separarea pe componente apare ca alegere de mentenanță și de lucru în echipă, nu ca ceremonie obligatorie. Pentru un laborator care explică lanțul de la GPS la listă, varianta scurtă este potrivită; când proiectul crește, mutarea logicii în clase ca în 08_weather rămâne pasul firesc.
