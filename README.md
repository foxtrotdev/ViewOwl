# ViewOwl

**See beyond the screen.** Lupa do aplikacji na Androidzie: dotknij dowolnego
elementu na ekranie i zobacz, czym on naprawdę jest — jak nazywa się w kodzie,
gdzie leży, jaki ma rozmiar i czy osoba korzystająca z TalkBack w ogóle go
usłyszy.

<p align="center">
  <img src="docs/images/phone.png" width="290"
       alt="ViewOwl na telefonie: pomiar pionowego odstępu 53,3 dp między dwoma elementami Ustawień">
  <img src="docs/images/tablet.png" width="540"
       alt="ViewOwl na tablecie: podgląd ekranu po lewej, szczegóły wskazanego elementu po prawej">
</p>

Działa lokalnie, na Twoim telefonie lub tablecie. Bez konta, bez chmury,
bez uprawnień root.

## W trzech zdaniach

Aplikacja ViewOwl nakłada na ekran małą lupę. Dotknięcie lupy zamraża obraz
ekranu, a dotknięcie dowolnego elementu pokazuje jego szczegóły. Dzięki temu
widzisz to, co normalnie jest ukryte przed użytkownikiem i widoczne tylko
w narzędziach deweloperskich.

## Dla kogo

| Jeśli jesteś… | ViewOwl da Ci… |
| --- | --- |
| **Osobą nietechniczną** — testerem, projektantem, właścicielem aplikacji | Odpowiedź na pytanie „dlaczego ten przycisk jest taki mały?” albo „czy tego da się w ogóle użyć z TalkBack?” — bez proszenia programisty o zrzuty ekranu. |
| **Deweloperem Androida** | Rzeczywiste `viewId`, klasy widoków, bounds, marginesy i odstępy w dp, drzewo hierarchii oraz gotowy raport JSON/ZIP do zgłoszenia błędu. |
| **Osobą, która dopiero zaczyna kodować** | Podgląd tego, co robi kod: jak `TextView` wygląda na ekranie, czym są `android:id`, dp i drzewo widoków — na żywej aplikacji, nie na schemacie. |

## Co potrafi

| Funkcja | Co pokazuje | Po co |
| --- | --- | --- |
| **App** | Pakiet, wersję, SDK, daty instalacji, uprawnienia, aktywność, okna | Ustalić, z jaką wersją aplikacji rozmawiasz |
| **Element** | Klasę, `viewId`, tekst, opis dla TalkBack, hint, bounds, stany, akcje i extras | Sprawdzić, jak element nazywa się w kodzie |
| **Hierarchy** | Drzewo widoków z filtrowaniem i nawigacją rodzic/dziecko | Zobaczyć, kto czym zarządza |
| **Layout** | Heurystykę kontenera, geometrię, marginesy i mapę wizualną z klikalnymi prostokątami | Znaleźć źródło „rozjechanych” odstępów |
| **Strings** | Wszystkie teksty runtime, identyfikatory widoków, duplikaty i długości | Wyłapać niespójne etykiety i za długie teksty |
| **Lint** | Offline audyt: małe pola dotyku, brak etykiet, duplikaty ID, elementy poza ekranem | Znaleźć problemy z dostępnością bez podłączania komputera |
| **Measure** | Odstęp poziomy i pionowy między dwiema krawędziami, w dp | Odróżnić 8 dp od 12 dp bez zgadywania |
| **Eksport** | JSON, zrzut PNG albo paczka ZIP z oboma | Dołączyć dowód do zgłoszenia błędu |
| **Aktualizacje** | Sprawdzenie GitHub Releases, pobranie i instalacja nowszej wersji | Być na bieżąco bez szukania APK po sieci |

Podgląd skaluje się do ekranu: na telefonie zajmuje całość, a na tablecie
w poziomie dzieli ekran — zrzut po lewej, analizator po prawej.

## Pierwsze kroki

Nie musisz znać Androida ani programować. Potrzebujesz telefonu lub tabletu
z Androidem 8.0 (API 26) albo nowszym.

