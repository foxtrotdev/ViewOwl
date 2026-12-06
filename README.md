# DevLens

DevLens to lokalny inspektor interfejsu Androida.
Działa lokalnie, bez roota i bez uprawnienia do internetu.

## Co potrafi

- **App** — pakiet, wersja, SDK, daty instalacji, uprawnienia, aktywność, okna.
- **Element** — klasa, `viewId`, tekst, contentDescription, hint, bounds, stany,
  akcje, zakresy, kolekcje i extras.
- **Hierarchy** — drzewo widoków z filtrowaniem i nawigacją po rodzicach/dzieciach.
- **Layout** — heurystyka kontenera, geometria, marginesy oraz mapa wizualna
  z screenshotem i klikalnymi prostokątami.
- **Strings** — wszystkie teksty runtime, identyfikatory widoków, duplikaty i długości.
- **Lint** — offline audyt: małe targety dotyku, brak etykiet, duplikaty ID,
  elementy poza ekranem i inne.
- **Frozen overlay** — tap elementu od razu otwiera panel nad screenshotem
  aplikacji. Bez przechodzenia do osobnej aktywności; hierarchia podświetla
  elementy w tym samym oknie.
- **Eksport JSON** — kopiowanie i udostępnianie jako plik; pełny raport ma
  dodatkowo zapis do pliku.
- **Screenshot** — przez `AccessibilityService.takeScreenshot` (Android 11+).

## Architektura

```text
:app                     Hilt application, MainActivity, InspectorActivity
:core:model              czysty Kotlin: modele, hit-test, lint, layout inference
:core:data               repozytoria, ustawienia, PackageManager, kontrakty DI
:core:inspection         AccessibilityNodeInfo -> snapshot, eksport JSON
:core:designsystem       motyw i komponenty Compose
:feature:home            ekran startowy + HomeViewModel
:feature:inspector       ekrany App/Element/Hierarchy/Layout/Strings/Lint
:service                 AccessibilityService, bubble, Compose overlay, screenshot
```

- Kotlin 2.2, Jetpack Compose (Material 3), Hilt + KSP, MVVM + StateFlow.
- Multi-module + version catalog (`gradle/libs.versions.toml`).
- Overlay hostuje `ComposeView` z własnym `LifecycleOwner`/`SavedStateRegistryOwner`
  (Java bridge dla Android-only `ViewTree*`).
- Android Lint i Detekt włączone dla wszystkich modułów.
- Testy JVM dla logiki domenowej (`:core:model`).

## Build

Wymagania: JDK 17+, Android SDK z `compileSdk 36`, `local.properties` z
`sdk.dir=...`.

```bash
./gradlew :app:assembleDebug
./gradlew test detekt lintDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Instalacja i pierwsze uruchomienie

1. Zainstaluj APK: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
2. Otwórz DevLens.
3. Włącz usługę w **Ustawienia → Dostępność → DevLens inspector**.
   Na Androidzie 13+ może być najpierw potrzebne „Zezwalaj na ustawienia
   ograniczone” w informacjach o aplikacji.
4. Otwórz dowolną apkę i tapnij pływający lens.
5. Tapnij element. Panel inspektora otworzy się **od razu**, nad zamrożonym
   screenshotem aplikacji.

> DevLens nie jest domyślnym asystentem. Nie wymaga Google Play ani konta.

## Jak działa overlay

- Aplikacja pod spodem pozostaje widoczna jako screenshot; nie jest interaktywna.
- Tap w dowolny element nad panelem zmienia zaznaczenie i podświetlenie.
- Klik w wiersz w **Hierarchy** podświetla ten sam element na screenshocie.
- Panel zwijasz/rozwijasz przyciskiem `▾`/`▴` w panelu lub w górnym pasku.
- **Pick** robi nowy snapshot, **Close** zamyka overlay.
- **Export → Copy JSON** kopiuje raport; **Share JSON** wysyła plik
  `devlens-report.json` przez `FileProvider`.
- **App info**, **Uninstall** i **Share** zamykają overlay przed otwarciem
  systemowego ekranu, żeby nie zasłaniać go warstwą accessibility.

## Prywatność i uprawnienia

- Brak `INTERNET` — dane nie opuszczają urządzenia.
- `BIND_ACCESSIBILITY_SERVICE` — odczyt drzewa widoków na wyraźne żądanie.
- `QUERY_ALL_PACKAGES` — wyłącznie lokalne metadane inspekowanej apki.
- Screenshot jest opcjonalny i zapisywany w cache aplikacji.

## Ograniczenia

- Android nie udostępnia w accessibility koloru tekstu, rozmiaru fontu ani nazw
  zasobów stringów aplikacji trzecich; DevLens pokazuje wartości runtime.
- „Layout” to heurystyka geometrii, nie oryginalny XML/Compose.
- Screenshot wymaga API 30+; okna `FLAG_SECURE` będą czarne.
- Compose/Flutter/WebView mogą mieć uproszczone drzewo dostępności.
- Overlay jest zamrożony: aplikacja pod spodem nie przyjmuje dotyku do momentu
  zamknięcia panelu. To celowe, zgodne z modelem sesji asystenta.
- Niektóre ekrany systemowe (np. Samsung „Opcje programisty”) zwracają
  `root=null` w accessibility; DevLens nie pokaże dla nich drzewa. To
  ograniczenie API — oryginał używał `AssistStructure`, które je widzi.
- Na Samsungu Edge Panel jest mikro-oknem; DevLens odfiltrowuje okna poniżej
  3% ekranu, żeby nie analizować przypadkowego overlayu.
- „Open full report” w Home otwiera opcjonalny statyczny raport z zapisem JSON;
  główna inspekcja odbywa się w overlayu.

## Debug (tylko build debug)

```bash
adb shell am broadcast -a com.pc.devlens.DEBUG_PICK \
  -n com.pc.devlens/.debug.DebugReceiver
adb shell am broadcast -a com.pc.devlens.DEBUG_OPEN_REPORT \
  -n com.pc.devlens/.debug.DebugReceiver
```

## Dokumentacja

- `docs/TESTING.md` — dowody i komendy testowe.
- `PLAN.md` — checklista i status prac.
