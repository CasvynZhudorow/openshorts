# OpenShorts

Android client for free, openly licensed short films from the Internet Archive.
No account, no login, no donation, no paywall, no analytics.

- Kotlin + Jetpack Compose, Media3 (ExoPlayer) player, HLS ready
- Sources: `archive.org` public collections (default feed: Prelinger Archives) and any `mediatype:movies` search
- Permissions: `INTERNET` only
- Search history and last-played items stay on the device (SharedPreferences)

## Build

CI builds and signs every push to `main`; the APK lands in the workflow artifacts.
Pushing a tag like `v1.0.0` also attaches it to a GitHub release.

```bash
gradle assembleRelease   # unsigned, needs Gradle 8.13+ and the Android SDK
```

Signing uses three repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEYSTORE_ALIAS`.

## Adding a source

Everything network-facing lives in `IaApi.kt`: `search()` returns `Item`s, `playUrl()` maps an item to a playable URL.
Swap in your own catalog or a licensed API by implementing those two functions.

## License

App code: MIT. Content is not included — it is streamed from the Internet Archive under
whatever license each item carries (many are public domain, some are not).
