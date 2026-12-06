# Testy i dowody

## Automatyczne

```bash
./gradlew test detekt lintDebug :app:assembleDebug
```

Wynik: `BUILD SUCCESSFUL`.

- `:core:model:test` — 17 testów JVM: hit-test, lint, layout inference, IntRect.
- `detekt` — 0 zgłoszeń na wszystkich modułach.
- `lintDebug` — `No issues found` (0 błędów i 0 ostrzeżeń).
- Detekt config: `config/detekt/detekt.yml`.
- Raporty: `**/build/reports/detekt/detekt.xml`,
  `app/build/reports/lint-results-debug.html`.

## Overlay na urządzeniu

Urządzenie: Samsung SM-S938B, Android 16 (API 36), 1080x2340, density 450.
Build debug, usługa dostępności włączona przez ADB.

Sprawdzone:

- [x] Overlay otwiera się nad Ustawieniami; focus pozostaje na
  `com.android.settings` (brak przejścia do aktywności DevLens).
- [x] Tap w „Ustawienia” podświetla
  `TextView #collapsing_appbar_extended_title`; panel Element pokazuje dane.
- [x] Hierarchy: klik w `FrameLayout sesl_floating_toolbar_layout` przenosi
  podświetlenie na screenshot (ten sam overlay).
- [x] Panel zwijany/rozwijany z górnego paska; po zwinięciu widać cały ekran.
- [x] „Pick” niszczy overlay, robi nowy screenshot i otwiera nowy overlay.
- [x] „Close” zamyka overlay; Ustawienia zostają na wierzchu.
- [x] Layout: visual map pokazuje screenshot i prostokąty bez zielonej powłoki.
- [x] Strings: 21 wartości, 20 unikalnych, duplikaty.
- [x] Lint: 17 warningów, 0 błędów na Ustawieniach.
- [x] Copy JSON: 648 502 znaki, log `JSON copied`.
- [x] Share JSON: plik `devlens-report.json`, chooser
  `com.android.intentresolver`, brak `TransactionTooLargeException`.
- [x] Brak crashy w `logcat` (`FATAL EXCEPTION`).

Nie sprawdzono jeszcze:

- [ ] „App info” / „Uninstall” z panelu (kod zamyka overlay przed intentem).
- [ ] „Save JSON” w opcjonalnym pełnym raporcie.
- [ ] Bubble po zamknięciu overlayu przy `bubble_enabled=true`
  (użytkownik ma obecnie wyłączony bubble).
- [ ] Tablet / dark mode / obrót.

## Stary tryb pełnego raportu

`InspectorActivity` nadal istnieje jako opcjonalny statyczny raport (Home →
„Open full report”). Zapewnia zapis JSON. Główna inspekcja odbywa się w overlayu.

## Komendy pomocnicze

```bash
adb shell settings put secure enabled_accessibility_services \
  com.pc.devlens/com.pc.devlens.service.InspectorAccessibilityService
adb shell settings put secure accessibility_enabled 1
adb shell dumpsys accessibility | grep -E 'DevLens|Enabled services'
adb logcat -s DevLens
adb shell uiautomator dump /sdcard/window.xml
```
