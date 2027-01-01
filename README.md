# GitPulse

A lightweight Android client for GitHub, built with Kotlin and Jetpack Compose. Follow activity, read statistics and edit code without leaving the app.

## Features

- **Activity, Repos, Profile**: public events, repositories and account summary for any username
- **Stats**: contribution graph and top languages by repository and by commit
- **Inbox**: GitHub notifications
- **Code**: browse files, view them with syntax colors, edit and commit
- **Design**: floating dock, animated backdrop, System / GitHub Light / GitHub Dark themes, Tourney and JetBrains Mono fonts
- **Languages**: English and Indonesian

## Build

Push to `main`. The `BuildApk` workflow builds the APK and commits it to `build/GitPulse.apk`.

The APK is signed with a debug key that can differ between builds, so uninstall the old version before updating.

## Sign in

For one-tap browser sign-in, register a GitHub OAuth App with callback URL `gitpulse://auth`, then add the repository secrets `OAuthClientId` and `OAuthClientSecret`. Without them, the app signs in with a token generated in the browser.

The client secret is compiled into the APK and can be extracted from it.

## Permissions and security

| Scope | Used for |
|---|---|
| `repo` | Reading and changing your repositories |
| `notifications` | Inbox |
| `read:user` | Profile and statistics |

- The access token is encrypted with Android Keystore, and app backup is disabled.
- Commits go directly to the default branch.

## Project structure

```
App/src/main/java/Com/Xtm26/GitPulse
├── Core       Settings, translations, syntax highlighting
├── Data       Models and GitHub API client
├── Feature    One folder per screen
└── Ui         Theme, shared components, navigation
```

## Limitations

- README files are shown as plain text.
- Binary files cannot be opened in the editor.
- Without sign-in, GitHub limits requests to 60 per hour.

## Author

Teuku Maulana · [Portfolio](https://xtm26.vercel.app)
