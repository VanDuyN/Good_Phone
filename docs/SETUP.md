# Setup and troubleshooting

## What you need

- JDK 17. Android Studio brings one; on the command line, `java -version` or `JAVA_HOME` decides.
- The Android SDK with platform 36. Gradle downloads missing parts when their licences are accepted.
- `local.properties` with `sdk.dir=/path/to/Android/sdk`, or the variable `ANDROID_HOME`. Android Studio writes the file for you; it stays out of git.
- A running [goodphone-backend](https://github.com/VanDuyN/goodphone-backend).

## Where the app looks for the server

The address is fixed when the app is built.

| The app runs on | Build with | Also needed |
|---|---|---|
| Emulator | `./gradlew installDevDebug` | nothing |
| Phone on USB | `./gradlew installDevDebug -Pgoodphone.apiBaseUrl=http://localhost:4000/` | `adb reverse tcp:4000 tcp:4000` after every reconnect |
| Phone on the same Wi-Fi | `./gradlew installDevDebug -Pgoodphone.apiBaseUrl=http://192.168.1.20:4000/`, with your computer's address | The computer's firewall lets port 4000 through |
| A real server | `./gradlew assembleProdRelease -Pgoodphone.apiBaseUrl=https://your-server/` | A signing key |

To avoid typing it each time, put `goodphone.apiBaseUrl=...` in `~/.gradle/gradle.properties`. That file is yours alone; the project's `gradle.properties` is shared.

## Signing a release

The project builds an unsigned APK. Create a key once, keep it and its passwords outside the repository, and sign with the tools of the SDK:

```bash
keytool -genkeypair -keystore ~/goodphone.jks -alias goodphone -keyalg RSA -keysize 4096 -validity 10000
zipalign -p 4 app/build/outputs/apk/prod/release/app-prod-release-unsigned.apk aligned.apk
apksigner sign --ks ~/goodphone.jks --out goodphone.apk aligned.apk
```

An app can only be updated with the key that signed it before. A lost key means a new app. Before the first release, replace the application id `com.example.goodphone`: Google Play refuses ids that start with `com.example`.

## The build fails

| Message | Cause and cure |
|---|---|
| `The prod flavour needs the backend address` | Pass `-Pgoodphone.apiBaseUrl=https://your-server/`. It must start with `https://` and end in `/`. |
| `SDK location not found` | Neither `local.properties` nor `ANDROID_HOME` names the SDK. |
| `Android Gradle plugin requires Java 17` | Gradle runs on an older Java. Set `JAVA_HOME`, or in Android Studio choose the Gradle JDK. |
| Lint reports a new issue | Every warning counts as an error. Fix it; `app/lint-baseline.xml` is only for what was there before. |
| `ArchitectureTest` fails | A class depends on something its layer may not know. The message names both; the rules are in [ARCHITECTURE.md](ARCHITECTURE.md). |

## The app cannot reach the server

1. Open `/health` under the same address in the browser of the phone or emulator. If that fails too, the problem is the server, the firewall or a missing `adb reverse`.
2. If the browser works, the app was built with another address. Build it again.
3. `localhost` on a phone is the phone itself; it only works together with `adb reverse`.
4. A `prod` build never uses `http`.

A `dev` build notes each request in Logcat under the tag `Http`, without headers, bodies or search terms: `adb logcat -s Http`.

## Other questions

- **Signed out by surprise.** The session ends when the password changes, when the account is deleted, and when a refresh token is used twice more than 30 seconds apart. Seeding a new database ends every session as well.
- **No mail with the reset code.** The development server writes it to its log; look for `mail not sent`.
- **The app crashed.** The last crash is kept in the app's private files:

  ```bash
  adb shell run-as com.example.goodphone.dev cat files/last_crash.txt
  ```
