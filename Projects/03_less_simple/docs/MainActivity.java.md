# MainActivity.java - Documentație Linie cu Linie

<!-- TOC -->

- [MainActivity.java - Documentație Linie cu Linie](#mainactivityjava---documentație-linie-cu-linie)
  - [Prezentare](#prezentare)
  - [Analiza Linie cu Linie](#analiza-linie-cu-linie)
    - [Declararea Pachetului](#declararea-pachetului)
    - [Import-uri Android Standard](#import-uri-android-standard)
    - [Import AppCompatActivity](#import-appcompatactivity)
    - [Import ViewModelProvider](#import-viewmodelprovider)
    - [Declararea Clasei](#declararea-clasei)
    - [Variabile de Instanță](#variabile-de-instanță)
    - [Metoda onCreate - Semnătura](#metoda-oncreate---semnătura)
    - [Apel Constructor Părinte](#apel-constructor-părinte)
    - [Setare Layout](#setare-layout)
    - [Inițializare ViewModel](#inițializare-viewmodel)
    - [Găsirea View-urilor](#găsirea-view-urilor)
    - [Găsire și Configurare Buton Quit](#găsire-și-configurare-buton-quit)
    - [Observare LiveData - Setup Observer](#observare-livedata---setup-observer)
    - [Listener Buton Refresh](#listener-buton-refresh)
  - [Diagrama Arhitecturii MVVM](#diagrama-arhitecturii-mvvm)
  - [Comparație 02\_simple vs 03\_less\_simple](#comparație-02_simple-vs-03_less_simple)
    - [Arhitectură](#arhitectură)
    - [Gestionarea Rotației Ecran](#gestionarea-rotației-ecran)
    - [Thread Safety](#thread-safety)
    - [Testabilitate](#testabilitate)
  - [Concepte Cheie](#concepte-cheie)
    - [1. MVVM (Model-View-ViewModel)](#1-mvvm-model-view-viewmodel)
    - [2. ViewModel](#2-viewmodel)
    - [3. LiveData](#3-livedata)
    - [4. Observer Pattern](#4-observer-pattern)
    - [5. ViewModelProvider](#5-viewmodelprovider)
    - [6. Lifecycle-aware Components](#6-lifecycle-aware-components)
    - [7. Separation of Concerns](#7-separation-of-concerns)
    - [8. Reactive Programming](#8-reactive-programming)
    - [9. Configuration Changes](#9-configuration-changes)
    - [10. Thread Safety prin LiveData](#10-thread-safety-prin-livedata)

<!-- /TOC -->

## Prezentare

Această aplicație Android demonstrează utilizarea **arhitecturii MVVM (Model-View-ViewModel)** prin:
- **Separarea logicii de business** de interfața utilizatorului folosind `ViewModel`
- **LiveData** pentru comunicare reactivă între ViewModel și UI
- **Observer Pattern** pentru actualizări automate ale UI-ului
- **Gestionarea ciclului de viață** prin Android Architecture Components

Aplicația descarcă glume aleatorii de la API, dar spre deosebire de `02_simple`, logica de rețea și starea datelor sunt mutate în `MainViewModel`, iar `MainActivity` doar observă schimbările și actualizează UI-ul.

**Comparație cu 02_simple:**
- `02_simple`: Logica HTTP în MainActivity → UI strâns cuplat cu logica
- `03_less_simple`: Logica HTTP în ViewModel → Separare clară, testabilitate, supraviețuire la rotație ecran

## Analiza Linie cu Linie

### Declararea Pachetului

```java
package ro.makore.akrilki_03;
```

Declară pachetul în care se află clasa.

---

### Import-uri Android Standard

```java
import android.os.Bundle;
```

Importă clasa `Bundle` pentru salvarea și restaurarea stării activității.

```java
import android.widget.Button;
```

Importă clasa `Button` pentru butoanele Refresh și Quit.

```java
import android.widget.TextView;
```

Importă clasa `TextView` pentru afișarea glumei.

---

### Import AppCompatActivity

```java
import androidx.appcompat.app.AppCompatActivity;
```

Importă clasa de bază pentru activități cu suport de compatibilitate.

---

### Import ViewModelProvider

```java
import androidx.lifecycle.ViewModelProvider;
```

Importă `ViewModelProvider` care este responsabil pentru crearea și gestionarea instanțelor de ViewModel. Asigură că același ViewModel este reutilizat pe durata ciclului de viață al activității (inclusiv la rotație ecran).

**Rol:** Factory pentru ViewModel-uri care supraveghează ciclul de viață.

---

### Declararea Clasei

```java
public class MainActivity extends AppCompatActivity {
```

Declară clasa `MainActivity` care moștenește din `AppCompatActivity`.

---

### Variabile de Instanță

```java
    private MainViewModel mViewModel;
```

Declară variabila care va reține referința către `MainViewModel`. Prefixul `m` urmează convenția Android pentru variabile membre (member variables).

**Rol:** Intermediar între UI (View) și logica de business/date (Model).

```java
    private TextView jokeTextView;
```

Referință către TextView-ul care afișează gluma.

```java
    private Button refreshButton;
```

Referință către butonul Refresh.

---

### Metoda onCreate - Semnătura

```java
    @Override
    protected void onCreate(Bundle savedInstanceState) {
```

Suprascrie metoda `onCreate()` apelată la crearea activității.

---

### Apel Constructor Părinte

```java
        super.onCreate(savedInstanceState);
```

Apelează constructorul părintelui pentru inițializare standard.

---

### Setare Layout

```java
        setContentView(R.layout.activity_main);
```

Încarcă layout-ul XML și îl setează ca interfață vizuală.

---

### Inițializare ViewModel

```java
        mViewModel = new ViewModelProvider(this).get(MainViewModel.class);
```

**Explicație detaliată:**

**Pas 1:** `new ViewModelProvider(this)` - Creează un provider de ViewModel asociat cu activitatea curentă (`this`). Provider-ul:
- Stochează ViewModel-uri într-un store legat de ciclu de viață
- Reutilizează ViewModel-ul existent dacă activitatea este recreată (ex: rotație)
- Distruge ViewModel-ul când activitatea este distrusă definitiv

**Pas 2:** `.get(MainViewModel.class)` - Obține sau creează o instanță de `MainViewModel`:
- Dacă ViewModel-ul există deja → returnează instanța existentă
- Dacă nu există → creează o instanță nouă folosind constructorul fără parametri

**Diagrama Ciclu de Viață:**
```
Creare Activitate
    │
    └──> ViewModelProvider.get() 
         │
         ├──> ViewModel există? ──> DA ──> Returnează instanța existentă
         │
         └──> NU ──> Creează ViewModel nou
                     │
                     └──> Salvează în ViewModelStore
                          (legat de ciclu de viață)

Rotație Ecran
    │
    ├──> Activitate distrusă
    ├──> ViewModel SUPRAVIEȚUIEȘTE (în ViewModelStore)
    ├──> Activitate recreată
    └──> ViewModelProvider.get() returnează ViewModel existent
         (datele sunt păstrate!)

Închidere Aplicație
    │
    ├──> Activitate distrusă definitiv
    └──> ViewModel.onCleared() apelat
         (curățare resurse)
```

**Comparație cu 02_simple:**
- `02_simple`: La rotație → Activitate recreată → Date pierdute → API call nou
- `03_less_simple`: La rotație → Activitate recreată → ViewModel păstrat → Date păstrate → Fără API call

---

### Găsirea View-urilor

```java
        jokeTextView = findViewById(R.id.jokeTextView);
        refreshButton = findViewById(R.id.refreshButton);
```

Găsește TextView-ul și butonul Refresh în layout și salvează referințele în variabilele de instanță.

---

### Găsire și Configurare Buton Quit

```java
        Button quitButton = findViewById(R.id.quitButton);
        quitButton.setOnClickListener(v -> finishAffinity());
```

**Linia 1:** Găsește butonul Quit și creează o variabilă locală (folosită doar în `onCreate()`).

**Linia 2:** Atașează un listener de click care apelează `finishAffinity()` pentru a închide aplicația complet.

---

### Observare LiveData - Setup Observer

```java
        mViewModel.getText().observe(this, joke -> {
            jokeTextView.setText(joke);
        });
```

**Explicație detaliată:**

**Pas 1:** `mViewModel.getText()` - Obține obiectul `LiveData<String>` din ViewModel care conține textul glumei.

**Pas 2:** `.observe(this, joke -> {...})` - Înregistrează un observer (observator) pentru LiveData:

**Parametri:**
- `this` = `LifecycleOwner` (MainActivity) - LiveData va monitoriza ciclul de viață al activității
- `joke -> {...}` = Lambda (Observer) care primește noua valoare când LiveData se modifică

**Comportament LiveData:**
1. Când `mViewModel` apelează `mText.postValue(joke)` din background thread
2. LiveData detectează schimbarea valorii
3. LiveData verifică dacă activitatea este ACTIVE (STARTED sau RESUMED)
4. Dacă DA → Apelează lambda-ul pe **Main Thread** cu noua valoare
5. Lambda-ul actualizează `jokeTextView.setText(joke)`

**Lifecycle-aware:**
```
Activitate în FOREGROUND (RESUMED)
    │
    └──> Observer ACTIV → Primește actualizări

Activitate în BACKGROUND (STOPPED)
    │
    └──> Observer INACTIV → NU primește actualizări
         (previne crash-uri și memory leaks)

Activitate DISTRUSĂ
    │
    └──> Observer REMOVED automat
         (fără memory leaks)
```

**Comparație cu 02_simple:**
- `02_simple`: `runOnUiThread(() -> setText(joke))` - Actualizare manuală, risc de crash dacă activitatea e distrusă
- `03_less_simple`: `LiveData.observe()` - Actualizare automată, safe, lifecycle-aware

---

### Listener Buton Refresh

```java
        refreshButton.setOnClickListener(v -> mViewModel.fetchJoke());
```

Atașează un listener la butonul Refresh care apelează metoda `fetchJoke()` din ViewModel. ViewModel-ul va face request-ul HTTP și va actualiza LiveData, care va notifica automat observerul, care va actualiza UI-ul.

**Flux complet:**
```
User apasă Refresh
    │
    └──> setOnClickListener triggered
         │
         └──> mViewModel.fetchJoke()
              │
              ├──> HTTP Request (background thread)
              ├──> Parse JSON
              └──> mText.postValue(joke)
                   │
                   └──> LiveData notifică Observers
                        │
                        └──> Lambda observer apelat (Main Thread)
                             │
                             └──> jokeTextView.setText(joke)
```

---

## Diagrama Arhitecturii MVVM

```
┌─────────────────────────────────────────────────────────┐
│ MainActivity (View)                                     │
│                                                         │
│  ┌──────────────────────────────────────┐              │
│  │ onCreate()                           │              │
│  │  │                                   │              │
│  │  ├─> ViewModelProvider.get()        │              │
│  │  │   └─> Obține/Creează ViewModel   │              │
│  │  │                                   │              │
│  │  ├─> findViewById() × 3              │              │
│  │  │                                   │              │
│  │  ├─> mViewModel.getText().observe() │◄─────┐       │
│  │  │   └─> Înregistrare Observer      │      │       │
│  │  │                                   │      │       │
│  │  └─> refreshButton.onClick()        │      │       │
│  │      └─> mViewModel.fetchJoke()     │      │       │
│  └──────────────────────────────────────┘      │       │
│                                                 │       │
└─────────────────────────────────────────────────┼───────┘
                                                  │
                    Observare LiveData            │
                    (Lifecycle-aware)             │
                                                  │
┌─────────────────────────────────────────────────┼───────┐
│ MainViewModel (ViewModel)                       │       │
│                                                 │       │
│  ┌──────────────────────────────────────┐      │       │
│  │ MutableLiveData<String> mText        │──────┘       │
│  │  - Stochează gluma curentă           │              │
│  │  - Notifică observatorii la schimbare│              │
│  └──────────────────────────────────────┘              │
│                                                         │
│  ┌──────────────────────────────────────┐              │
│  │ fetchJoke()                          │              │
│  │  │                                   │              │
│  │  ├─> OkHttpClient.newCall()         │              │
│  │  │                                   │              │
│  │  ├─> .enqueue(Callback)              │              │
│  │  │   │                               │              │
│  │  │   ├─> onResponse()                │              │
│  │  │   │   ├─> Parse JSON              │              │
│  │  │   │   └─> mText.postValue(joke)   │──────┐      │
│  │  │   │                               │      │      │
│  │  │   └─> onFailure()                 │      │      │
│  │  │       └─> mText.postValue(error)  │──────┤      │
│  │  │                                   │      │      │
│  └──────────────────────────────────────┘      │      │
│                                                 │      │
└─────────────────────────────────────────────────┼──────┘
                                                  │
                                                  │
                    LiveData Notification         │
                    (Main Thread)                 │
                                                  │
┌─────────────────────────────────────────────────┼──────┐
│ Observer Lambda (în MainActivity)               │      │
│                                                 │      │
│  joke -> jokeTextView.setText(joke) ◄───────────┘      │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## Comparație 02_simple vs 03_less_simple

### Arhitectură

**02_simple (fără ViewModel):**
```
MainActivity
    │
    ├─── OkHttpClient (variabilă de instanță)
    ├─── fetchJoke() metodă
    │    │
    │    └─── HTTP Request + JSON Parse
    │         │
    │         └─── runOnUiThread() → setText()
    │
    └─── TextView actualizat direct
```

**03_less_simple (cu ViewModel + LiveData):**
```
MainActivity                    MainViewModel
    │                               │
    ├─── ViewModelProvider      ◄───┤ ViewModel creat/refolosit
    │                               │
    ├─── observe(LiveData)      ◄───┤ LiveData<String> mText
    │    │                          │
    │    └─── Lambda Observer       │
    │         │                     │
    │         └─── setText()        │
    │                               │
    └─── refreshButton          ────> fetchJoke()
                                     │
                                     └─── HTTP + JSON + postValue()
```

---

### Gestionarea Rotației Ecran

**02_simple:**
```
1. User vede glumă pe ecran
2. User rotește ecranul
3. MainActivity distrusă
4. MainActivity recreată
5. onCreate() apelat
6. fetchJoke() apelat → API call NOU
7. User vede "Joke will appear here" până primește răspuns
8. Glumă nouă (posibil diferită!)

PROBLEME:
- Date pierdute
- API call inutil
- Experiență utilizator proastă
- Risipă bandwidth
```

**03_less_simple:**
```
1. User vede glumă pe ecran
2. User rotește ecranul
3. MainActivity distrusă
4. MainViewModel SUPRAVIEȚUIEȘTE (în ViewModelStore)
5. MainActivity recreată
6. onCreate() apelat
7. ViewModelProvider.get() returnează ViewModel EXISTENT
8. observe() se atașează la LiveData
9. LiveData emite imediat ultima valoare
10. User vede ACEEAȘI glumă instant

BENEFICII:
- Date păstrate
- Fără API call
- Experiență utilizator excelentă
- Economie bandwidth
```

---

### Thread Safety

**02_simple:**
```java
// În callback (background thread):
runOnUiThread(() -> jokeTextView.setText(joke));

RISCURI:
- Dacă activitatea e distrusă între callback și runOnUiThread → Crash posibil
- Dacă View-ul e detached → NullPointerException posibil
```

**03_less_simple:**
```java
// În callback (background thread):
mText.postValue(joke);

// LiveData pe Main Thread:
observe(this, joke -> jokeTextView.setText(joke))

PROTECȚIE:
- LiveData verifică lifecycle înainte de notificare
- Dacă activitatea e STOPPED/DESTROYED → NU notifică
- Observer detached automat la destroy → Fără leaks
- Safe by design
```

---

### Testabilitate

**02_simple:**
```
MainActivity conține:
- Logică UI (findViewById, setText)
- Logică business (HTTP, JSON parsing)
- Gestionare thread-uri (runOnUiThread)

TESTARE:
- Necesită Android framework → Instrumentation tests
- Lentă, complexă
- Greu de mock-uit UI components
```

**03_less_simple:**
```
MainActivity conține:
- Doar logică UI (findViewById, setText, observe)

MainViewModel conține:
- Doar logică business (HTTP, JSON)
- Fără dependențe Android (doar androidx.lifecycle)

TESTARE:
- ViewModel testabil cu JUnit (unit tests rapide)
- UI testabil separat
- Ușor de mock-uit LiveData
- Separare clară a responsabilităților
```

---

## Concepte Cheie

### 1. MVVM (Model-View-ViewModel)
Pattern arhitectural care separă:
- **Model:** Date și logică business (în acest caz: API jokes, JSON parsing)
- **View:** UI components (MainActivity, XML layouts)
- **ViewModel:** Intermediar între Model și View (MainViewModel)

**Beneficii:**
- Separarea responsabilităților
- Testabilitate
- Reutilizabilitate
- Menținere mai ușoară

---

### 2. ViewModel
Clasă care supraviețuiește schimbărilor de configurare (rotație ecran):
- Stochează și gestionează date pentru UI
- Nu conține referințe la View sau Context (previne memory leaks)
- Este distrus doar când activitatea/fragmentul e distrus definitiv
- Creat și gestionat de `ViewModelProvider`

**Ciclu de viață:**
```
Activity Created ──> ViewModel Created
Activity Rotated ──> ViewModel SURVIVES
Activity Finished ──> ViewModel.onCleared() ──> Destroyed
```

---

### 3. LiveData
Observable data holder, lifecycle-aware:
- Emite valori către observatori
- Respectă lifecycle-ul componentelor Android
- Previne memory leaks (detach automat)
- Garantează actualizări pe Main Thread

**Tipuri:**
- `LiveData<T>` - read-only, doar pentru observare
- `MutableLiveData<T>` - read-write, poate fi modificat

**Metode cheie:**
- `observe(LifecycleOwner, Observer)` - înregistrare observer (lifecycle-aware)
- `postValue(T)` - setare valoare din orice thread (async)
- `setValue(T)` - setare valoare doar din Main Thread (sync)

---

### 4. Observer Pattern
Pattern de design unde:
- **Subject** (LiveData) menține o listă de observatori
- **Observers** (lambda-uri) sunt notificați automat la schimbări
- Decuplare între producător și consumatori

```
LiveData (Subject)
    │
    ├─── Observer 1 (MainActivity)
    ├─── Observer 2 (possibil alt fragment)
    └─── Observer N
         
         Toți notificați simultan la postValue()
```

---

### 5. ViewModelProvider
Factory pentru ViewModel-uri care:
- Creează instanțe de ViewModel
- Stochează ViewModel-uri într-un ViewModelStore
- Asigură că același ViewModel e reutilizat
- Gestionează lifecycle-ul ViewModel-urilor

**Sintaxă:**
```java
new ViewModelProvider(this).get(MyViewModel.class)
    │                   │         │
    │                   │         └─ Clasa ViewModel-ului
    │                   └─ ViewModelStoreOwner (Activity/Fragment)
    └─ Constructor ViewModelProvider
```

---

### 6. Lifecycle-aware Components
Componente care respectă ciclul de viață Android:
- LiveData - nu notifică când componenta e inactivă
- ViewModel - supraviețuiește rotațiilor
- Observer - detached automat la destroy

**Beneficii:**
- Fără memory leaks
- Fără crash-uri
- Cod mai simplu (fără unregister manual)

---

### 7. Separation of Concerns
Principiu de design unde fiecare clasă are o responsabilitate clară:
- **MainActivity:** Gestionare UI, interacțiune utilizator
- **MainViewModel:** Logică business, gestionare date
- **LiveData:** Comunicare reactivă

**Avantaje:**
- Cod mai ușor de înțeles
- Testare mai ușoară
- Menținere mai ușoară
- Reutilizabilitate

---

### 8. Reactive Programming
Programare bazată pe stream-uri de date și propagare automată a schimbărilor:
- LiveData emite valori noi
- Observatorii reacționează automat
- UI-ul se actualizează fără cod manual

**Flux:**
```
Data changes → LiveData.postValue() → Observers notified → UI updates
```

---

### 9. Configuration Changes
Schimbări de configurare Android (rotație, schimbare limbă, dark mode):
- **Fără ViewModel:** Activitate recreată → Date pierdute
- **Cu ViewModel:** Activitate recreată → ViewModel păstrat → Date păstrate

---

### 10. Thread Safety prin LiveData
LiveData asigură thread safety prin:
- `postValue()` - safe din orice thread
- `setValue()` - doar Main Thread
- Notificări întotdeauna pe Main Thread
- Verificări lifecycle înainte de notificare
