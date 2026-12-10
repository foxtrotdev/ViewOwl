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

## S21 FE (SM-G990B, Android 16, API 36)

- [x] Instalacja, start, usługa dostępności, bubble.
- [x] Overlay nad launcherem: 84 węzły; tap Chrome → highlight + Element.
- [x] Zakładki panelu (realne bounds: panel 936–2340, taby 1116–1260).
- [x] Hierarchy: rozwinięte 20 wierszy; tap w wiersz wybiera węzeł.
- [x] Bubble nie jest wypalony w screenshocie (160 ms po hide).
- [x] Edge Panel odfiltrowany (mikro-okno < 3% ekranu).
- [x] Ustawienia → Opcje programisty: `root=null`, brak drzewa; brak crasha.
- [x] Po reinstallu czyszczenie przez force-stop + re-enable usługi.

## Nie sprawdzono jeszcze

- [ ] „App info” / „Uninstall” z panelu (kod zamyka overlay przed intentem).
- [ ] „Save JSON” w opcjonalnym pełnym raporcie.
- [ ] Bubble po zamknięciu overlayu przy `bubble_enabled=true` na S21.
- [ ] Tablet / dark mode / obrót.
- [ ] Ekrany systemowe z `root=null` (wymagałyby fallbacku Assist API).

## Stary tryb pełnego raportu

`InspectorActivity` nadal istnieje jako opcjonalny statyczny raport (Home →
„Open full report”). Zapewnia zapis JSON. Główna inspekcja odbywa się w overlayu.

## Regresja podglądu na emulatorach API 36

Dowody znajdują się lokalnie w `captures/preview-2026-12-10/`. Oba AVD
działały w osobnych widocznych oknach. Na obu współistniały pakiety
`com.pc.devlens` i `com.pc.devlens.debug`.

- **Pixel 8, pion** — z Ustawień otwórz *Network & internet* i dotknij lupy.
  W pełnym podglądzie wybierz *Mobile network security* z samego dołu.
  Analizator pokazuje nazwę i `android:id/title`, a podgląd pokazuje zaznaczenie.
  **Full preview** zachowuje zaznaczenie. **Back to app** wraca do Ustawień,
  gdzie dotknięcie *VPN* otwiera ekran VPN. Dowody `final-phone-*.png`.
- **Pixel Tablet, poziom** — na głównym ekranie Ustawień dotknij lupy.
  W lewym podglądzie wybierz *Display & touch* z dolnego wiersza i sprawdź nazwę
  oraz `android:id/title` po prawej. **Hierarchy** zachowuje wybór, a **Capture again**
  pobiera nowy zrzut. Obrót do pionu i z powrotem przelicza układ i pobiera zrzut
  w bieżącej orientacji. Dowody `final-tablet-*.png`.
- **Lupa** — po zainstalowaniu i włączeniu usługi debug uruchom na dedykowanym
  Pixelu 8 z domyślną pozycją lupy
  `rtk bash docs/test-preview-lens.sh <serial> <katalog-dowodów>`.
  Test przełącza `×` nad Ustawieniami, sprawdza stan przełącznika w DevLens
  i przywraca lupę. Oczekiwany kod 0. Poprzedni APK zwrócił 1,
  a aktualny 0 w `final-lens-regression.log`.
- **Geometria podglądu** — `rtk ./gradlew :core:model:test` sprawdza wybór
  dolnego elementu, proporcje, marginesy i ostatni piksel zrzutu.

## Regresja celów dotykowych

- **Pixel 8** — w Ustawieniach otwórz *Network & internet* i uruchom lupę.
  Wybierz **Zoom in**, przesuń obraz do dołu i dotknij *Mobile network security*.
  Szczegóły pokazują właściwy tekst i identyfikator `android:id/title`.
- **Hierarchy** — po wskazaniu powyższego elementu uruchom
  `rtk bash docs/test-hierarchy-touch.sh <serial> <katalog-dowodów>`.
  Test na pełnym raporcie sprawdza pokazanie wskazanego wiersza, cel 48 dp,
  zwinięcie, zaznaczenie etykietą i ponowne rozwinięcie.
- **Pixel Tablet w poziomie** — w podglądzie głównego ekranu Ustawień
  wybierz *Display & touch*. W **Hierarchy** użyj chevronu i sprawdź stan
  przed i po przełączeniu. Powiększ podgląd, przeciągnij go i wybierz
  podpis *Do Not Disturb, Bedtime* pod *Modes*. **Fit screen** przywraca
  cały obraz i zachowuje zaznaczenie.

Zrzuty i logi znajdują się w `captures/inspector-touch/`.

## Paleta i czytelność

Zapisz zrzut ekranu głównego DevLens w pionie na Pixelu 8 i uruchom
`rtk python3 docs/check-palette.py <zrzut.png>` z dostępnym Pillow.
Test sprawdza kolory na obrazie, kontrast tekstu oraz jasne ikony paska systemowego.
Zrzuty i pomiary z bieżącej palety są w `captures/palette/`.

## Komendy pomocnicze

```bash
adb shell settings put secure enabled_accessibility_services \
  com.pc.devlens.debug/com.pc.devlens.service.InspectorAccessibilityService
adb shell settings put secure accessibility_enabled 1
adb shell dumpsys accessibility | grep -E 'DevLens|Enabled services'
adb logcat -s DevLens
adb shell uiautomator dump /sdcard/window.xml
```
