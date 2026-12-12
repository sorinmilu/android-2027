# Reference concept apps

Use these as shape templates when planning or building a new concept app.

| Folder | Lesson emphasis | Copy when… |
|---|---|---|
| `1-ApplicationConfiguration` | Large `AndroidManifest.xml`, tiny activity that dumps merged config | Manifest / config is the teaching surface |
| `2-Activity` | Lifecycle callbacks, Logcat + on-screen journal, programmatic UI | Lifecycle / Activity behavior |
| `3-ApplicationContext` | Custom `Application` class + Context API report | Application vs Activity context |
| `4-ViewsAndLayouts` | Rich `activity_main.xml`, thin `MainActivity` | Layout / ViewGroup / ConstraintLayout |
| `5-ApplicationResources` | `res/` tree (`values`, `values-ro`, drawables, styles) | Resources / `R` / qualifiers |
| `6-EventHandling` | Listeners in Java + one XML `android:onClick` | Event listeners / callbacks |

## Shared Gradle shape

Sibling apps share:

- Plugin management + `dependencyResolutionManagement` in `settings.gradle`
- Root `build.gradle`: `com.android.application` version `9.5.3` `apply false`
- `gradle.properties`: `org.gradle.jvmargs`, `android.useAndroidX=true`
- App module: namespace/`applicationId` under `ro.makore.*`, no wrapper

## Readme skeleton

```markdown
# N-ConceptName

## Concept
[One short paragraph: what is taught and where the lesson lives]

## Structură
[Directory tree]

## Compilare, instalare și rulare
[ANDROID_HOME, gradle :app:assembleDebug, optional adb install / logcat]
```