1. **Zainstaluj aplikację.** Pobierz plik APK z zakładki
   [Releases](../../releases) i otwórz go na urządzeniu. Android zapyta
   o zgodę na instalację z nieznanego źródła — to normalne przy aplikacjach
   spoza sklepu Play.
2. **Otwórz ViewOwl.** Na ekranie startowym włącz **Floating lens**.
3. **Włącz usługę dostępności.** ViewOwl otworzy właściwy ekran ustawień.
   Wybierz **ViewOwl**, a potem **Włącz**. Na Androidzie 13+ system może
   najpierw poprosić o zgodę na „ograniczone ustawienia” w informacjach
   o aplikacji.
4. **Wejdź w dowolną aplikację** i dotknij pływającej lupy.
5. **Dotknij elementu na podglądzie.** Szczegóły pojawią się pod zrzutem,
   a na tablecie po prawej stronie.
6. **Wróć do aplikacji** przyciskiem *Back to app*. Lupę wyłączysz znakiem
   `×`, a przywrócisz przełącznikiem w ViewOwl.
7. **Aktualizacje.** Karta **Updates** sprawdza GitHub Releases i pobiera
   nowszą wersję bez szukania APK w przeglądarce.

> ViewOwl nie wymaga konta. Inspekcja działa offline — internet jest potrzebny
> tylko do sprawdzenia aktualizacji.

## Przykłady użycia

- **„Ten przycisk jest za mały.”** — Lint pokaże, które pola dotyku mają
  mniej niż 48 dp, czyli mniej niż zaleca Android.
- **„Czy to ma opis dla TalkBack?”** — zakładka *Element* pokaże tekst,
  `contentDescription` i to, czy element jest w ogóle ogłaszany.
- **„Ile tu jest odstępu?”** — *Measure* zmierzy odległość między dwiema
  krawędziami i poda wynik w dp.
- **„Dlaczego ten tekst się ucina?”** — *Strings* pokaże pełną treść i jej
  długość, a podgląd pokaże realne miejsce na ekranie.

## Dla deweloperów

Wymagania: JDK 17, Android SDK z platformą 36 i Build Tools 35.0.0.
Ścieżkę SDK ustaw przez `ANDROID_HOME` albo prywatny plik `local.properties`
(nie trafia do repozytorium).

```bash
./gradlew --no-daemon check :app:lintRelease :app:assembleDebug
```

To polecenie uruchamia testy JVM, Detekt i Android Lint oraz buduje debug APK
w `app/build/outputs/apk/debug/app-debug.apk`. [Testy](docs/TESTING.md)

**Warianty i pakiety:**

| Wariant | `applicationId` | Nazwa | Kiedy |
| --- | --- | --- | --- |
| `debug` | `com.pc.viewowl.debug` | ViewOwl DEBUG | Praca lokalna, instalacja obok wersji produkcyjnej |
| `release` | `com.pc.viewowl` | ViewOwl | Wydania |

Debug ma dodatkowo odbiornik ADB do wywoływania inspekcji z komputera:

```bash
adb shell am broadcast -a com.pc.viewowl.DEBUG_PICK \
  -n com.pc.viewowl.debug/com.pc.viewowl.debug.DebugReceiver
adb shell am broadcast -a com.pc.viewowl.DEBUG_OPEN_REPORT \
  -n com.pc.viewowl.debug/com.pc.viewowl.debug.DebugReceiver
```

**Stos:** Kotlin 2.2, Jetpack Compose (Material 3), Hilt + KSP, MVVM +
StateFlow, multi-module z version catalog, Android Lint i Detekt.

```text
:app                     Hilt application, MainActivity, InspectorActivity
:core:model              czysty Kotlin: modele, hit-test, lint, layout inference
:core:data               repozytoria, ustawienia, PackageManager, kontrakty DI
:core:inspection         AccessibilityNodeInfo -> snapshot, eksport JSON/ZIP
:core:designsystem       motyw i komponenty Compose
:feature:home            ekran startowy + HomeViewModel
:feature:inspector       ekrany App/Element/Hierarchy/Layout/Strings/Lint
:service                 AccessibilityService, bubble, Compose overlay, screenshot
```

