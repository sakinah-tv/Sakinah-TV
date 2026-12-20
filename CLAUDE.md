# Sakinah TV (سكينة تي في): notes for Claude

Sakinah TV is an Android TV home screen (HOME launcher) built around the prayer day: a bento grid with the next prayer and
its countdown in an arched window (a different Muslim country each day), weather, Quran and radio, the apps used most,
offline prayer times, Qibla, the adhan at prayer time, reminders, adhkar, and Friday, Ramadan and Eid modes.
It is the maintainer's own app, built on Afnon (github.com/egyjs/afnon-android-tv-launcher, MIT), whose fixes must stay
mergeable: `docs/from-afnon.md` says what is kept the same and how to merge. App ID `tv.sakinah.home`, phone app
`tv.sakinah.phone`; Java packages stay `tv.afnon.home` and `tv.afnon.installer`, so write components in full
(`tv.sakinah.home/tv.afnon.home.MainActivity`). Repo: github.com/sakinah-tv/Sakinah-TV. Its name, repo and
links are in `Brand.java`.

Read `README.md` (features, install, TCL notes) and `CONTRIBUTING.md` (the rules below in full) before larger work.
Releasing: `gh.md`. History: `CHANGELOG.md`. Design spec: `afnon-mihrab/HANDOFF.md` (`afnon-mihrab/design/` is Afnon's old look).
Machine- and TV-specific details (TV address, adb path) live in `CLAUDE.local.md`, which is not committed.

## Target device

TCL 55P7K, Google TV, Android 12, 1920×1080, ~1.8 GB RAM, weak GPU, D-pad remote only. Everything is checked on the
real TV over ADB, never just in the build.

## Hard rules

- Plain Java + Android Views. One dependency (adhan-java). No AndroidX, Kotlin or Compose.
- No blur, video or shadows; animate transform/opacity only. No new timers or background services: prayer checks
  share one 15 s timer in the accessibility service.
- No network access except the stream being played (`Radio.STATIONS`, `Surahs`; hosts listed in the README's Privacy
  section), the weather card (`Weather`: Open-Meteo over HTTPS, only the chosen city's coordinates, at most
  hourly and only while Home is in front, nothing when it is off) and updates (`Updates`): GitHub, once a week from Home
  (off with its switch) or when OK is pressed on the row; a download only on OK.
  No analytics, ads or feeds.
- Colours/sizes/timings from `afnon-mihrab/tokens.json` (generated into `Tokens.java`, `colors.xml` and the site's
  `tokens.css` by `cd site && npm run tokens`; never edit those by hand). Night mode's colours are
  `tokens.night.json`; colours are read when a view is built, so never copy one into a `static final`. Every string in Arabic and English in
  `Text.java`. Arabic (RTL) is the
  default; check RTL and LTR. No letter-spacing on Arabic. Quranic text uses Amiri and must be exact (surah:ayah).
- One look: every screen stands on `Backdrop.page` with `Glass` panes and `Sky`'s surface colours. Token names are Afnon's
  (`GOLD_400` is turquoise); don't rename them.
- D-pad focus is explicit per screen, with Left/Right swapped in RTL.
- Never commit `state/`, `local.properties`, APKs or the adhan MP3s (no licence; `tools/fetch-adhans.sh` downloads
  them). No personal data in screenshots or logs (Wi-Fi names, IPs, serials).

## Build, install, test

```bash
export TV=<ip>:5555                 # the tools refuse to run without it
bash tools/install.sh               # fetch adhans (first time), assembleDebug, install, set HOME, grants, a11y service
bash tools/shot.sh home             # screenshot -> state/shots/home.png (look at it)
adb -s $TV shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test friday   # ramadan|lastten|fitr|adha|newyear|mawlid|arafah|ashura|greeting|now|reminder|call|banner|announce|radio
```

`tools/env.sh` finds adb itself (PATH, then `local.properties` sdk.dir, ANDROID_HOME, default SDK folders);
`ADB_BIN` overrides. Other tools: `disable.sh`/`enable.sh` (stock apps, logged to `state/disabled.log`),
`restore.sh` (back to stock and uninstall, then reboot).

Keys injected with `adb shell input keyevent` do not reach the accessibility service: test remote buttons with the
real remote, and ask the user to press them. `adb shell getevent -lt` and `logcat | grep handleKeyBefore` show what
a button sends and who handled it.

## Architecture

- `MainActivity` Home · `PrayerDayActivity` today's prayers + Qibla · `AdhkarActivity` · `AllAppsActivity` ·
  `SettingsActivity` · `SetupActivity` first run · `NowActivity` the call · `AfnonDream` screensaver ·
  `ScreenOffActivity` radio with the panel off (TCL Audio Only). `Screen` is their base (choosers, surahs, QR pages).
- What sounds at a prayer: `Prefs.sound(prayer)` (full adhan, spoken, silent), `Prefs.silenceAll`, `AdhanVolume` for a muted TV.
  Until `Prefs.cityConfirmed`, nothing sounds. `Text` says what will be heard from the same values: keep them together.
- `Adhkar` reads `assets/adhkar.txt` (`@ both|am|pm times|source ar|source en`, the Arabic, the English). Morning is Fajr to
  Dhuhr, evening Asr to Isha; the place is kept per day. Every text needs a checked source.
- `LiveMp3` feeds Cairo's stream to MediaPlayer: MediaTek's MP3 reader scans a variable-bitrate file to its end, which a live one
  hasn't got. Any other live MP3 of variable bitrate needs it too (`Station.variable`).
- `Surahs`: a surah is a `Radio.Station` (id `surah`), so the card, screensaver and screen-off view need nothing special;
  `Radio` keeps the place and goes on to the next.
- `PrayerDay`, `Prefs` (cities and methods), `Reminders`, `Adhans`, `Radio`/`RadioBars`, `Apps` (launching and order),
  `Usage` (opens per app, half-life 14 days, counted from `RemoteKeys`' window events and `Apps.launch`), `Weather`.
- Home is a bento grid (`tokens.json` `layout.bento`; layout and focus map in HANDOFF.md). The apps re-sort only when
  Home comes back to the front (`updateApps`), never while it is being looked at. Favourites (pref `favourites`, set by
  the phone installer) only give the starting order.
- The window's view is the day's country: `Views` reads `assets/views.txt`, written by `node views/build.mjs` from the drawings
  in `views/` (never edit the txt). The phone app copies the same file at build time (`installer/` `Window`).
- The background is one bitmap: `Backdrop` draws the page, the `Dome` and Home's card grounds on a worker thread (a plain
  half-size one shows first), keyed by what it shows. `Sky` holds the colours of the hour and the occasion, `Occasion`
  the Hijri dates, `WindowView` Home's window (`Scenes` has its shapes), `Greeting` the full-screen wish, shown once per
  occasion (pref `greeted`). Pref `occasions`: `all`/`no_mawlid`/`off`. On these screens take surfaces and secondary text
  from `sky` (`card()`, `raised()`, `quiet()`, `hint()`), not `Tokens.LAPIS_*`.
- `RemoteKeys` is the accessibility service. It is always on, so it also hosts `PrayerWatch` (reminders, banner,
  the call). Turning it off stops the call to prayer.
- Android removes a force-stopped app's accessibility service from `enabled_accessibility_services` (TV cleaners
  force-stop apps, and so does `am force-stop` in testing). `RemoteKeys.ensureOn`, called from Home's `onResume`,
  lists it again unless pref `remote_on` is false (set in `onUnbind` when the service is no longer listed, i.e.
  turned off in Settings or by `restore.sh`). After a force-stop in tests, open Home before checking the service.
