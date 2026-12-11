# Współpraca

Dzięki, że chcesz pomóc. Ten plik opisuje najkrótszą drogę od pomysłu do
zaakceptowanej zmiany.

## Zanim zgłosisz problem

1. Sprawdź, czy nie ma już podobnego issue.
2. Sprawdź, czy używasz najnowszego wydania (**Updates → Installed**).
3. Przygotuj: wersję aplikacji, model urządzenia, wersję Androida i kroki.

Szablony: [błąd](.github/ISSUE_TEMPLATE/bug_report.md) i
[pomysł](.github/ISSUE_TEMPLATE/feature_request.md).

Problemy bezpieczeństwa zgłaszaj prywatnie — opisuje to
[SECURITY.md](SECURITY.md).

## Zmiana w kodzie

```bash
./gradlew check :app:lintRelease :app:assembleDebug
```

To samo uruchamia CI. Zmiana jest gotowa, gdy to polecenie przechodzi bez
błędów i bez nowych ostrzeżeń Linta/Detekta.

- Fork → branch → pull request. Jeden PR = jedna zmiana.
- Logikę domenową trzymaj w `:core:model` i dodawaj testy JVM.
- Nowe zależności uzasadnij w opisie PR.
- Zmiany UI dołącz ze zrzutem przed/po; sprawdź telefon i tablet.
- Nie commituj keystore'ów, `local.properties`, tokenów ani danych prywatnych.
- Kod i wkład objęte są licencją [MIT](LICENSE).

## Zgłaszanie zmian

- Krótki tytuł w trybie rozkazującym: `feat: add tablet split view`.
- Bez opisu, jeśli wystarcza tytuł; szczegóły idą do kodu i PR.
- Jeden commit = jedna logiczna zmiana, bez plików budowanych.

## Dobre praktyki

- Trzymaj się istniejącej architektury (`:core`, `:feature`, `:service`).
- Widoki i teksty muszą działać z TalkBack — ViewOwl jest narzędziem
  dostępności i sam powinien być dostępny.
- Pamiętaj o `minSdk` 26: nowsze API tylko za sprawdzeniem wersji.
