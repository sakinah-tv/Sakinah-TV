#!/usr/bin/env bash
# Usage: tools/enable.sh pkg [pkg...]  — re-enables packages and drops them from state/disabled.log
. "$(dirname "$0")/env.sh"
LOG="$ROOT/state/disabled.log"
for p in "$@"; do
  echo "$p: $(adb shell pm enable --user 0 "$p" 2>&1 | tr -d '\r')"
  # Not sed -i: macOS's needs an argument GNU's refuses.
  if [ -f "$LOG" ]; then grep -vxF -- "$p" "$LOG" > "$LOG.new"; mv "$LOG.new" "$LOG"; fi
done
