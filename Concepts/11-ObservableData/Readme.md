# 11-ObservableData

<!-- TOC -->

- [11-ObservableData](#11-observabledata)
  - [Concept](#concept)
    - [De ce LiveData](#de-ce-livedata)
    - [`LiveData` și `MutableLiveData`](#livedata-și-mutablelivedata)
    - [Ce se întâmplă la rulare](#ce-se-întâmplă-la-rulare)
  - [Structură](#structură)
  - [Compilare, instalare și rulare](#compilare-instalare-și-rulare)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

## Concept

În [#10-ViewModel](../10-ViewModel), după fiecare click Activity-ul apelează manual o metodă care citește scorul din ViewModel și îl scrie în `TextView`. Aici același tip de stare stă tot într-un ViewModel, dar e ținută în **`LiveData`**: când valoarea se schimbă, framework-ul apelează singur codul care actualizează ecranul.

Concret, în acest proiect:

- `ObservableLessonViewModel` păstrează scorul și un mesaj de stare în **`MutableLiveData`** (date pe care ViewModel-ul le poate modifica cu `setValue`).
- Spre Activity, aceleași date apar ca **`LiveData`**: se pot citi și observa, dar nu se pot modifica din exterior.
- `MainActivity` apelează **`observe(this, …)`**: înregistrează o funcție care rulează când valoarea din LiveData se schimbă (și o dată imediat, cu valoarea curentă, chiar la înregistrare).
- Pe ecran, un jurnal arată fiecare rulare a acestor funcții. `ViewModelProvider` există doar ca să obțină ViewModel-ul; ideea de „stare peste rotire” rămâne lecția #10.

### De ce LiveData

Fără LiveData, Activity-ul trebuie să țină minte să „reîmprospăteze” UI-ul după fiecare acțiune. Cu LiveData, Activity-ul primește un semnal care îl face să rescrie TextView-ul. Modificarea scorului se face în ViewModel (`incrementScore()` → `setValue`); ecranul reacționează automat.

`observe` leagă observatorul de ciclul de viață al Activity: funcția rulează doar cât timp ecranul e vizibil în sensul Lifecycle (`STARTED` și după), iar la distrugerea Activity abonamentul se închide singur. Astfel se evită actualizarea unui ecran deja închis și situațiile în care un callback ține Activity-ul în memorie după ce utilizatorul a plecat de pe el.

### `LiveData` și `MutableLiveData`

| Tip | Rol |
| --- | --- |
| **`MutableLiveData<T>`** | Valoare pe care ViewModel-ul o **schimbă** (`setValue` pe firul UI; `postValue` de pe alt fir) |
| **`LiveData<T>`** | Același tip de valoare, văzut din Activity: **`observe`** și **`getValue`**, fără `setValue` |

În demo, câmpurile private sunt `MutableLiveData`; getter-ele întorc `LiveData`. Doar `incrementScore()` scrie valori noi.

### Ce se întâmplă la rulare

1. În `onCreate`, Activity-ul obține ViewModel-ul și apelează `observe` pe scor și pe mesajul de stare.
2. Imediat, fiecare observator rulează o dată cu valoarea deja aflată în LiveData (în jurnal apar aceste apeluri inițiale).
3. Apăsarea butonului apelează `incrementScore()`, care face `setValue` pe ambele câmpuri.
4. Observatorii rulează din nou: textul scorului, mesajul de stare și jurnalul se actualizează fără un `refreshReport()` separat.

## Structură

```
11-ObservableData/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/ro/orliko/observabledata/
        │   ├── MainActivity.java
        │   └── ObservableLessonViewModel.java
        └── res/
            ├── layout/activity_main.xml
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Compilare, instalare și rulare

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
cd android-2027/Concepts/11-ObservableData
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

La pornire, jurnalul arată apelurile inițiale ale observatorilor (valoarea curentă, înainte de orice click). Butonul **MutableLiveData: score +1** schimbă scorul și mesajul; fiecare schimbare adaugă o linie nouă în jurnal.

## Legături în depozit

- [Concepte (index)](../Readme.md)
- [Documentație (Docs)](../../Docs/Readme.md)
- [Proiecte](../../Projects/Readme.md)
