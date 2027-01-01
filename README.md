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

1. On GitHub open **Settings → Developer settings → OAuth Apps → New OAuth App**.
2. Enable **Device Flow** and copy the **Client ID**.
3. In GitPulse open **Settings**, paste the Client ID and tap **Sign in with GitHub**.

Stats, Inbox and editing require sign-in.

## Permissions and security

| Scope | Used for |
|---|---|
| `public_repo` | Committing edits to public repositories |
| `notifications` | Inbox |
| `read:user` | Profile and statistics |

- No client secret is stored in the app.
- The access token is kept unencrypted in app-private storage, and app backup is disabled.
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
