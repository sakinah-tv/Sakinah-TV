#!/usr/bin/env bash
# Builds Sakinah TV, installs it over the running copy and brings it straight back as the home screen. Also sets
# what it needs from the system: HOME, the remote buttons service, the screensaver, TCL's auto-start
# grants, two permissions the radio uses and location for the Wi-Fi name.
set -e
. "$(dirname "$0")/env.sh"
[ -n "$(ls "$ROOT/app/src/main/assets/adhan/"*.mp3 2>/dev/null)" ] || bash "$ROOT/tools/fetch-adhans.sh"
[ -n "$(ls "$ROOT/app/src/main/assets/announce/"*.mp3 2>/dev/null)" ] || bash "$ROOT/tools/fetch-announce.sh" || true
(cd "$ROOT" && ./gradlew :app:assembleDebug -q)
adb install -r "$ROOT/app/build/outputs/apk/debug/app-debug.apk" | tail -1
# The setup steps, shared with the phone installer: tools/setup-steps.txt (required|en|ar|command, then ?|check).
# A step whose check already passes is left alone; after its command the check must pass too.
step() {
  [ -n "$cmd" ] || return 0
  if [ -n "$check" ] && adb shell "$check" </dev/null >/dev/null 2>&1; then echo "  ok   $en (already)"; return 0; fi
  if adb shell "$cmd" </dev/null >/dev/null 2>&1 && { [ -z "$check" ] || adb shell "$check" </dev/null >/dev/null 2>&1; }; then
    echo "  ok   $en"
  elif [ "$required" = 1 ]; then echo "  FAIL $en" >&2; return 1
  else echo "  skip $en"; fi
}
required=; en=; cmd=; check=
while IFS= read -r line; do
  case "$line" in
    '#'*|'') ;;
    '?|'*) check=${line#\?|} ;;
    *) step || exit 1; check=; IFS='|' read -r required en ar cmd <<< "$line" ;;
  esac
done < "$ROOT/tools/setup-steps.txt"
step || exit 1
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null
# The original Afnon (or a trial build) left on would call every prayer a second time.
other=$(adb shell pm list packages -e tv.afnon.home </dev/null | tr -d '\r' | sed 's/^package://' | grep -v '^$' || true)
[ -z "$other" ] || printf '\n%s is also on this TV, so each prayer would be called twice. To turn it off:\n  bash tools/disable.sh %s\n\n' \
  "$(echo $other)" "$(echo $other)" >&2
echo "Sakinah TV installed and on screen."