- `Apps.installed` skips phone-only (`CATEGORY_LAUNCHER` without a TV entry) system apps that were never updated,
  unless the app names them or they are favourites.

### Remote buttons and the volume-hold bug (fixed 2026-10-21)

With accessibility key filtering on (`FLAG_REQUEST_FILTER_KEY_EVENTS`), Android re-injects every key and injected
keys never auto-repeat, so holding Volume moved it one step. On this firmware the volume keys never even reach the
service. So filtering is off on TCL:

- `TclKeys` hands the buttons to TCL's own remapping in system_server (`TclCustomShortCutKeyManager` in
  `/system/framework/tcl-service.jar`): Settings.Global `CustomKeyList` (JSON array of keycodes) and
  `CustomKey_<code>` (`{"keycode", "behavior":[{"keyaction":1 press|2 long|3 release, "type":1 activity|2 service|
  3 broadcast, "intent":"<intent: URI>", "appnotinstall":{...}}]}`). It runs before apps see the key and swallows it.
- `RemoteKeys.onServiceConnected` rewrites the mappings and turns key filtering on only where TCL remapping is
  unavailable (no feature `com.tcl.software.tinput_shortcut_config`, or no WRITE_SECURE_SETTINGS grant). The
  button table is pref `keys` (else `APP_KEYS`) plus `targets()` in `RemoteKeys.java`.
