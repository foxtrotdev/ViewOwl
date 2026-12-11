# DevLens

DevLens to lokalny inspektor interfejsu Androida na telefony i tablety.
Pływająca lupa otwiera podgląd ekranu, na którym możesz wskazać element
i odczytać jego właściwości, położenie oraz miejsce w hierarchii.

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
- **Podgląd aplikacji** — cały zrzut mieści się w podglądzie, a tap pokazuje
  szczegóły elementu. Na poziomym tablecie podgląd jest po lewej, a analizator po prawej.
- **Measure** — odstęp między dwiema krawędziami w dp. Ponowne dotknięcie
  wybranego elementu odznacza go, a **Reset** czyści parę.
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
- Kierunki zależności i przepływ raportu opisuje [architektura](docs/ARCHITECTURE.md).

## Build

Potrzebujesz JDK 17 oraz Android SDK z platformą 36 i Build Tools 35.0.0.
Ścieżkę SDK ustaw przez `ANDROID_HOME` albo prywatny plik `local.properties`.

```bash
./gradlew --no-daemon check :app:lintRelease :app:assembleDebug
```

Polecenie uruchamia testy JVM, Detekt i Android Lint oraz buduje debug APK
w `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions wykonuje tę
samą kontrolę. [Testy](docs/TESTING.md)

## Instalacja i pierwsze uruchomienie

1. Zainstaluj APK: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
2. Otwórz **DevLens DEBUG**. Wersja debug ma pakiet `com.pc.devlens.debug`.
3. Włącz usługę w **Ustawienia → Dostępność → DevLens DEBUG**.
   Na Androidzie 13+ może być najpierw potrzebne „Zezwalaj na ustawienia
   ograniczone” w informacjach o aplikacji.
4. Otwórz aplikację do analizy i tapnij pływającą lupę.
5. Tapnij element w podglądzie, żeby wyświetlić jego szczegóły.

> DevLens nie jest domyślnym asystentem. Nie wymaga Google Play ani konta.

## Jak działa overlay

- Telefon otwiera **pełny podgląd**. Po tapnięciu elementu pokazuje szczegóły
  poniżej zrzutu. **Full preview** powiększa zrzut z aktualnym zaznaczeniem.
- Na szerokim ekranie w poziomie tap w podgląd po lewej od razu aktualizuje analizator po prawej.
- Kliknięcie wiersza w **Hierarchy** podświetla element w podglądzie. Osobny
  przycisk ze strzałką rozwija lub zwija gałąź.
- **Zoom in** powiększa zrzut. Przeciągnij go, aby dotrzeć do elementu przy
  krawędzi, albo wybierz **Fit screen**, żeby wrócić do całego obrazu.
- **Back to app** wraca do działającej aplikacji. **More → Capture again** pobiera nowy zrzut.
- `×` przy pływającej lupie ją wyłącza. Przywraca ją przełącznik **Floating lens** w DevLens.
- **More → Copy JSON** kopiuje raport, a **Share JSON** wysyła plik
  `devlens-report.json` przez `FileProvider`.
- **More → Share capture (ZIP)** udostępnia raport i obraz z tego samego przechwycenia.
- Opcjonalny [lokalny MCP](docs/MCP.md) odczytuje ZIP lub pobiera bieżący ekran
  z DevLens DEBUG przez ADB. Jego kod znajduje się w osobnym repozytorium.
- **App info**, **Uninstall** i **Share** zamykają overlay przed otwarciem
  systemowego ekranu, żeby nie zasłaniać go warstwą accessibility.

## Prywatność i uprawnienia

- DevLens przetwarza dane na urządzeniu. Udostępnienie eksportu uruchamia systemowe menu.
- `BIND_ACCESSIBILITY_SERVICE` — odczyt drzewa widoków na wyraźne żądanie.
- `QUERY_ALL_PACKAGES` — wyłącznie lokalne metadane inspekowanej apki.
- Screenshot jest opcjonalny i zapisywany w cache aplikacji.

## Ograniczenia

- Android nie udostępnia w accessibility koloru tekstu, rozmiaru fontu ani nazw
  zasobów stringów aplikacji trzecich; DevLens pokazuje wartości runtime.
- „Layout” to heurystyka geometrii, nie oryginalny XML/Compose.
- Screenshot wymaga API 30+; okna `FLAG_SECURE` będą czarne.
- Compose/Flutter/WebView mogą mieć uproszczone drzewo dostępności.
- Podgląd używa zamrożonego zrzutu. **Back to app** wraca do działającej aplikacji.
- Na niektórych ekranach systemowych, np. „Opcje programisty” na Samsungu,
  Android może zwrócić `root=null`. Drzewo interfejsu jest wtedy niedostępne.
- Na Samsungu Edge Panel jest mikro-oknem; DevLens odfiltrowuje okna poniżej
  3% ekranu, żeby nie analizować przypadkowego overlayu.
- „Open full report” w Home otwiera opcjonalny statyczny raport z zapisem JSON;
  główna inspekcja odbywa się w overlayu.

## Debug (tylko build debug)

```bash
adb shell am broadcast -a com.pc.devlens.DEBUG_PICK \
  -n com.pc.devlens.debug/com.pc.devlens.debug.DebugReceiver
adb shell am broadcast -a com.pc.devlens.DEBUG_OPEN_REPORT \
  -n com.pc.devlens.debug/com.pc.devlens.debug.DebugReceiver
```

## Dokumentacja

- `docs/TESTING.md` — dowody i komendy testowe.
- `docs/MCP.md` — eksport przechwycenia do lokalnego MCP na Macu.
- `PLAN.md` — checklista i status prac.
