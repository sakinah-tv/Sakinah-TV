#!/usr/bin/env bash
# Puts the TV back to stock and uninstalls Sakinah TV: turns on what setup, the phone app's clean-up and disable.sh turned
# off, gives the home screen, the screensaver, the remote's buttons and the sleep timer back, and takes Sakinah TV's service
# (and no other) off the accessibility list.
# Another home screen has to come up and stay up first. If none does, Sakinah TV stays as it was and nothing is removed.
# Safe to run again. STOCK_HOME / STOCK_DREAM (package/class) choose another home screen or screensaver.
. "$(dirname "$0")/env.sh"
set -o pipefail
ME=tv.sakinah.home
CLEANED=/data/local/tmp/afnon-cleaned.txt   # what was turned off, kept on the TV (setup-steps.txt, the phone app's Tv.java)
DREAM=/data/local/tmp/afnon-dream.txt       # the screensaver it had (setup-steps.txt)
LOG="$ROOT/state/disabled.log"              # what disable.sh turned off, kept on this computer
GOOGLE_TV=com.google.android.apps.tv.launcherx
ANDROID_TV=com.google.android.tvlauncher
SETUP_APP=com.google.android.tungsten.setupwraith

# adb shell reads the script's own input unless it is given none: in a loop over a list it would swallow the rest.
tv() { adb shell "$@" </dev/null | tr -d '\r'; }
has() { printf '%s\n' "$2" | grep -qxF -- "$1"; }
packages() { tv pm list packages "$1" --user 0 | sed -n 's/^package://p'; }

if [ "$(tv echo ready)" != ready ]; then
  echo "The TV at $TV doesn't answer. Nothing was changed." >&2
  exit 1
fi

# 1. Turn on what was turned off. Only what is off now: the log may be about another TV too.
off=$(packages -d) || { echo "The TV's list of apps didn't arrive. Nothing was changed." >&2; exit 1; }
noted=$({ tv "cat $CLEANED 2>/dev/null"; cat "$LOG" 2>/dev/null; } | tr -d '\r' | grep . | grep -vxF "$ME" | sort -u)
launchers=
for p in $noted; do
  has "$p" "$off" || continue
  echo "$p: $(tv pm enable --user 0 "$p" 2>&1)"
  case "$p" in "$GOOGLE_TV"|"$ANDROID_TV"|"$SETUP_APP") launchers="$launchers $p" ;; esac
done

# 2. Another home screen, seen working. Until then Sakinah TV is not touched.
keep_sakinah() {
  for p in $launchers; do tv pm disable-user --user 0 "$p" >/dev/null 2>&1; done
  tv cmd role add-role-holder --user 0 android.app.role.HOME "$ME" >/dev/null 2>&1
  tv cmd package set-home-activity --user 0 "$ME/tv.afnon.home.MainActivity" >/dev/null 2>&1
  tv input keyevent KEYCODE_HOME >/dev/null 2>&1
  echo "$1 Sakinah TV stays the home screen, and nothing was removed." >&2
  echo "Check that the TV is on, then run this again. STOCK_HOME=package/class chooses another home screen." >&2
  exit 1
}
# Every home screen that is on, but ours and Android's own stand-ins for when there is none.
homes=$(tv cmd package query-activities --brief --user 0 -a android.intent.action.MAIN -c android.intent.category.HOME \
  | sed 's/^ *//' | grep -E '^[A-Za-z][A-Za-z0-9_.]*/[A-Za-z0-9_.$]+$' \
  | grep -vE "^($ME|$SETUP_APP)/|FallbackHome\$|ResolverActivity\$")
home=${STOCK_HOME:-}
for p in "$GOOGLE_TV" "$ANDROID_TV"; do [ -n "$home" ] || home=$(printf '%s\n' "$homes" | grep -m1 "^$p/"); done
[ -n "$home" ] || home=$(printf '%s\n' "$homes" | head -n 1)
[ -n "$home" ] || keep_sakinah "No other home screen was found on the TV."
# In front, and still the same process 3 s later: one that keeps crashing looks open too (as in setup-steps.txt).
in_front() {
  tv "a=\$(pidof ${home%%/*}) || exit 1; sleep 3; dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity' | grep -qF ' ${home%%/*}/' && [ \"\$(pidof ${home%%/*})\" = \"\$a\" ]"
}
tv cmd role add-role-holder --user 0 android.app.role.HOME "${home%%/*}" >/dev/null 2>&1
tv cmd package set-home-activity --user 0 "'$home'" >/dev/null 2>&1
works=
for i in 1 2 3; do
  tv "input keyevent KEYCODE_HOME; sleep 2"
  in_front && { works=1; break; }
