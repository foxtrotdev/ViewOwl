# Zgłaszanie problemów bezpieczeństwa

Jeśli znalazłeś podatność w ViewOwl, **nie otwieraj publicznego issue** —
zamiast tego użyj prywatnego zgłoszenia GitHuba:

[Report a vulnerability](https://github.com/foxtrotdev/viewowl/security/advisories/new)

## Co jest w zakresie

- usługa dostępności (`:service`) i odczyt drzewa widoków,
- aktualizator: pobieranie APK, weryfikacja SHA-256 i podpisu,
- eksport JSON/ZIP i `FileProvider`,
- uprawnienia i konfiguracja manifestu.

## Poza zakresem

- treści ekranów, które sam inspekcjonujesz,
- działanie aplikacji trzecich,
- urządzenia z rootem lub zmodyfikowanym systemem.

## Czego oczekiwać

- Potwierdzenie przyjęcia zgłoszenia w ciągu 7 dni.
- Informacji o poprawce i wydaniu, gdy problem zostanie potwierdzony.
- Wspierane jest najnowsze wydanie; starsze wersje nie dostają poprawek.

W zgłoszeniu podaj wersję aplikacji (**Updates → Installed**), model urządzenia,
wersję Androida i kroki odtworzenia. Nie dołączaj keystore'ów, tokenów ani
danych osobowych.
