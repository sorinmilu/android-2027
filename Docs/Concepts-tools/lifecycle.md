# Ciclul de viață al activității (Activity)

<!-- TOC -->

- [Ciclul de viață al activității (Activity)](#ciclul-de-viață-al-activității-activity)
  - [Proiect demonstrativ](#proiect-demonstrativ)
  - [Stări și diagramă](#stări-și-diagramă)
  - [Rotație și recreare](#rotație-și-recreare)
  - [Evenimente legate de ciclul de viață](#evenimente-legate-de-ciclul-de-viață)
    - [onCreate(Bundle savedInstanceState)](#oncreatebundle-savedinstancestate)
    - [onStart()](#onstart)
    - [onResume()](#onresume)
    - [onPause()](#onpause)
    - [onStop()](#onstop)
    - [onRestart()](#onrestart)
    - [onDestroy()](#ondestroy)
    - [onSaveInstanceState(Bundle outState)](#onsaveinstancestatebundle-outstate)
    - [onRestoreInstanceState(Bundle savedInstanceState)](#onrestoreinstancestatebundle-savedinstancestate)
  - [androidx.lifecycle](#androidxlifecycle)
    - [Componente principale din androidx.lifecycle](#componente-principale-din-androidxlifecycle)
    - [Proiecte din curs](#proiecte-din-curs)

<!-- /TOC -->

Ce este o activitate (Activity) și cum o lansează sistemul este rezumat în [Activitate (Activity)](Activity.md). Mai jos sunt stările prin care trece o activitate de la creare până la distrugere (*lifecycle*). Platforma declanseaza apeluri sub formă de metode de tip callback (de exemplu `onCreate`, `onResume`), pe care aplicația le poate suprascrie pentru fiecare eveniment din acest parcurs. La tranziții — schimbare de orientare, acoperire de altă activitate, revenire în prim-plan — runtime-ul **declanșează** callback-urile definite în clasă, dacă există; logica din ele poate inițializa UI-ul, opri animații sau salva stare.

**Fragmentele** au un set similar de callback-uri; acest document se concentrează pe activitate. Pentru Fragment, vezi [12-Fragment](../../Concepts/12-Fragment/Readme.md).

## Proiect demonstrativ

Tranzițiile se pot observa live în [02-Activity](../../Concepts/02-Activity/Readme.md): `MainActivity` înregistrează fiecare callback în Logcat (tag `ORLIKO_02`) și într-un jurnal pe ecran (pornire, Home, revenire, rotație, închidere).

## Stări și diagramă

Platforma modelează activitatea în stări logice (`CREATED`, `STARTED`, `RESUMED`, …). Callback-urile de mai jos marchează trecerile; nu fiecare tranziție vizibilă pentru utilizator implică și `onCreate`.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Created: onCreate
    Created --> Started: onStart
    Started --> Resumed: onResume
    Resumed --> Paused: onPause
    Paused --> Resumed: onResume
    Paused --> Stopped: onStop
    Stopped --> Started: onRestart\nonStart
    Stopped --> Destroyed: onDestroy
    Created --> Destroyed: onDestroy
    Destroyed --> [*]
```

La revenire după `onStop()`, dacă procesul a supraviețuit, activitatea trece prin `onRestart()` → `onStart()` → `onResume()` **fără** un nou `onCreate()`.

## Rotație și recreare

La o schimbare de configurare semnificativă (de obicei trecerea **portrait ↔ landscape**), dacă activitatea **nu** declară tipul respectiv în `android:configChanges` din manifest, sistemul **distruge** instanța curentă (`onPause` … `onStop` … `onDestroy`) și creează una nouă (`onCreate` …). Înainte de distrugere se apelează `onSaveInstanceState` pentru a umple un `Bundle` cu stare de UI de restaurat.

Dacă în manifest apare `android:configChanges` pentru orientare (și eventual `screenSize`, `uiMode` etc.), aceeași instanță rămâne: sistemul apelează `onConfigurationChanged()` în loc să recreeze activitatea. Manifest didactic cu `configChanges`: [01-ApplicationConfiguration](../../Concepts/01-ApplicationConfiguration/Readme.md).

Starea din `onSaveInstanceState` / `savedInstanceState` acoperă recrearea activității și uneori repornirea după ce sistemul a omorât procesul în fundal; **nu** înlocuiește persistența pe termen lung și **nu** păstrează automat obiecte mari sau surse de date în memorie.

## Evenimente legate de ciclul de viață

Detaliile fiecărui callback sunt mai jos, în ordinea uzuală a tranzițiilor.

### onCreate(Bundle savedInstanceState)

Se apelează când activitatea este creată. Aici se inițializează componentele activității (UI, resurse). După recreare, `savedInstanceState` poate fi nenul și conține date salvate cu `onSaveInstanceState`.

Exemplu: `super.onCreate(savedInstanceState); setContentView(R.layout.activity_main);`

### onStart()

Se apelează când activitatea devine **vizibilă** utilizatorului, dar nu este încă în prim-plan interactiv — acel rol revine lui `onResume()`.

Exemplu: pregătire ușoară înainte de `onResume()`; logica importantă pentru interacțiune pornește de obicei în `onResume()`.

### onResume()

Se apelează când activitatea este **în prim-plan și interactivă**. Aici se reiau sarcinile întrerupte în `onPause()`.

Exemplu: actualizarea UI-ului sau continuarea unor operațiuni de rețea.

### onPause()

Se apelează când activitatea **pierde focusul** (de exemplu, apare un dialog sau începe să fie acoperită de altă activitate). Încă poate fi parțial vizibilă.

Exemplu: oprirea animațiilor sau a redării multimedia.

### onStop()

Se apelează când activitatea **nu mai este vizibilă** (este acoperită complet sau utilizatorul a părăsit aplicația).

Exemplu: eliberarea resurselor care nu mai sunt necesare cât timp activitatea nu se vede.

### onRestart()

Se apelează când activitatea, după `onStop()`, este adusă din nou în față; urmează `onStart()` (fără `onCreate()` dacă procesul a supraviețuit).

Exemplu: reluarea unor procese oprite în `onStop()`.

### onDestroy()

Se apelează imediat înainte ca instanța activității să fie eliminată: la închidere definitivă (utilizatorul iese din activitate), la **recreare** după schimbare de configurare (înainte de un nou `onCreate` pe altă instanță), sau când sistemul reciclează memoria. Nu confunda recrearea activității (aceeași aplicație, instanță nouă) cu singura închidere a procesului — procesul poate continua să ruleze cu alte componente.

Exemplu: închiderea fișierelor deschise, eliberarea conexiunilor la rețea.

### onSaveInstanceState(Bundle outState)

Se apelează **înainte** ca activitatea să poată fi distrusă (de exemplu la rotație), pentru a salva în `Bundle` date de UI de restaurat la recreare. Nu înlocuiește persistența pe termen lung sau un **ViewModel**.

Exemplu: `outState.putString("key", "value");`

### onRestoreInstanceState(Bundle savedInstanceState)

Se apelează după `onStart()`, când există stare salvată cu `onSaveInstanceState()`, pentru a o readuce în UI.

Exemplu: `String savedData = savedInstanceState.getString("key");`

După recreare, aceeași informație poate fi citită și din `onCreate()` din parametrul `savedInstanceState`, dacă nu este `null`.

## androidx.lifecycle

`androidx.lifecycle` oferă instrumente pentru gestionarea stării și a datelor UI astfel încât să respecte ciclul de viață al activității sau Fragmentului și să reducă logica repetată în callback-uri.

### Componente principale din androidx.lifecycle

**LiveData**: tip de date observabil; cu `observe(LifecycleOwner, …)` actualizările ajung la observatori cât timp owner-ul este cel puțin în stare activă (`STARTED` / `RESUMED`, în funcție de API-ul folosit).

**ViewModel**: păstrează date legate de UI pe durata unui **owner** de scope (de obicei activitatea sau Fragment-ul). Supraviețuiește **recreării activității la rotație** (aceeași sesiune de proces). Dacă sistemul **omoară procesul** în fundal, ViewModel-ul din memorie se pierde; datele de UI pot fi refăcute din `savedInstanceState`, din stocare persistentă sau din `SavedStateHandle` (nu este detaliat în acest document).

**LifecycleOwner**: activitatea și Fragment implementează deja acest contract; expun obiectul `Lifecycle` pentru monitorizare.

**LifecycleObserver**: contract pentru reacție la tranziții (`ON_START`, `ON_STOP`, etc.) fără suprascrierea manuală a tuturor callback-urilor activității.

### Proiecte din curs

| Subiect | Proiect |
|--------|---------|
| Callback-uri Activity, Logcat, rotație | [02-Activity](../../Concepts/02-Activity/Readme.md) |
| ViewModel, `onSaveInstanceState`, stare la rotație | [10-ViewModel](../../Concepts/10-ViewModel/Readme.md) |
| LiveData, `observe` | [11-ObservableData](../../Concepts/11-ObservableData/Readme.md) |
| Lifecycle Fragment | [12-Fragment](../../Concepts/12-Fragment/Readme.md) |

LiveData și ViewModel sunt potrivite pentru date expuse UI (răspuns API, stare formular) care trebuie să rămână la rotație în cadrul aceleiași rulări a procesului. **LifecycleObserver** grupează logică care trebuie pornită sau oprită odată cu vizibilitatea componentei.
