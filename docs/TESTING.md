# Testy i dowody

## Automatyczne

```bash
./gradlew test detekt lintDebug :app:assembleDebug
```

Wynik: `BUILD SUCCESSFUL`.

- `:core:model:test` — 17 testów JVM: hit-test, lint, layout inference, IntRect.
- `detekt` — 0 zgłoszeń na wszystkich modułach.
- `lintDebug` — 0 błędów; 2 kosmetyczne ostrzeżenia (fullBackupContent,
  adaptive icon w `-v26`).
- Detekt config: `config/detekt/detekt.yml`.
- Raporty: `**/build/reports/detekt/detekt.xml`,
  `app/build/reports/lint-results-debug.html`.

## Ręczne na urządzeniu

Urządzenie: Samsung SM-S938B, Android 16 (API 36), 1080x2340, density 450.

Sprawdzone:

- [x] Instalacja i uruchomienie `MainActivity`.
- [x] Ekran startowy i status `ACCESSIBILITY ON`.
- [x] Usługa dostępności związana: `dumpsys accessibility` pokazuje
  `DevLens inspector` i `retrieveInteractiveWindows=true`.
- [x] Pływający lens widoczny nad Ustawieniami.
- [x] Picker: 139 węzłów, podświetlenie `TextView #title`,
  „Gwarancja i ochrona”.
- [x] Top bar „Details” → screenshot → `InspectorActivity`.
- [x] `App`, `Element`, `Layout`, `Hierarchy`, `Strings`, `Lint` renderują się.
- [x] Screenshot zapisany w `cache/inspection-*.png`.
- [x] Lint pokazuje realne ostrzeżenia (30 na Ustawieniach).
- [x] Strings pokazuje 24 wartości, 23 unikalne, duplikaty.
- [x] Brak crashy w `logcat` podczas przełączania zakładek.

Do finalnego retestu po ostatnich poprawkach (usunięcie martwej dolnej karty,
wcięcia drzewa, głębokie etykiety w Lincie) potrzebne jest stabilne urządzenie
bez równoległej interakcji użytkownika.

## Komendy pomocnicze

```bash
adb shell settings put secure enabled_accessibility_services \
  com.pc.devlens/com.pc.devlens.service.InspectorAccessibilityService
adb shell settings put secure accessibility_enabled 1
adb shell dumpsys accessibility | grep -E 'DevLens|Enabled services'
adb logcat -s DevLens
adb shell uiautomator dump /sdcard/window.xml
```
