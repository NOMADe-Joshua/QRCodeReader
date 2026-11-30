QR Code Scanner for KIT LTI Inventory system

## Build

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew.bat assembleRelease
```

Release builds are minified with R8 and split per CPU architecture. The output
lands in `app/build/outputs/apk/release/`:

| File | Size | For |
| --- | --- | --- |
| `app-arm64-v8a-release.apk` | ~10 MB | every modern phone — **this is the one to hand out** |
| `app-armeabi-v7a-release.apk` | ~8 MB | very old 32-bit phones |
| `app-x86_64-release.apk` | ~11 MB | emulators |
| `app-universal-release.apk` | ~25 MB | all of the above in one file, if you don't want to ask |

`./update-phone.sh` builds and installs onto a USB-connected phone (needs
developer options + USB debugging).

## Giving the app to someone without Play Store or Android Studio

The release APK is already signed with the key in `release-key.jks`, so it can be
installed directly. The recipient needs nothing but the file.

1. Send them `app-arm64-v8a-release.apk` — mail attachment, a cloud-storage link,
   a USB cable, whatever is convenient. If you are not sure what phone they have,
   send `app-universal-release.apk` instead; it works on everything.
2. They tap the file in their Downloads / file manager.
3. Android asks to allow installs from that app (Settings → *Install unknown
   apps* → allow for the browser or file manager it came from). This is a
   one-time per-source setting.
4. Play Protect may show *"Unsafe app blocked"* because the app is not from the
   Play Store. They tap **More details → Install anyway**. This is expected for
   any sideloaded app and not a sign of a problem.

If you expect to ship updates regularly, a GitHub release page (public repo) or
Firebase App Distribution (private, invite by email, notifies testers about new
versions) is more comfortable than mailing files around — both still avoid the
Play Store.

### Important for updates

Always build with the **same** `release-key.jks`. Android refuses to install an
update signed with a different key — the recipient would have to uninstall the
app first, which deletes their scan history. Keep the keystore and
`keystore.properties` backed up somewhere safe; they are deliberately not in git.

Bump `versionCode` in `app/build.gradle.kts` for every release you hand out,
otherwise Android will not treat the new APK as an upgrade.
