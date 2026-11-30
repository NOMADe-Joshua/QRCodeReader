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

1. Give them a **download link** to `app-universal-release.apk`. It works on every
   phone, so nobody has to know what CPU theirs has — worth the extra 15 MB.

   Do not mail the file: Gmail and most other providers silently block `.apk`
   attachments, and renaming it to get around that only moves the problem to the
   recipient. Use a link instead (see *Publishing a release* below), or hand the
   file over by USB or a local transfer like Quick Share.
2. They tap the file in their Downloads / file manager.
3. Android asks to allow installs from that app (Settings → *Install unknown
   apps* → allow for the browser or file manager it came from). This is a
   one-time per-source setting.
4. Play Protect may show *"Unsafe app blocked"* because the app is not from the
   Play Store. They tap **More details → Install anyway**. This is expected for
   any sideloaded app and not a sign of a problem.

## Publishing a release

The repo is on GitHub, so a release page is the cheapest way to hand out a stable
download link — no Play Store, no developer fee, no account needed to download:

```bash
./gradlew.bat assembleRelease
gh release create v1.1 \
    app/build/outputs/apk/release/app-universal-release.apk \
    app/build/outputs/apk/release/app-arm64-v8a-release.apk \
    --title "Lab QR Scanner 1.1" \
    --notes "Export filter by status, CSV only, redesigned UI."
```

Send people the release URL; they tap the universal APK and install it. For each
new version, bump `versionCode`/`versionName` and run the same command with the
next tag.

Note the repo is public, so anything you attach to a release is world-readable.
Nothing secret ships inside the APK, and the keystore is gitignored — but if you
would rather the app not be downloadable by strangers, make the repo private
(release assets then require a GitHub login) or use Firebase App Distribution,
which is free and invites testers by email address.

If your colleagues will be updating often, point them at
[Obtainium](https://github.com/ImranR98/Obtainium): they paste the repo URL once
and the app then tracks your GitHub releases and offers updates automatically —
the closest you get to Play Store convenience without the Play Store.

### Important for updates

Always build with the **same** `release-key.jks`. Android refuses to install an
update signed with a different key — the recipient would have to uninstall the
app first, which deletes their scan history. Keep the keystore and
`keystore.properties` backed up somewhere safe; they are deliberately not in git.

Bump `versionCode` in `app/build.gradle.kts` for every release you hand out,
otherwise Android will not treat the new APK as an upgrade.
