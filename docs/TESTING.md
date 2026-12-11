# Weryfikacja ViewOwl

## Testy i analiza statyczna

```sh
./gradlew --no-daemon check :app:lintRelease :app:assembleDebug
```

Polecenie uruchamia testy JVM, Detekt i analizę Android Lint dla debug oraz
aplikacji release. APK debug jest w `app/build/outputs/apk/debug/`.
Ten sam zestaw uruchamia [Android CI](../.github/workflows/android.yml).

Osobne zadanie CI skanuje całą historię pod kątem sekretów (`gitleaks`).
Lokalnie:

```sh
gitleaks detect --source . --no-git --redact
gitleaks detect --source . --redact --log-opts="--all"
```

- `:core:model` sprawdza między innymi hit-test, geometrię podglądu, pomiar
  odstępów, reguły dostępności i zgodność kolejnych odczytów ekranu.
- `:core:inspection` sprawdza strukturę eksportu ZIP, zgodność PNG oraz
  ponowny zapis raportu bez obrazu.
- Detekt używa `config/detekt/detekt.yml`. Raporty analiz są w
  katalogach `build/reports` modułów.

## Test na urządzeniu

1. Zainstaluj **ViewOwl DEBUG** i włącz usługę dostępności.
2. Otwórz Ustawienia Androida, dotknij lupy i wybierz element w dolnej
   części podglądu. Na telefonie powinny otworzyć się szczegóły. Na tablecie
   w poziomie powinny pojawić się po prawej.
3. Wybierz **Measure**. Zaznacz dwa elementy, powiększ podgląd i sprawdź,
   czy wynik w dp się zachował. Dotknij ponownie jednego z elementów, a
   potem wybierz inny i sprawdź nowy wynik.
4. W **Hierarchy** rozwiń gałąź i wybierz wiersz. Zaznaczenie powinno być
   widoczne na podglądzie. Użyj **Back to app**, żeby wrócić do Ustawień.
5. Ukryj lupę przyciskiem **×**. Przywróć ją przełącznikiem w ViewOwl.

W katalogu `docs/` są dodatkowe scenariusze ADB na dedykowanym emulatorze
Pixel 8. Skrypty używają jego współrzędnych dotyku.

- `test-preview-lens.sh` sprawdza ukrycie i przywrócenie lupy.
- `test-hierarchy-touch.sh` sprawdza oddzielne obszary wyboru i rozwijania.
  Przed uruchomieniem wskaż **Mobile network security** w podglądzie
  **Network & internet**.

Zrzuty i raporty z testów urządzeniowych zapisuj w ignorowanym `captures/`.

## Test aktualizacji

1. Otwórz ViewOwl na urządzeniu z internetem. Karta **Updates** pokazuje
   zainstalowaną wersję oraz wynik sprawdzenia GitHub Releases.
2. Gdy repozytorium nie ma wydań, komunikat brzmi **No releases published yet**.
   Po opublikowaniu nowszego tagu pojawia się **Download update**.
3. Dotknij **Download update** i sprawdź pasek postępu. Po pobraniu przycisk
   zmienia się w **Install update**, a Android prosi o zgodę na instalację.
4. Plik z niezgodną sumą SHA-256 albo innym podpisem jest usuwany i pokazuje
   błąd — bez pytania o instalację.
5. **GitHub** i **Open GitHub** otwierają repozytorium w przeglądarce.

Wydania sprawdza dodatkowo workflow [Release](../.github/workflows/release.yml):
tag `vX.Y.Z` uruchamia `check`, `lintRelease` i `assembleRelease`, a wynik
trafia do GitHub Releases. Opis procesu: [RELEASING](RELEASING.md).
