# Activitate (Activity)

<!-- TOC -->

- [Activitate (Activity)](#activitate-activity)
  - [Proiect demonstrativ](#proiect-demonstrativ)
  - [Ce este](#ce-este)
  - [De ce nu este programare de tip main](#de-ce-nu-este-programare-de-tip-main)
  - [De ce există acest model](#de-ce-există-acest-model)
  - [Cine instanțiază și conduce activitatea (Activity)](#cine-instanțiază-și-conduce-activitatea-activity)
  - [Ce face activitatea (Activity) în aplicație](#ce-face-activitatea-activity-în-aplicație)
  - [Analogii pentru dezvoltatori C / Python](#analogii-pentru-dezvoltatori-c-python)

<!-- /TOC -->

## Proiect demonstrativ

Comportamentul unei activități la pornire, Home, revenire și rotație se poate urmări în [02-Activity](../../Concepts/02-Activity/Readme.md): fiecare callback de lifecycle este înregistrat în Logcat (tag `ORLIKO_02`) și într-un jurnal pe ecran.

## Ce este

O **activitate (Activity)** este o componentă a aplicației Android care reprezintă **un ecran**: o fereastră în care se afișează interfața și în care utilizatorul poate interacționa.

În cod apare ca o clasă (de obicei `extends AppCompatActivity`): o **unitate găzduită** de platformă — sistemul o creează, o oprește și o poate distruge conform regulilor platformei. Rolul ei diferă de `main` din C sau de un script Python care rulează liniar de la început până la sfârșit.

## De ce nu este programare de tip main

Pe un calculator clasic, aplicația pornește din `main`, execută pași, se termină. Pe Android:

1. **Procesul** aplicației poate rula fără ca niciun ecran să fie vizibil.
2. **Ecranul** — activitatea — este pornit de **sistemul Android**, ca răspuns la Intent sau la acțiunea din launcher, după ce procesul aplicației există.
3. La instalare, platforma citește [AndroidManifest.xml](AndroidManifest.md) și înregistrează ecranele lansabile: fiecare `<activity>` (clasă, `android:exported` etc.); unde e cazul, `<intent-filter>` leagă componenta de acțiuni concrete (de ex. deschidere din launcher).
4. Comportamentul tipic al clasei de activitate este **declarativ și reactiv**: platforma oferă metode de tip callback (`onCreate`, `onResume`, …) pe care aplicația le poate suprascrie; runtime-ul le **declanșează** la tranziții, dacă sunt definite — în locul unui flux unic controlat integral de aplicație. Lista acestor metode este în [Ciclul de viață al activității (Activity)](lifecycle.md).

Lansarea unui ecran merge prin cereri către sistem (de ex. **Intent**) sau prin selecția din launcher; **runtime-ul Android** instanțiază activitatea și conduce starea componentei.

## De ce există acest model

Android a fost proiectat pentru dispozitive cu resurse limitate, ecran mic, un utilizator care comută între aplicații, buton **Înapoi**, întreruperi (apel, notificări). Platforma trebuie să:

- reducă memoria legată de ecranele care nu mai sunt vizibile;
- relanseze sau recreeze ecrane după rotație sau după ce aplicația a fost oprită în fundal;
- coordoneze care aplicație are **focus** pe ecran.

La părăsirea ecranului, ActivityManager conduce tranzițiile de lifecycle (`onPause`, `onStop`): UI-ul nu mai este afișat. Dacă utilizatorul a deschis un ecran nou din același flux (de ex. ecran B peste A), ecranul A nu se distruge imediat: ActivityManager îl păstrează în **back stack**-ul task-ului aplicației — o listă ordonată a activităților deschise recent. Butonul **Înapoi** scoate ecranul curent din topul stivei și reafișează activitatea de dedesubt, de obicei prin `onRestart` / `onStart` / `onResume`, fără un `onCreate` complet, dacă instanța a supraviețuit. Eliberarea memoriei vine mai târziu: `onDestroy` elimină instanța (fereastră, view-uri), iar în cazul lipsei de memorie sistemul poate distruge activități oprite din acel stack sau opri procesul. Callback-urile sunt detaliate în [Ciclul de viață al activității (Activity)](lifecycle.md).

De aici modelul de **componente** (Activity, Service, BroadcastReceiver, ContentProvider): activitatea este componenta dedicată **interfeței pe tot ecranul** (sau pe o porțiune semnificativă). De-a lungul timpului, API-ul s-a extins (AppCompat, Fragmente pentru UI modular), dar ideea rămâne: punctul de intrare vizual obișnuit al aplicației este o activitate înregistrată în manifest.

## Cine instanțiază și conduce activitatea (Activity)

**Mecanismul platformei** instanțiază activitatea, aplică evenimentele de lifecycle și conectează fereastra la sistem (PackageManager, ActivityManager, Intent). Codul din `onCreate` / `setContentView` rulează în interiorul acestui cadru.

Flux simplificat la prima deschidere din launcher:

```mermaid
sequenceDiagram
    participant User
    participant Launcher
    participant AMS as ActivityManagerService
    participant PM as PackageManager
    participant Proc as Proces_aplicatie
    participant Act as Instanta_Activity

    User->>Launcher: tap pe icon
    Launcher->>AMS: Intent MAIN + LAUNCHER
    AMS->>PM: rezolvă componenta din manifest
    PM-->>AMS: MainActivity, exported, filtre
    AMS->>Proc: pornește proces dacă lipsește
    AMS->>Act: creează instanța, onCreate...
    Act-->>User: fereastră + UI
```

**PackageManager** (date din manifest la instalare) știe ce clase de activitate există, cum se numesc, dacă sunt exportate, ce filtre Intent acceptă.

**ActivityManager** este fațada din API și din documentația pentru dezvoltatori; lansarea efectivă este gestionată de serviciul de sistem **ActivityManagerService** (AMS în diagramă). Acesta primește un **Intent** — mesaj structurat care poate desemna o componentă explicită sau o acțiune (ex. „deschide ceva care poate vizualiza un URL”). Pe baza manifestului și a regulilor de securitate, alege procesul și clasa, creează sau reactivează instanța și declanșează callback-urile de lifecycle definite în activitate.

**Intent** leagă cererea de lansare de platformă. Rezolvarea folosește intrarea `<activity>` din manifest, care înregistrează clasa din APK ca ecran lansabil pentru PackageManager și ActivityManager.

În procesul aplicației rulează logica din callback-uri (`onCreate`, ascultători pe view-uri etc.). **Momentul** apelării și tranzițiile la oprire sau distrugere sunt decise de runtime, nu de un `main` care controlează întregul flux.

## Ce face activitatea (Activity) în aplicație

Într-o activitate concretă, codul:

- construiește sau încarcă layout-ul (XML sau programatic);
- răspunde la acțiuni ale utilizatorului;
- poate iniția lansarea altei activități, tot printr-un mesaj de tip Intent, gestionat de platformă.

Ordinea și numele callback-urilor la creare, oprire, reluare (`onCreate`, `onStart`, `onResume`, `onPause`, …) sunt în [Ciclul de viață al activității (Activity)](lifecycle.md). Interfețele mai complexe pot folosi **Fragmente** în interiorul unei activități — vezi [12-Fragment](../../Concepts/12-Fragment/Readme.md); lansarea din exterior rămâne, de regulă, la nivel de activitate.

## Analogii pentru dezvoltatori C / Python

| Gândire tip C / Python | Pe Android |
|------------------------|------------|
| `int main()` pornește tot | UI-ul pornește prin launcher + Intent + ActivityManager |
| Program rulează până la `return` | Procesul poate continua; activitatea poate fi oprită sau distrusă independent |
| Bibliotecă GUI (GTK, Qt): fereastră creată din cod | Similar parțial (fereastră, evenimente), dar **ciclul de viață** este impus de OS, nu doar de bibliotecă |
| Thread = ecran | Greșit: un proces poate avea mai multe activități în stivă; activitatea nu este un thread |
| Proces = un ecran | Greșit: un proces = o aplicație; mai multe ecrane pot aparține aceluiași proces |

Analogia utilă, fără a fi perfectă: activitatea ca **handler de fereastră** într-un framework GUI, cu **sistemul de operare** ca orchestrator care decide când fereastra există, este vizibilă sau este închisă.