Kierunki zależności i przepływ raportu opisuje
[architektura](docs/ARCHITECTURE.md). Wydania buduje i publikuje
[GitHub Actions](.github/workflows/release.yml) — szczegóły w
[RELEASING](docs/RELEASING.md).

### Chcesz zajrzeć do kodu?

- `:core:model` to najprostsze miejsce na start — czysty Kotlin bez Androida,
  z testami, które pokazują, co robią funkcje.
- `:feature:inspector` pokazuje, jak model trafia na ekran w Compose.
- `:service` odpowiada za lupę, przechwycenie ekranu i nakładkę.

## Bezpieczeństwo i prywatność

- Inspekcja działa na urządzeniu i nie wysyła danych aplikacji do sieci.
- Jedyne połączenie sieciowe to sprawdzenie wydań na GitHubie: aplikacja pyta
  `api.github.com` o najnowszy tag i pobiera APK wyłącznie po Twoim dotknięciu.
- Przed instalacją pobrany plik musi zgadzać się z sumą SHA-256 z wydania
  i z podpisem zainstalowanej aplikacji; inaczej jest usuwany.
- `BIND_ACCESSIBILITY_SERVICE` — odczyt drzewa widoków, uruchamiany dopiero
  po dotknięciu lupy. ViewOwl nie zbiera danych w tle.
- `QUERY_ALL_PACKAGES` — wyłącznie lokalne metadane inspekowanej aplikacji.
- Zrzut ekranu jest opcjonalny i trafia do pamięci podręcznej aplikacji.
- Eksport uruchamia systemowe okno udostępniania — sam wybierasz odbiorcę.
- Repozytorium nie zawiera kluczy, keystore'ów ani plików `local.properties`.

## Czego ViewOwl nie zrobi

- Nie odczyta koloru tekstu, rozmiaru fontu ani nazw zasobów stringów
  z aplikacji trzecich — Android nie udostępnia ich przez accessibility.
- „Layout” to heurystyka geometrii, nie oryginalny XML ani kod Compose.
- Zrzut ekranu wymaga Androida 11+; okna z `FLAG_SECURE` będą czarne.
- Aplikacje Compose, Flutter i WebView mogą mieć uproszczone drzewo dostępności.
- Na niektórych ekranach systemowych Android zwraca `root=null` — wtedy
  drzewa interfejsu po prostu nie ma.
- Podgląd jest zamrożonym zrzutem. *Back to app* wraca do żywej aplikacji.

## Słowniczek

- **Accessibility (dostępność)** — systemowy mechanizm Androida, który pozwala
  aplikacjom czytać strukturę ekranu, żeby np. TalkBack mógł ją przeczytać.
- **`viewId`** — nazwa elementu w kodzie, np. `android:id/title`.
- **dp** — niezależna od gęstości jednostka miary Androida. 48 dp to mniej
  więcej 48 „punktów” niezależnie od tego, czy ekran jest gęsty, czy nie.
- **Hierarchia** — drzewo: ekran zawiera kontenery, a kontenery zawierają
  elementy. ViewOwl pokazuje to drzewo dosłownie.
- **TalkBack** — czytnik ekranu Androida dla osób niewidomych i słabowidzących.

## Współpraca

- Zgłoszenia: [Issues](../../issues) — szablony dla błędu i pomysłu.
- Zasady zmian w kodzie: [CONTRIBUTING](CONTRIBUTING.md).
- Problemy bezpieczeństwa zgłaszaj prywatnie: [SECURITY](SECURITY.md).
- Repozytorium: [github.com/foxtrotdev/viewowl](https://github.com/foxtrotdev/viewowl).

## Licencja

[MIT](LICENSE). Możesz używać, zmieniać i publikować kod, zachowując informację
o autorze.
