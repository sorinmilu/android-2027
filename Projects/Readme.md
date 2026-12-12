# Dezvoltarea aplicațiilor mobile — Proiecte

<!-- TOC -->

- [Dezvoltarea aplicațiilor mobile — Proiecte](#dezvoltarea-aplicațiilor-mobile-proiecte)
  - [Construire și instalare în lot](#construire-și-instalare-în-lot)
  - [Lista proiectelor](#lista-proiectelor)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

Acestea sunt proiecte care pot fi compilate și instalate pe un dispozitiv mobil Android. Fiecare are descrieri, explicații pe fișiere și, acolo unde există, documentație linie cu linie în subdirectorul `docs/`.


## Construire și instalare în lot

Din acest director (`Projects/`), cu **exact un** dispozitiv sau emulator conectat (`adb devices`, stare `device`):

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
make help
make clean          # gradle clean în toate proiectele 01–09
make realclean      # clean + ștergerea directoarelor .gradle din fiecare proiect
make all            # alias pentru build-install
make build-install  # assembleDebug + adb install -r pentru fiecare APK debug
```

Aceleași operații pot fi apelate direct:

```bash
bash scripts/clean-all.sh
bash scripts/realclean-all.sh
bash scripts/build-install-all.sh
```

Scripturile comune (`scripts/projects-common.sh`) localizează rădăcina Gradle a fiecărui wrapper (`01_hello_world/hello_world`, `01_simple/akrilki_01`, …) și verifică faptul că există un singur serial `adb` înainte de instalare.

## Lista proiectelor

[Hello World](01_hello_world/Readme.md) este cea mai simplă aplicație Android posibilă, fără pictograme personalizate, cu absolut totul redus la minim: interfața se creează programatic în Java, fără fișiere XML de layout, cu șiruri hardcodate.

[Simple](01_simple/Readme.md) este o versiune puțin mai avansată a aplicației Hello World, care are o structură mai apropiată de o aplicație Android reală, cu layoutul separat într-un fișier XML, cu propria pictogramă și cu un buton care permite părăsirea aplicației.

[Simple API](02_simple/Readme.md) este o aplicație care interacționează cu un API extern care servește glume. Aplicația preia o glumă de la acel API și o afișează în activitatea principală. Oferă și un buton care preia o altă glumă de la API și o înlocuiește pe cea din ecran.

[Less Simple](03_less_simple/Readme.md) este o versiune puțin mai complicată a aplicației anterioare, care utilizează un mod diferit de preluare și de stocare a informațiilor preluate de la API, astfel încât rotirea ecranului (și deci resetarea activității) să nu declanșeze un nou apel API și modificarea glumei.

[Three fragments](04_three_fragments/Readme.md) este o aplicație care conține trei fragmente, fiecare dintre ele interacționând cu un alt API pentru a prelua conținutul. Fiecare fragment are un buton care permite preluarea unui nou element de la API-ul respectiv. Navigarea de la un fragment la altul se face cu ajutorul unei bare de navigație care se află la baza ecranului.

[Maps](05_maps/Readme.md) este o aplicație care utilizează Google Maps API pentru afișarea hărților și interacțiunea cu senzorul GPS. Navigarea între fragmente se face cu un meniu lateral derulant.

[News](06_news/Readme.md) este o aplicație de afișare a unui feed de știri preluat de la un API. Permite reîmprospătarea feed-ului și o vizualizare de detaliu a fiecărei știri.

[Camera](07_camera/Readme.md) este o aplicație care demonstrează utilizarea camerei foto disponibile pe un dispozitiv Android.

[Weather](08_weather/Readme.md) este o aplicație care preia date meteorologice de la OpenWeatherMap, le organizează pe zile, afișează grafice de temperatură și gestionează mai multe locații, inclusiv locația curentă determinată prin GPS.

[Simple Weather](09_simple_weather/Readme.md) este varianta minimală a aplicației de vreme: aceeași idee funcțională, cu logica concentrată în puține clase, pentru contrast arhitectural față de [Weather](08_weather/Readme.md).

## Legături în depozit

- [Readme-ul rădăcină al depozitului](../Readme.md)
- [Documentație (Docs)](../Docs/Readme.md)
- [Concepte (aplicații demonstrative)](../Concepts/Readme.md)
