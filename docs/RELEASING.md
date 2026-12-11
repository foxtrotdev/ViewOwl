# Wydania

Wydanie powstaje automatycznie z tagu Git. Workflow
[`release.yml`](../.github/workflows/release.yml) buduje podpisany APK,
uruchamia testy i publikuje GitHub Release z plikiem i sumą kontrolną.

## Zasady wersjonowania

- `versionName` i `versionCode` są w `app/build.gradle.kts`.
- Tag ma postać `vX.Y.Z` i musi być równy `versionName` — workflow zatrzyma
  się, gdy się nie zgadzają.
- `versionCode` musi rosnąć przy każdym wydaniu, inaczej Android nie pozwoli
  zainstalować aktualizacji.
- Sekcja `## X.Y.Z` w `CHANGELOG.md` trafia jako opis wydania.
  Wersje z myślnikiem, np. `v1.3.0-beta.1`, są oznaczane jako pre-release.

## Jednorazowa konfiguracja podpisywania

Klucz trzymaj **poza repozytorium** (np. w `~/.devlens/`). Nie commituj go
i nie wklejaj haseł do plików projektu.

```bash
mkdir -p ~/.devlens
keytool -genkeypair -v \
  -keystore ~/.devlens/release.jks \
  -alias devlens \
  -keyalg RSA -keysize 4096 -validity 10000
chmod 600 ~/.devlens/release.jks
```

Dodaj cztery sekrety w repozytorium GitHub (**Settings → Secrets and variables
→ Actions**), albo z terminala:

```bash
base64 < ~/.devlens/release.jks | tr -d '\n' | gh secret set DEVLENS_KEYSTORE_BASE64
gh secret set DEVLENS_KEYSTORE_PASSWORD
gh secret set DEVLENS_KEY_ALIAS       # np. devlens
gh secret set DEVLENS_KEY_PASSWORD
```

Zachowaj plik `.jks` i hasła w bezpiecznym miejscu. Utrata klucza oznacza,
że kolejnych wersji nie da się zainstalować jako aktualizacji poprzednich.

## Jak wydać wersję

1. Podnieś `versionName` i `versionCode` w `app/build.gradle.kts`.
2. Dopisz sekcję w `CHANGELOG.md` (nagłówek `## X.Y.Z`, bez `v`).
3. Zacommituj i wypchnij `main`.
4. Utwórz i wypchnij tag:

   ```bash
   git tag -a v1.3.0 -m "DevLens 1.3.0"
   git push origin v1.3.0
   ```

5. Workflow sam zbuduje i opublikuje wydanie. Postęp widać w zakładce
   **Actions**, a wynik w **Releases**.

## Co robi workflow

1. Sprawdza, że tag odpowiada `versionName`.
2. Przerywa z czytelnym błędem, jeśli brakuje sekretów podpisywania.
3. Uruchamia `check`, `lintRelease` i `assembleRelease`.
4. Weryfikuje podpis przez `apksigner verify`.
5. Publikuje `devlens-X.Y.Z.apk` i `SHA256SUMS` razem z opisem z changelogu.

## Podpisany build lokalny

Ten sam mechanizm działa poza CI — wystarczy wskazać keystore:

```bash
DEVLENS_KEYSTORE_PATH=$HOME/.devlens/release.jks \
DEVLENS_KEYSTORE_PASSWORD=... \
DEVLENS_KEY_ALIAS=devlens \
DEVLENS_KEY_PASSWORD=... \
./gradlew :app:assembleRelease
```

Wynik: `app/build/outputs/apk/release/app-release.apk`. Bez tych zmiennych
Gradle tworzy `app-release-unsigned.apk`, którego nie da się zainstalować
jako aktualizacji wersji podpisanej.
