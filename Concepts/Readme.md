# Dezvoltarea aplicațiilor mobile — Concepte

<!-- TOC -->

- [Dezvoltarea aplicațiilor mobile — Concepte](#dezvoltarea-aplicațiilor-mobile-concepte)
  - [Construire și instalare în lot](#construire-și-instalare-în-lot)
  - [Lista conceptelor](#lista-conceptelor)
  - [Legături în depozit](#legături-în-depozit)

<!-- /TOC -->

Directorul conține **17 aplicații Gradle independente**, fiecare dedicată unui subiect din curs (sesiunea 2 și următoarele). Fiecare proiect are propriul `Readme.md` cu structură, compilare și rulare pe dispozitiv.


## Construire și instalare în lot

Din acest director (`Concepts/`), cu **exact un** dispozitiv sau emulator conectat (`adb devices`, stare `device`):

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
make help
make clean          # gradle clean în toate proiectele 01–17
make realclean      # clean + ștergerea directoarelor .gradle din fiecare concept
make build-install  # assembleDebug + adb install -r pentru fiecare APK debug
```

Aceleași operații pot fi apelate direct:

```bash
bash scripts/clean-all.sh
bash scripts/realclean-all.sh
bash scripts/build-install-all.sh
```

Scripturile comune (`scripts/concepts-common.sh`) stabilesc rădăcina listei de proiecte și verifică faptul că există un singur serial `adb` înainte de instalare.

## Lista conceptelor

| # | Proiect | Descriere scurtă |
| --- | --- | --- |
| 01 | [01-ApplicationConfiguration](01-ApplicationConfiguration/Readme.md) | Manifest bogat didactic; la rulare, `PackageManager` raportează ce a rezultat după îmbinarea configurației. |
| 02 | [02-Activity](02-Activity/Readme.md) | Ciclul de viață al unei singure activități, jurnal pe ecran și în Logcat (`ORLIKO_02`). |
| 03 | [03-ApplicationContext](03-ApplicationContext/Readme.md) | Compară contextul de Activity cu contextul de Application și API-urile expuse prin `Context`. |
| 04 | [04-ViewsAndLayouts](04-ViewsAndLayouts/Readme.md) | Ierarhie `View` / `ViewGroup`, layout XML și `ConstraintLayout`; listă din cod a copiilor rădăcinii. |
| 05 | [05-ApplicationResources](05-ApplicationResources/Readme.md) | Resurse `res/`, clasa `R`, calificatori (`values-ro`), stiluri și teme pe ecran. |
| 06 | [06-EventHandling](06-EventHandling/Readme.md) | Ascultători și callback-uri pe controale; contrast între legarea din Java și `android:onClick` din XML. |
| 07 | [07-ViewBinding](07-ViewBinding/Readme.md) | Legarea tipizată a layout-urilor (`ActivityMainBinding`); recreare la rotire versus stare în ViewModel. |
| 08 | [08-HttpClient](08-HttpClient/Readme.md) | Cerere GET sincronă cu OkHttp către `httpbin.org`; corpul răspunsului afișat ca text. |
| 09 | [09-JsonSerialization](09-JsonSerialization/Readme.md) | Același JSON din `res/raw` parcurs cu `org.json` și cu Gson pe un POJO. |
| 10 | [10-ViewModel](10-ViewModel/Readme.md) | `ViewModelProvider`, stare care supraviețuiește rotirii, comparată cu `onSaveInstanceState` și câmpuri efemere. |
| 11 | [11-ObservableData](11-ObservableData/Readme.md) | `LiveData` / `MutableLiveData` și `observe` pentru actualizarea UI fără refresh manual. |
| 12 | [12-Fragment](12-Fragment/Readme.md) | Ciclul de viață al fragmentului, tranzacții Add / Replace / Remove (`ORLIKO_12`). |
| 13 | [13-Navigation](13-Navigation/Readme.md) | Navigation Component, graf XML, `NavController` și bară de navigare inferioară. |
| 14 | [14-DeviceLocation](14-DeviceLocation/Readme.md) | `FusedLocationProviderClient`, locație curentă sau ultimă cunoscută, fără hartă. |
| 15 | [15-CameraCapture](15-CameraCapture/Readme.md) | `TakePicturePreview`, bitmap în `ImageView`; permisiunea CAMERA prin contract de rezultat. |
| 16 | [16-BiometricAuthentication](16-BiometricAuthentication/Readme.md) | `BiometricManager` și `BiometricPrompt`, jurnal al succesului, eșecului și erorilor. |
| 17 | [17-Accelerometer](17-Accelerometer/Readme.md) | `SensorManager` și accelerometru; valori x, y, z în `onResume`, dezînregistrare în `onPause`. |

## Legături în depozit

- [Readme-ul rădăcină al depozitului](../Readme.md)
- [Documentație (Docs)](../Docs/Readme.md) — inclusiv [AndroidManifest.xml](../Docs/Concepts-tools/AndroidManifest.md), [Activity](../Docs/Concepts-tools/Activity.md) și [ciclul de viață](../Docs/Concepts-tools/lifecycle.md)
- [Proiecte](../Projects/Readme.md)
- Lista tabulară alternativă (engleză): [android_2026_2027_concepts.md](android_2026_2027_concepts.md)