- **TCL's code has no error handling; mistakes restart the TV's UI.** Changing `CustomKey_<n>` while n is not in
  `CustomKeyList` crashes it (this happened once). So: write the list first, keys a second later, never drop codes
  from the list (empty them). Every intent must name its package (TCL checks it is installed and otherwise runs
  `appnotinstall`, which must be a broadcast). Removing: delete keys before the list (`restore.sh` does), then reboot.
- An app the buttons still open must not be turned off (`pm disable-user`): hand the buttons over first, as the phone app's
  `Tv.turnOff` does.
- After any change here: `logcat -b crash -d | grep "SYSTEM PROCESS"` must stay empty, and hold-volume must work.

## Phone installer (`installer/`)

A separate phone app (plain Java, libadb-android, Conscrypt) that installs and sets up Sakinah TV over ADB, and offers to turn
off the original Afnon (two apps would call each prayer twice and both write the remote's buttons). It keeps no
copies of what changes: the APK and `tools/setup-steps.txt` come from the latest release's tag (so a new setup step
goes in that file, which `tools/install.sh` also runs, with a `?|` check line that exits 0 once it is in place on
the TV; both tools skip a step whose check passes and require it to pass after the command), the cleanup list from `tools/clean-catalog.tsv` on main, and
cities, apps, icons and buttons from the TV through `SetupProvider` (`content query/read/insert`, guarded by DUMP).
That provider is a contract: add to it, bump `SetupProvider.API`, never break what's there. Remote buttons are pref
`keys` (`KEY=package`, KEY a keycode name or number), defaulting to `RemoteKeys.APP_KEYS`.
`--es screen <name>` opens any installer screen with sample data (debug builds); CI screenshots them.

## TCL specifics

Settings button sends `KEYCODE_NOTIFICATION` (83); Web is 4159; Netflix is 4062 (mapped to Shahid); YouTube 4065
and 190. Audio Only via `com.tcl.settings.SHOW_WINDOW`. `APP_AUTO_START` appop keeps the service across reboots.
`screen_brightness` does nothing (TCL drives the backlight). Each of these fails quietly on other brands.

## Other brands (CVTE)

`FirmwareKeys` detects CVTE boards (`android.intent.action.HOTKEYSERVICE`): no key filtering there, and Home opens
CVTE's source menu for Source. `Redirects` (pref `redirects`, `from=to` packages) repoints buttons the firmware
hard-wires to an app. Tested on one Super General (Android 9) only; any change here must leave TCL untouched.

## Other brands (Xiaomi)

One Xiaomi MiTV-MOOQ0 (Android TV 10, MediaTek, 1.8 GB, low-RAM mode), debloated with cleanyourtv's
`examples/xiaomi-mitv-mooq0` list. Stock launcher `com.google.android.tvlauncher` (no launcherx, so setup leaves
Google's setup app alone; on that TV it owns the saved Wi-Fi network and must stay enabled). Input sends
`KEYCODE_TV_INPUT` (178); Xiaomi's `GlobalKeyReceiver` (MiTvSetupCustomizer) starts the disabled stock launcher's
`InputsPanelActivity` on it, so `RemoteKeys` opens the app's own Inputs panel instead (`Inputs.source`). Its channels come from the
built-in satellite receiver (tuner `HW0`): the panel's first row opens its channel list, since Live TV reopens on
whatever input was last used (AV or an empty HDMI shows "No signal"). Not checked there: holding Volume (the service filters keys on
non-TCL, non-CVTE firmware), Audio Only, the remote's buttons. Live TV/HDMI is `com.mediatek.wwtv.tvcenter`.

## The page to share (`site/`)

One Astro page in Arabic (root) and English (`/en/`), published by `.github/workflows/site.yml`: `src/install/Page.astro` and its
words in `words.ts`. Names and links come from `Brand.java` (`scripts/extract.mjs`), pictures from `docs/screenshots` (sample apps,
no personal data). Also home of the token generator (`npm run tokens`). Afnon's browser preview (`src/screens`, `src/lib`,
`src/preview-page.astro`) is kept unpublished for merges; don't update it.

## Releases

Debug-signed on purpose (`restore.sh` uses `run-as`), with `~/.android/debug.keystore` on the maintainer's machine:
releases must keep that key or installed TVs can't upgrade. Assets are `sakinah-tv.apk` and `sakinah-tv-phone.apk`, names the
apps and the page rely on. Steps in `gh.md`; record changes in `CHANGELOG.md`
under Unreleased as you go.
