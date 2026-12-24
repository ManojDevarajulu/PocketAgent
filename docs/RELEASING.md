# Releasing

Never attach a debug APK (`app-debug.apk`) to a release. A debuggable app lets anyone with USB debugging
access to the phone run code as the app and reach its saved data.

## Create the signing key once

Keep it outside the repository and back it up. Android only installs an update signed with the same key.

```bash
keytool -genkeypair -keystore pocketagent-release.p12 -storetype PKCS12 -alias pocketagent \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Pocket Agent"
```

Then create `keystore.properties` in the project root (Git ignores it):

```properties
storeFile=C:/path/to/pocketagent-release.p12
storePassword=your-password
keyAlias=pocketagent
keyPassword=your-password
```

## Each release

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
2. `./gradlew test :app:assembleRelease`
3. `bash scripts/check-release-apk.sh app/build/outputs/apk/release/app-release.apk`
4. Install that APK on a real phone and try a task.
5. Rename it `pocket-agent-v<version>.apk` and attach it to the GitHub release.

## Moving from v0.2.0

v0.2.0 was signed with a debug key, so the next version cannot update it. Say in the release notes that users
must uninstall first and then enter their API key again.
