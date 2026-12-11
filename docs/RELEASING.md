# Releasing

A Git tag triggers the [release workflow](../.github/workflows/release.yml).
It runs tests, builds a signed APK, and publishes a GitHub Release with the
APK and its checksum.

## Versioning

- Set `versionName` and `versionCode` in `app/build.gradle.kts`.
- Use a tag in the form `vX.Y.Z`. The workflow requires the tag version to
  match `versionName`.
- Increase `versionCode` for every release so Android can install it as an
  update.
- The `## X.Y.Z` section in `CHANGELOG.md` becomes the release notes.
  Tags with a hyphen, such as `v1.3.0-beta.1`, are marked as prereleases.

## One-time signing setup

Keep the signing key and passwords outside the repository. The example uses
`~/.viewowl/`.

```bash
mkdir -p ~/.viewowl
keytool -genkeypair -v \
  -keystore ~/.viewowl/release.jks \
  -alias viewowl \
  -keyalg RSA -keysize 4096 -validity 10000
chmod 600 ~/.viewowl/release.jks
```

Add the four GitHub Actions secrets under **Settings → Secrets and variables
→ Actions** or set them from the terminal.

```bash
base64 < ~/.viewowl/release.jks | tr -d '\n' | gh secret set VIEWOWL_KEYSTORE_BASE64
gh secret set VIEWOWL_KEYSTORE_PASSWORD
gh secret set VIEWOWL_KEY_ALIAS       # e.g. viewowl
gh secret set VIEWOWL_KEY_PASSWORD
```

Back up the `.jks` file and passwords securely. Android requires the same
signing key to install new builds as updates to existing installations.

## Publish a version

1. Bump `versionName` and `versionCode` in `app/build.gradle.kts`.
2. Add a `## X.Y.Z` section to `CHANGELOG.md`.
3. Commit and push `main`.
4. Create and push a tag.

   ```bash
   git tag -a v1.3.0 -m "ViewOwl 1.3.0"
   git push origin v1.3.0
   ```

5. Track the workflow in **Actions** and find the result under **Releases**.

## Workflow steps

1. Verify that the tag matches `versionName`.
2. Check that the signing secrets are available and report any missing values.
3. Run `check`, `lintRelease`, and `assembleRelease`.
4. Verify the signature with `apksigner verify`.
5. Publish `viewowl-X.Y.Z.apk`, `SHA256SUMS`, and the changelog entry.

## Signed local build

Local builds use the same signing settings. Supply your keystore configuration
to Gradle.

```bash
VIEWOWL_KEYSTORE_PATH=$HOME/.viewowl/release.jks \
VIEWOWL_KEYSTORE_PASSWORD=... \
VIEWOWL_KEY_ALIAS=viewowl \
VIEWOWL_KEY_PASSWORD=... \
./gradlew :app:assembleRelease
```

The signed APK is `app/build/outputs/apk/release/app-release.apk`.
Without the signing configuration, Gradle produces
`app-release-unsigned.apk`. Updates to a signed installation require a
matching signature.
