# adb shell

<!-- TOC -->

- [adb shell](#adb-shell)
  - [Mod de rulare](#mod-de-rulare)
- [Comenzi în shell](#comenzi-în-shell)
  - [ls /](#ls)
  - [ls /etc](#ls-etc)
  - [ls /etc/init](#ls-etcinit)
  - [cat /proc/cpuinfo](#cat-proccpuinfo)
  - [ps -A](#ps--a)
- [Depanare aplicații](#depanare-aplicații)
- [getprop](#getprop)
- [Declanșarea reacțiilor procesului init la modificarea unor proprietăți](#declanșarea-reacțiilor-procesului-init-la-modificarea-unor-proprietăți)
- [excerpt din /system/etc/init/logcatd.rc (AOSP)](#excerpt-din-systemetcinitlogcatdrc-aosp)
- [(multe alte blocuri on property:, on restart, service ...)](#multe-alte-blocuri-on-property-on-restart-service)
- [Servicemanager](#servicemanager)
- [zygote](#zygote)

<!-- /TOC -->

ADB (Android Debug Bridge) este un instrument de linie de comandă care permite interacțiunea cu un dispozitiv Android pentru a efectua diverse acțiuni de dezvoltare și depanare. adb are mai multe subcomenzi, dintre care "shell" permite deschiderea unei console direct pe dispozitivul android. Comanda se poate rula pe dispozitive reale sau pe dispozitive emulate. 

Pentru a vedea dispozitivele conectate: 

```sh
adb devices
```

```text
List of devices attached
ZY224F8Q2G      device
emulator-5554   device
```

Orice comandă `adb` care țintește un dispozitiv folosește serialul din listă: `adb -s <serial> …`. Exemplu pentru emulator, respectiv telefon:

```sh
adb -s emulator-5554 shell
adb -s ZY224F8Q2G shell
```

## Mod de rulare

**One-shot** — o singură comandă pe device, apoi revenirea imediată în shell-ul PC:

```sh
adb -s emulator-5554 shell getprop ro.build.version.sdk
adb -s ZY224F8Q2G shell pm list packages
```

**Sesiune interactivă** — shell de pe device până la `exit` (sau `Ctrl+D`):

```sh
adb -s emulator-5554 shell
emu64xa:/ $ getprop ro.product.model
emu64xa:/ $ exit
```

**Fișiere binare** — `adb shell` poate altera output-ul (linii de text, CRLF). Pentru capturi de ecran, arhive sau orice flux binar se folosește `adb -s <serial> exec-out`:

```sh
adb -s emulator-5554 exec-out screencap -p > screen.png
adb -s emulator-5554 exec-out tar -C /sdcard -c mydir > backup.tar
```

# Comenzi în shell

O parte din comenzile de mai jos se rulează **în sesiunea interactivă** deschisă cu `adb -s emulator-5554 shell` (prompt `emu64xa:/ $`). Alternativ, one-shot: `adb -s emulator-5554 shell ls /`.

Shell-ul disponibil este o versiune redusă a `sh`:

```sh
adb -s emulator-5554 shell 'echo $SHELL'
```

```text
/system/bin/sh
```

## ls /

```
emu64xa:/ $ ls
acct        cache        debug_ramdisk    linkerconfig  odm_dlkm     sdcard                  system_dlkm
adb_keys    config       dev              lost+found    oem          second_stage_resources  system_ext
apex        d            etc              metadata      postinstall  storage                 vendor
bin         data         init             mnt           proc         sys                     vendor_dlkm
bugreports  data_mirror  init.environ.rc  odm           product      system
```

## ls /etc

(excerpt; listing truncated)

```
NOTICE.xml.gz        init                 passwd           selinux
audio_effects.xml    hosts                permissions      ueventd.rc
cgroups.json         mkshrc               preloaded-classes
group                public.libraries.txt   vintf
...
```

## ls /etc/init

(excerpt; fișiere `.rc` care pornesc servicii de sistem — listing truncated)

```
servicemanager.rc  zygote.rc          netd.rc         surfaceflinger.rc
logcatd.rc         apexd.rc           installd.rc     vold.rc
init.rc            ...
```

## cat /proc/cpuinfo

Informații despre procesor pe un dispozitiv emulat

```
processor       : 0
vendor_id       : GenuineIntel
cpu family      : 6
model           : 6
model name      : Android virtual processor
stepping        : 3
microcode       : 0x1
cpu MHz         : 0.001
cache size      : 16384 KB
physical id     : 0
siblings        : 4
core id         : 0
cpu cores       : 4
apicid          : 0
initial apicid  : 0
fpu             : yes
fpu_exception   : yes
cpuid level     : 28
wp              : yes
flags           : fpu de pse tsc msr pae mce cx8 apic sep mtrr pge mca cmov pse36 clflush mmx fxsr sse sse2 ht syscall nx lm rep_good nopl xtopology cpuid tsc_known_freq pni ssse3 cx16 sse4_1 sse4_2 x2apic popcnt tsc_deadline_timer hypervisor lahf_lm abm cpuid_fault pti
bugs            : cpu_meltdown spectre_v1 spectre_v2 spec_store_bypass l1tf mds swapgs itlb_multihit mmio_unknown
bogomips        : 5376.02
clflush size    : 64
cache_alignment : 64
address sizes   : 40 bits physical, 48 bits virtual
power management:

.....
```

Informații despre procesor pe un dispozitiv real (Motorola ZPlay — excerpt; un singur nucleu din opt, output din 2017)

```text
processor       : 0
model name      : ARMv7 Processor rev 4 (v7l)
CPU architecture: 7
...
Hardware        : Qualcomm Technologies, Inc MSM8953
Device          : albus
```

## ps -A

(excerpt de pe emulator API 34; în shell: `ps -A | head`, sau de pe PC: `adb -s emulator-5554 shell 'ps -A' | grep -E 'zygote|system_server|adbd'`)

```
USER           PID  PPID     VSZ    RSS WCHAN            ADDR S NAME
root            96     1 10857084   1600 0              0 S init
system         163     1 10854352   2688 0              0 S servicemanager
root           369     1 14305624  83804 0              0 S zygote64
shell          445     1 10845876   6308 0              0 R adbd
system         558   369 15883728 244440 0              0 S system_server
u0_a167       4137   369 14131564 201384 0              0 S com.android.systemui
...
```

# Depanare aplicații

Comenzi uzuale one-shot; serialul `emulator-5554` se înlocuiește cu cel din `adb devices`. În exemplele cu `| grep`, filtrarea rulează pe **PC-ul de dezvoltare** (tubul este în afara ghilimelelor).

**Pachete instalate** — nume complet `com.example.app`:

```sh
adb -s emulator-5554 shell pm list packages
adb -s emulator-5554 shell pm list packages | grep -i hello
```

**Pornire activitate** — componenta explicită `pachet/.NumeleActivitatii`:

```sh
adb -s emulator-5554 shell am start -n com.example.hello/.MainActivity
```

**Detalii pachet** — versiune, permisiuni, componente declarate:

```sh
adb -s emulator-5554 shell dumpsys package com.example.hello
```

**Starea activităților** — ce este în foreground / back stack (output mare; se filtrează pe PC). Etichetele din `dumpsys activity` **variază după versiunea Android**; pe build-uri noi pot apărea `topResumedActivity` / `ResumedActivity` în loc de `mResumedActivity`:

```sh
adb -s emulator-5554 shell dumpsys activity activities | grep -E 'ResumedActivity|mResumedActivity|Hist #'
```

# getprop

În Android, driverul de proprietăți de sistem (System Properties Driver) stochează variabile de configurare la nivel de platformă. Pentru depanare, valorile se citesc cu `getprop` pe dispozitiv (de obicei prin `adb -s <serial> shell getprop …`). Clasa `android.os.SystemProperties` aparține platformei și **nu este API public** pentru aplicații obișnuite din Play Store; codul de sistem și unele biblioteci o folosesc intern.

```sh
adb -s emulator-5554 shell getprop
adb -s emulator-5554 shell getprop ro.build.version.sdk
adb -s emulator-5554 shell getprop ro.product.model
adb -s emulator-5554 shell getprop | grep ro.build
```

Excerpt din output (`adb -s emulator-5554 shell getprop`):

```text
[init.svc.adbd]: [running]
[init.svc.zygote]: [running]
[ro.build.version.sdk]: [34]
[ro.build.version.release]: [14]
[ro.build.fingerprint]: [google/sdk_gphone64_x86_64/emu64xa:14/UE1A.230829.050/12077443:userdebug/dev-keys]
[ro.product.model]: [sdk_gphone64_x86_64]
[ro.hardware]: [ranchu]
[sys.usb.config]: [adb]
[sys.usb.state]: [adb]
[vendor.qemu.timezone]: [Europe/Bucharest]
...
```


# Declanșarea reacțiilor procesului init la modificarea unor proprietăți

Sistemul init al Androidului permite utilizarea proprietăților în scripturile de inițializare ale serviciilor.

Fișierul `logcatd.rc` (în AOSP sub `system/etc/init/`, pe shell adesea vizibil ca `/etc/init/logcatd.rc`) configurează serviciul logcatd, care gestionează capturarea și înregistrarea jurnalelor de sistem (logs) ale dispozitivului Android. Acest fișier este specific subsistemului init, responsabil pentru inițializarea serviciilor și proceselor la pornirea dispozitivului.


```text
# excerpt din /system/etc/init/logcatd.rc (AOSP)

on property:persist.logd.logpersistd.size=*
    setprop logd.logpersistd.size ${persist.logd.logpersistd.size}

on property:logd.logpersistd.enable=true && property:logd.logpersistd=logcatd
    mkdir /data/misc/logd 0750 logd log
    start logcatd

on property:logd.logpersistd.enable=false
    stop logcatd

service logcatd /system/bin/logcatd ...
    class late_start
    disabled
    user logd
    group log
```

(Fișierul complet conține mai multe tranziții `on property:` și opțiuni de rotație.)

La activarea depanării USB se setează de regulă proprietatea `sys.usb.config=adb`. Init reacționează în scripturile `.rc` importate (ex. `init.usb.rc`, `init.usb.configfs.rc`). Fragmentul de mai jos corespunde căii **fără configfs** (`configfs=0`); pe dispozitive recente, echivalentul folosește configfs, dar ideea rămâne: `on property:sys.usb.config=…` declanșează pornirea `adbd`. Exemplu (AOSP, dispozitive mai vechi sau ramură fără configfs):

```text
on property:sys.usb.config=adb && property:sys.usb.configfs=0
    write /sys/class/android_usb/android0/enable 0
    write /sys/class/android_usb/android0/idVendor 18d1
    write /sys/class/android_usb/android0/idProduct 4EE7
    write /sys/class/android_usb/android0/functions ${sys.usb.config}
    write /sys/class/android_usb/android0/enable 1
    start adbd
    setprop sys.usb.state ${sys.usb.config}
```

Punctul de intrare principal al init este `init.rc` (în AOSP: `system/etc/init/hw/init.rc`; pe shell poate apărea ca `/etc/init/hw/init.rc`). OEM-urile adaugă fragmente sub `vendor/etc/init/hw/`.


Fragment din `init.rc` (AOSP, excerpt — fișierul complet are mii de linii):

```text
import /init.environ.rc
import /system/etc/init/hw/init.usb.rc
import /init.${ro.hardware}.rc
import /vendor/etc/init/hw/init.${ro.hardware}.rc
import /system/etc/init/hw/init.usb.configfs.rc
import /system/etc/init/hw/init.${ro.zygote}.rc

on early-init
    write /proc/sys/kernel/sysrq 0
    mkdir /acct/uid
    ...

on boot
    ...
    trigger zygote-start
    ...

on property:sys.boot_completed=1
    ...

# (multe alte blocuri on property:, on restart, service ...)
```

Pe dispozitive actuale, echivalentul se află sub `/system/etc/init/hw/`, `/vendor/etc/init/hw/` și fragmente în `/system/etc/init/`.


# Servicemanager

Android ServiceManager este un component esențial al sistemului de operare Android, responsabil pentru gestionarea și furnizarea serviciilor între diferite procese. Acesta funcționează ca un registru centralizat, care permite aplicațiilor și componentelor sistemului să se conecteze și să interacționeze cu servicii partajate, cum ar fi serviciile de rețea, locație sau media. ServiceManager se află într-un proces de sistem dedicat și asigură comunicarea interproces între aplicații, facilitând accesul la resursele comune ale sistemului fără a necesita procese separate pentru fiecare serviciu.

Conținutul fișierului se poate citi astfel:

```sh
adb -s emulator-5554 shell cat /etc/init/servicemanager.rc
```

```text
service servicemanager /system/bin/servicemanager
    class core animation
    user system
    group system readproc
    critical
    file /dev/kmsg w
    onrestart setprop servicemanager.ready false
    onrestart restart --only-if-running apexd
    onrestart restart audioserver
    onrestart restart gatekeeperd
    onrestart class_restart --only-enabled main
    onrestart class_restart --only-enabled hal
    onrestart class_restart --only-enabled early_hal
    task_profiles ServiceCapacityLow
    shutdown critical
```

# zygote

Zygote este un proces esențial în sistemul de operare Android, responsabil pentru inițializarea și crearea altor procese Android. La pornirea unui dispozitiv Android, Zygote este lansat ca un proces de sistem, iar acesta încarcă bibliotecile și resursele comune necesare pentru aplicațiile Android. Când o aplicație Android este lansată, Zygote creează o copie a sa, un proces copil, care se inițializează rapid și partajează multe dintre resursele deja încărcate de Zygote, economisind astfel timp și resurse. Acest mecanism de clonare rapidă a proceselor este esențial pentru performanța și eficiența sistemului Android.


![boot stages](boot_1.png)


