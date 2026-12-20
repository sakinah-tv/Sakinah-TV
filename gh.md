# Releasing Sakinah TV

How to version, build and publish a release on GitHub (`sakinah-tv/Sakinah-TV`). Run everything from
the repo root, with `TV` set to the test TV's address.

TVs and phones find a release by these exact names, so a release without them breaks installing and updating:

| Asset | Who downloads it |
|---|---|
| `sakinah-tv.apk` | The TV's own updater (`Updates.java`), the phone app (`Setup.java`), the page, the README, the Downloader code |
| `sakinah-tv-phone.apk` | The page and the README |

They all ask for `releases/latest`, which is the newest release that is neither a draft nor a pre-release.

## The signing key (read once)

Releases are **debug-signed** with `~/.android/debug.keystore`, on purpose: `tools/restore.sh` uses `run-as`, which needs a
debuggable build. **Every release must be signed with the same file.** With another key no TV can update: people would have
to uninstall and lose their settings.

- **Copy that file somewhere safe now, off this computer.** Losing it means losing the way to update every TV. Android
  Studio makes a new one without asking if it is missing.
- Its fingerprint: `keytool -list -v -keystore ~/.android/debug.keystore -storepass android | grep SHA256`. Write it in the
  first release's notes, and compare it before each release after that.
- Never put the file in this repo.

## Versions

- `versionName` is `MAJOR.MINOR`, with a patch for fixes only: `1.0`, `1.1`, `1.1.1`. The tag is `v` + that.
- `versionCode` goes up on every release. Android refuses a lower one. It started at 100, above Afnon's.
- Both apps carry the same version; raise both `app/build.gradle` and `installer/build.gradle`.

## Steps

1. **Start clean.** `git status` shows nothing unexpected; pull `main`.
2. **Raise the version** in both `build.gradle` files.
3. **Say what changed.** In `CHANGELOG.md`, `[Unreleased]` becomes `[X.Y] - YYYY-MM-DD`, with a new empty one above.
   `Text.news()` gets a group for X.Y on top, a few short lines, the same in both languages (Settings → Updates shows it).
4. **Build with the recordings in.**
   ```bash
   bash tools/fetch-adhans.sh && bash tools/fetch-announce.sh     # nothing to do if they are there
   ls app/src/main/assets/adhan/*.mp3 | wc -l                     # 16
   ls app/src/main/assets/announce/*.mp3 | wc -l                  # 12
   ./gradlew clean :app:assembleDebug :installer:assembleDebug :app:lintDebug
   node views/build.mjs --check && (cd site && npm run tokens:check && npm run build)
   cp app/build/outputs/apk/debug/app-debug.apk sakinah-tv.apk
   cp installer/build/outputs/apk/debug/installer-debug.apk sakinah-tv-phone.apk
   ```
5. **Check the APKs.** With the SDK's build-tools on the PATH:
   ```bash
   for f in sakinah-tv.apk sakinah-tv-phone.apk; do
     aapt dump badging $f | head -1; apksigner verify --print-certs $f | grep SHA-256; shasum -a 256 $f
   done
   ```
   The versions are the new ones and the certificate is the one above.
6. **Test on the TV**, installed over the previous release as people will have it: Home and every screen in both languages,
   `--es test reminder|call|banner|radio|ramadan|greeting`, the remote's buttons from inside another app, holding Volume, and
   a restart. `adb logcat -b crash -d` shows nothing new, above all nothing `IN SYSTEM PROCESS`.
7. **Commit and push** `main`, then publish:
   ```bash
   gh release create vX.Y sakinah-tv.apk sakinah-tv-phone.apk --repo sakinah-tv/Sakinah-TV \
     --target main --title "Sakinah TV X.Y · سكينة تي في" --notes-file notes.md
   ```
   `notes.md`: the CHANGELOG section with a line in Arabic, how to install (a link to the page), the two SHA-256 sums, and the
   credit to Afnon and to the adhan recordings. Use `--repo` every time: `gh` may otherwise pick Afnon's.
8. **Check it as a family would.** Open the page on a phone, install from it on a TV, and look in Settings → Updates on a TV
   with the previous version. Then delete the two APKs and `notes.md`.

## The first release only

- **Turn on the page.** GitHub → Settings → Pages → Source: GitHub Actions. The Site workflow publishes `site/` on each push
  to `main`; run it by hand once after turning Pages on. Publish the release first, or the page's buttons lead nowhere.
- **Check the short address.** `sakinah-tv.github.io` (`Brand.SITE`, the QR code under Settings → Support) is a repo of its own
  that forwards to the page at `/Sakinah-TV/`. Open it on a phone, and scan the code from a TV.
- **The Downloader code** is [1952786](https://aftv.news/1952786), made at [aftv.news](https://www.aftv.news) for the address of
  `sakinah-tv.apk` above. It is in `CODE` in `site/src/install/words.ts` and in both halves of the README. It keeps working for
  later releases, because the address always gives the latest.
- **Fill in `Brand.COFFEE`** when there is a page for it. Empty hides the cup on Home and its row in Settings.

## Android's developer verification

Since 30 September 2026, Android checks that apps from certain stores in Brazil, Indonesia, Singapore and Thailand are
registered by a verified developer. Direct downloads like these are not checked yet; they will be worldwide during 2027
([Google](https://developer.android.com/developer-verification/guides/faq)). Installing over ADB stays free of it, and that is how
the phone app puts Sakinah TV on the TV. The phone app itself, the Downloader route and the TV's own updates will be checked.

Both package names were registered with the signing key above on 2026-12-20, in a **limited distribution** account: once the
check applies, only devices authorised in the
[console](https://support.google.com/android-developer-console/answer/17131204) (50 at most) can install or update. Sharing with
anyone needs a **full distribution** account. One, named Sakinah TV, is verified (2026-12-20); the console's own transfer is
"coming soon", so moving both names and their key to it was asked of Google's support. Until that is done, keep both accounts and
change nothing in either. Afterwards, check that both names show Registered there with the key above. A new package name or
signing key has to be registered as well.

## If a release goes wrong

- A bad APK with the right tag: `gh release upload vX.Y sakinah-tv.apk --clobber`, then correct the sums in the notes.
- A bad release: publish `X.Y.1` with a higher `versionCode`. Never reuse a version code or move a pushed tag. TVs that already
  updated can only go forwards.