done
[ -n "$works" ] || keep_sakinah "${home%%/*} didn't come up."
echo "Home screen: ${home%%/*}"

# 3. What was Sakinah TV's: its service, the screensaver if it is still ours, the buttons, the sleep timer.
services=$(tv settings get secure enabled_accessibility_services)
case "$services" in *"$ME/"*)
  others=$(printf '%s\n' "$services" | tr ':' '\n' | grep -v "^$ME/" | grep . | paste -sd: -)
  if [ -n "$others" ]; then
    tv "settings put secure enabled_accessibility_services '$others'"
  else
    tv settings delete secure enabled_accessibility_services >/dev/null
    tv settings put secure accessibility_enabled 0
  fi ;;
esac
case "$(tv settings get secure screensaver_components)" in *"$ME/"*)
  on=$(packages -e)
  dream=${STOCK_DREAM:-$(tv "cat $DREAM 2>/dev/null")}
  [ -n "$dream" ] || dream=com.google.android.apps.tv.dreamx/.service.Backdrop
  if has "${dream%%/*}" "$on"; then tv "settings put secure screensaver_components '$dream'"
  else tv settings delete secure screensaver_components >/dev/null; fi ;;   # the TV's own default
esac
# The remote buttons, handed to TCL's key remapping (TclKeys.java); harmless where they were never set. Only
# our entries (empty, or carrying our KEY_TARGET_MISSING mark) go: one we replaced is put back, others stay.
# Keys go before the list: TCL crashes if a key changes while its code is out of the list.
keep=""
for code in $(tv settings get global CustomKeyList | tr -d '[]"' | tr ',' ' '); do
  value=$(tv settings get global "CustomKey_$code")
  saved=$(tv settings get global "AfnonSavedKey_$code")
  tv settings delete global "AfnonSavedKey_$code" >/dev/null
  case "$value" in
    ""|*tv.afnon.home.KEY_TARGET_MISSING*)
      if [ "$saved" != null ]; then
        tv "settings put global CustomKey_$code '$saved'" >/dev/null
        keep="$keep,\"$code\""
      else
        tv settings delete global "CustomKey_$code" >/dev/null
      fi ;;
    *) keep="$keep,\"$code\"" ;;
  esac
done
if [ -n "$keep" ]; then
  tv "settings put global CustomKeyList '[${keep#,}]'" >/dev/null
else
  tv settings delete global CustomKeyList >/dev/null
fi
# The radio turns the sleep timer off while it plays and saves the old value; put it back if it's still off. With nothing
# saved, "never" is the household's own choice.
if [ "$(tv settings get secure sleep_timeout)" = "-1" ]; then
  saved=$(tv "run-as $ME cat shared_prefs/afnon.xml" 2>/dev/null | sed -n 's/.*name="sleep_saved" value="\([0-9]*\)".*/\1/p')
  [ -z "$saved" ] || tv settings put secure sleep_timeout "$saved"
fi

# 4. Sakinah TV itself. The undo list goes once everything on it is on again.
result=$(adb uninstall "$ME" </dev/null 2>&1 | tr -d '\r')
echo "$ME: $result"
tv am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null
case "$result" in *Success*) ;; *) echo "Sakinah TV could not be removed. The old home screen is back; run this again." >&2; exit 1 ;; esac
left=
if off=$(packages -d); then
  for p in $noted; do if has "$p" "$off"; then left="$left $p"; fi; done
  if [ -z "$left" ]; then tv rm -f "$CLEANED" "$DREAM"; else echo "Still off:$left" >&2; fi
fi
echo "Done. Reboot the TV to finish."
