# Contributing

## Before opening an issue

1. Check for an existing issue that covers the problem.
2. Check your installed version against the latest release in **Updates → Installed**.
3. Include the app version, device model, Android version, and steps to reproduce.

Use the [bug report](.github/ISSUE_TEMPLATE/bug_report.md) or
[feature request](.github/ISSUE_TEMPLATE/feature_request.md) template.
Follow [SECURITY.md](SECURITY.md) for private vulnerability reports.

## Code changes

```bash
./gradlew check :app:lintRelease :app:assembleDebug
```

CI runs the same command. It should pass without errors or new Android Lint
or Detekt warnings.

- Fork the repository, create a branch, and open one pull request per change.
- Keep domain logic in `:core:model` and add JVM tests.
- Explain any new dependencies in the pull request.
- For UI changes, include before and after screenshots and test on a phone
  and a tablet.
- Keep keystores, `local.properties`, tokens, and private data outside Git.
- Code and contributions are covered by the [MIT license](LICENSE).

## Commits

- Use a short imperative title such as `feat: add tablet split view`.
- Use the title alone when it describes the change. Put details in the code
  or pull request.
- Keep each commit focused on one logical change. Leave build outputs out
  of Git.

## Guidelines

- Follow the existing boundaries between `:core`, `:feature`, and `:service`.
- Check that views and text work with TalkBack.
- The minimum SDK is 26. Check the Android version before using newer APIs.
