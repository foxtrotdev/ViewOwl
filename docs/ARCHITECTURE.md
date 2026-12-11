# Architektura ViewOwl

ViewOwl jest modularną aplikacją Android. Główna ścieżka używa pływającej
lupy i nakładki inspektora. Osobna aktywność służy do oglądania pełnego raportu.

| Warstwa | Moduły | Odpowiedzialność |
| --- | --- | --- |
| Domena | `:core:model` | Modele, geometria, hit-test, analiza układu i reguły dostępności w czystym Kotlinie |
| Adaptery Androida | `:core:data`, `:core:inspection` | Kontrakty, stan inspekcji, preferencje, metadane pakietów, odczyt widoków i eksport |
| Prezentacja | `:feature:home`, `:feature:inspector`, `:core:designsystem` | Compose, ViewModel, stan ekranu i wspólne komponenty |
| Uruchomienie | `:app`, `:service` | Hilt, aktywności, usługa dostępności, cykl życia nakładki i zrzut |

```mermaid
flowchart TD
    Entry["app i service"] --> Feature["feature:home / feature:inspector"]
    Entry --> Platform["core:data / core:inspection"]
    Feature --> Platform
    Feature --> Design["core:designsystem"]
    Feature --> Model["core:model"]
    Platform --> Model
```

Usługa dostępności pobiera drzewo widoków i obraz. Odczyt Androida zostaje
przekształcony w `InspectionSnapshot`. Nakładka i pełny raport korzystają z
tych samych modeli. Hipotezy układu i obliczenia dp należą do modelu, a
formaty JSON i ZIP do adaptera inspekcji.

Kontrakty repozytoriów są zgrupowane z implementacjami w `:core:data`.
Hilt przekazuje kontrakty do ViewModeli, a inspektor korzysta bezpośrednio
z adaptera eksportu. To świadome granice obecnego projektu. Rozdzielenie
kontraktów albo wprowadzenie przypadków użycia będzie zasadne, gdy pojawi
się kolejny adapter lub przepływ wymagający współdzielonej logiki.

Wariant debug udostępnia chronione punkty wejścia dla ADB. Wariant
release zawiera produkcyjny inspektor i systemowy eksport. Wydania buduje
[GitHub Actions](../.github/workflows/release.yml), a opis procesu jest
w [RELEASING](RELEASING.md).
