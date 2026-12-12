---
name: android-concept-app
description: >-
  Plans and builds minimal Android concept demo apps under
  android-2027/Concepts. Use when creating, planning, or implementing a course
  concept app (ApplicationConfiguration, Activity, Context, Views, Resources,
  EventHandling, ViewBinding, ViewModel, etc.), or when the user asks for the
  next concept demo.
disable-model-invocation: true
---

# Android concept app

Plan and build one minimal teaching app per Android concept under
`android-2027/Concepts/`.

## When invoked

1. Read [android_2026_2027_concepts.md](../../../android-2027/Concepts/android_2026_2027_concepts.md) for concept number, name, and session.
2. Inspect 1–2 sibling apps under `android-2027/Concepts/` for Gradle shape, package style, and `Readme.md` tone.
3. Run **Plan** first unless the user already attached an approved plan and said to implement it.
4. After the user explicitly approves the plan (or says to build now), run **Build**.

## Plan

Do **not** write app files during Plan. Do **not** treat a first draft as final.

### Grill until satisfied

Before writing the plan document, interview the user with clarifying questions.
Keep grilling across turns until the user clearly says they are satisfied
(e.g. “looks good”, “satisfied”, “approve”, “implement”, “build it”).

Ask focused questions about, at least:

- Teaching goal: what students must see or do after running the app
- Scope: what belongs in this demo vs what stays out (related concepts later)
- Demo surface: programmatic UI vs XML layout vs resources-first vs Logcat
- Manifest size: minimal vs intentionally rich (only when that is the lesson)
- Interactions: buttons, rotation, Home/back, permissions, network, etc.
- Dependencies beyond `androidx.appcompat:appcompat` (only if required)
- Naming: folder `N-ConceptName`, package `ro.makore.<name>`, launcher label
- Verification: assemble only vs also `adb install` / Logcat filters
- Readme language and depth

Rules for grilling:

- Prefer short batches of concrete questions (about 3–6), not a questionnaire dump
- Challenge vague answers (“minimal”, “show how it works”) with sharper alternatives
- Reflect back a one-paragraph understanding and ask what is wrong or missing
- Repeat: ask again about unresolved points until the user is satisfied
- Only then produce the final plan

### Plan output

After satisfaction, write a short plan covering:

- Folder: `android-2027/Concepts/N-ConceptName`
- Package / `applicationId`: `ro.makore.<name>`
- Teaching focus (one sentence)
- What stays minimal
- Key files and what each teaches
- User-visible behavior / how to exercise the concept
- Build verify steps (`gradle :app:assembleDebug`, optional install/Logcat)

Stop and wait for explicit implement/build approval unless already given.

## Build

Implement exactly the approved plan. No extras.

1. Scaffold a single-module Gradle app matching sibling concepts:
   - Root: `settings.gradle`, `build.gradle` (AGP **9.5.3** `apply false`), `gradle.properties`
   - Module `app/`: `build.gradle`, `proguard-rules.pro`, `src/main/...`
   - No `gradlew` unless the user asks
   - `compileSdk` / `targetSdk` **36**, `minSdk` **24**, Java **17**
   - Default dependency: `androidx.appcompat:appcompat:1.7.0` only
2. Implement the smallest demo that still teaches the concept clearly.
3. Write `Readme.md` with: Concept → Structură (tree) → Compilare, instalare și rulare.
4. Verify from the project folder:

```bash
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
gradle :app:assembleDebug
```

5. If the plan requires install/Logcat, run those too; otherwise stop after a successful assemble.

## Conventions

- Java for these demos unless the user asks otherwise
- No tests unless requested
- One concept focus; related APIs only when needed to make the lesson runnable
- Prefer programmatic UI when the lesson is not about layouts/resources/events-in-XML
- When the lesson **is** layouts, resources, or XML `android:onClick`, keep Java thin
- Match existing Readme style (Romanian course prose is fine; keep build commands copy-pasteable)
- Respect scope exclusions in the concepts inventory (no WorkManager, BroadcastReceiver, etc., unless the user overrides)

## Reference apps

See [examples.md](examples.md) for which existing demos to copy as shape templates.
