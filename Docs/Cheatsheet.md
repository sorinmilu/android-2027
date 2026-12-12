# Sdk tools

<!-- TOC -->

- [Sdk tools](#sdk-tools)
  - [Lista pachetelor deja instalate](#lista-pachetelor-deja-instalate)
  - [Lista tuturor pachetelor disponibile (inclusiv cele neinstalate)](#lista-tuturor-pachetelor-disponibile-inclusiv-cele-neinstalate)
  - [Filtrare după API level (exemplu API 34)](#filtrare-după-api-level-exemplu-api-34)
  - [Instalarea unei imagini de sistem (și alte pachete; căile folosesc `/`)](#instalarea-unei-imagini-de-sistem-și-alte-pachete-căile-folosesc)
  - [Instalare multiplă (exemplu minim)](#instalare-multiplă-exemplu-minim)
  - [Actualizare / ștergere pachet](#actualizare-ștergere-pachet)
- [Devices](#devices)
  - [Crearea unui dispozitiv virtual (profil de formă, ex. `medium\_phone`; numele AVD = numele profilului)](#crearea-unui-dispozitiv-virtual-profil-de-formă-ex-medium_phone-numele-avd-numele-profilului)
  - [Lista dispozitivelor virtuale existente](#lista-dispozitivelor-virtuale-existente)
  - [Ștergere dispozitiv virtual](#ștergere-dispozitiv-virtual)
  - [Pornire dispozitiv virtual (binarul `emulator`, nu `android emulator start`)](#pornire-dispozitiv-virtual-binarul-emulator-nu-android-emulator-start)
  - [Oprire dispozitiv virtual](#oprire-dispozitiv-virtual)
  - [Instalare](#instalare)
  - [Dezinstalare](#dezinstalare)
- [Build, clean](#build-clean)
- [ScrCpy](#scrcpy)

<!-- /TOC -->

## Lista pachetelor deja instalate

    android sdk list

## Lista tuturor pachetelor disponibile (inclusiv cele neinstalate)

    android sdk list --all

## Filtrare după API level (exemplu API 34)

    android sdk list --all | findstr android-34 [Windows]
    android sdk list --all | grep android-34 [Linux]

    android sdk list --all "system-images/*android-34*"
    android sdk list --all "platforms/*"
    android sdk list --all "build-tools/*"

## Instalarea unei imagini de sistem (și alte pachete; căile folosesc `/`)

    android sdk install system-images/android-34/google_apis/x86_64

## Instalare multiplă (exemplu minim)

    android sdk install platform-tools emulator platforms/android-34 build-tools/34.0.0

## Actualizare / ștergere pachet

    android sdk update
    android sdk update platforms/android-34
    android sdk remove platforms/android-33


# Devices

## Crearea unui dispozitiv virtual (profil de formă, ex. `medium_phone`; numele AVD = numele profilului)

    android emulator create --list-profiles
    android emulator create medium_phone

## Lista dispozitivelor virtuale existente

    android emulator list
    android emulator list --long

## Ștergere dispozitiv virtual

    android emulator remove medium_phone
    android emulator remove --force medium_phone

## Pornire dispozitiv virtual (binarul `emulator`, nu `android emulator start`)

    emulator -list-avds
    emulator -avd <AVD_name>   (snapshot dacă există)
    emulator -avd <AVD_name> -no-snapshot-load   (boot rece)
    emulator -avd <AVD_name> -no-window   (fără fereastră)

## Oprire dispozitiv virtual

    android emulator stop <AVD_name>

## Instalare

    adb devices   (listează dispozitivele pornite/conectate)
    adb -s emulator-5554 install app/build/outputs/apk/debug/app-debug.apk


## Dezinstalare

    aapt dump badging apk_name.apk | findstr package   (numele pachetului, dacă nu este cunoscut)
    adb shell ps | findstr akrilki
    adb uninstall ro.makore.akrilki_032


# Build, clean

În directorul aplicației

    gradle build
    gradle clean


# ScrCpy

    scrcpy --help afișează toate opțiunile disponibile
    scrcpy --max-size 1024 reduce dimensiunea ferestrei afișate
    scrcpy --bit-rate 2M reduce lățimea de bandă video
    scrcpy --record file.mp4 pornește înregistrarea ecranului
    scrcpy --stay-awake menține ecranul telefonului pornit
    scrcpy --crop 1080:1920:0:0 afișează doar o porțiune din ecranul telefonului
