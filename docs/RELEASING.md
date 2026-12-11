# Releasing

A Git tag triggers the [release workflow](../.github/workflows/release.yml).
It runs tests, builds a signed APK, and publishes a GitHub Release with the
APK and its checksum.

## First push from the release workstation

Use two sibling checkouts containing the reviewed commits. The default names
are `my-developer-assistant` and `my-developer-assistant-mcp`. The scripts accept
an alternate MCP path. Create empty repositories named `foxtrotdev/ViewOwl` and
`foxtrotdev/viewowl-mcp` if needed. Choose their visibility and enable Actions.
Sign in to GitHub CLI with write access to both repositories and permission to
push workflow files. For a GitHub CLI OAuth login, use
`gh auth refresh -h github.com -s workflow` if the token lacks this scope.
Git can report a successful dry run even when GitHub will reject the workflow
files during a real push. Run these commands from the Android checkout.

```sh
./scripts/retire-local-tags.sh
./scripts/first-push.py check
./scripts/first-push.py push
```

The first command moves known pre-GitHub tags into local recovery refs under
`refs/archive/pre-github-tags/`. The check prints both source SHAs and performs
a dry run. The push creates GitHub `main` directly from each reviewed checkout.
Existing local branches and remotes are preserved. Repeating the command
recognizes an already published SHA. An unexpected remote ref stops the operation.

Check **Actions** in both repositories after the push. The Android workflow
uploads the debug and unsigned release APKs. The MCP workflow uploads the wheel
and source archive. Create the first release tag when ready to publish.

## Versioning

- Set `versionName` and `versionCode` in `app/build.gradle.kts`.
- Use a tag in the form `vX.Y.Z`. The workflow requires the tag version to
  match `versionName`.
- Increase `versionCode` for every release so Android can install it as an
  update.
- The `## X.Y.Z` section in `CHANGELOG.md` becomes the release notes.
  Tags with a hyphen, such as `v1.3.0-beta.1`, are marked as prereleases.

## One-time signing setup

Use the existing ViewOwl signing key to keep installed apps updatable. Keep the key and passwords outside the repository. For a new signing identity only, the example uses `~/.viewowl/`.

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
base64 < ~/.viewowl/release.jks | tr -d '\n' | gh secret set --repo foxtrotdev/ViewOwl VIEWOWL_KEYSTORE_BASE64
gh secret set --repo foxtrotdev/ViewOwl VIEWOWL_KEYSTORE_PASSWORD
gh secret set --repo foxtrotdev/ViewOwl VIEWOWL_KEY_ALIAS       # e.g. viewowl
gh secret set --repo foxtrotdev/ViewOwl VIEWOWL_KEY_PASSWORD
```

Back up the `.jks` file and passwords securely. Android requires the same
signing key to install new builds as updates to existing installations.

## Publish a version

1. Bump `versionName` and `versionCode` in `app/build.gradle.kts`.
2. Add a `## X.Y.Z` section to `CHANGELOG.md`.
3. Commit and push `main`.
4. Create and push a tag.

   ```bash
   tag="v$(sed -n 's/^ *versionName = "\(.*\)"$/\1/p' app/build.gradle.kts)"
   git tag -a "$tag" -m "ViewOwl ${tag#v}" &&
     git push https://github.com/foxtrotdev/ViewOwl.git "refs/tags/$tag"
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
