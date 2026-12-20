# Taking improvements from Afnon

Sakinah TV is built on [Afnon](https://github.com/egyjs/afnon-android-tv-launcher). It has its own name, look and
releases, but the code underneath stays close enough that Afnon's fixes can be merged.

## What is kept the same on purpose

- The Java packages, `tv.afnon.home` and `tv.afnon.installer`. Only the application IDs differ: `tv.sakinah.home` and
  `tv.sakinah.phone`. Component names are therefore always written in full, as in
  `tv.sakinah.home/tv.afnon.home.RemoteKeys`; the short form `tv.sakinah.home/.RemoteKeys` points nowhere.
- File names, the token names (`gold-400` is turquoise now), pref names, `/data/local/tmp/afnon-cleaned.txt` and
  `SetupProvider`'s contract.
- Afnon's browser preview in `site/src/{screens,components,layouts,scripts,lib}` and `site/src/preview-page.astro`. It
  still shows Afnon's screens, so it is not published; it is there so merges to it apply.

## How

```bash
git remote add upstream https://github.com/egyjs/afnon-android-tv-launcher.git   # once
git fetch upstream
git log --oneline main..upstream/main                 # what is new
git switch -c merge/afnon-$(date +%Y-%m-%d) main
git merge upstream/main                               # or: git cherry-pick <commit>, for one fix
```

Cherry-pick when only one fix is wanted. Merge when it has been a while: git then remembers what was taken.

## Where conflicts come from, and who wins

| Files | Keep |
|---|---|
| `Brand.java`, `applicationId`, `versionCode`, `versionName`, icons, `README.md`, `docs/screenshots` | Ours |
| `afnon-mihrab/tokens*.json` | Ours for values; add new names from theirs. Then `npm run tokens` in `site/`, never merge `Tokens.java`, `colors.xml` or `tokens.css` by hand |
| `MainActivity`, `SettingsActivity`, `PrayerDayActivity`, `NowActivity`, `AfnonDream` | Our layout, their fix put into it |
| `Prefs.java` (cities, methods), `Radio.STATIONS`, `Habous`, `Apps`, `Inputs`, `TclKeys`, `FirmwareKeys` | Theirs, checked against what we added |
| `tools/setup-steps.txt` | Theirs, with the package names changed as below; then copy the steps to `Setup.FALLBACK_STEPS` |

After a merge, look for the old package and repo in what came in:

```bash
git diff main --name-only | xargs grep -nE 'tv\.afnon\.home/|-n tv\.afnon|egyjs|afnon\.apk' 2>/dev/null
```

Each hit should say `tv.sakinah.home/tv.afnon.home.…`, or be a credit to Afnon. Then build both apps, and test the remote's
buttons and holding Volume on a TCL TV if `RemoteKeys` or `TclKeys` changed (see the warning in `CLAUDE.md`).

## Sending something back

A fix that is not about our look is worth offering to Afnon. Start the branch from `upstream/main`, not from ours, so it
carries only the fix.
