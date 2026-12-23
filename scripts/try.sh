#!/usr/bin/env bash
# Starts a version for testing with data of its own, so that your matches, positions and settings are not touched. It runs beside the
# installed app.
#   scripts/try.sh             the test data as left the last time; the first time empty, with four sample matches to import
#   scripts/try.sh --fresh     start over: empty the test data, and offer the sample matches again
#   scripts/try.sh --mine      start over with a copy of your own matches, positions and settings
#   APP=/path/to/file.AppImage scripts/try.sh     another version (else the newest in releases/)
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
APP="${APP:-$(ls -t "$ROOT"/releases/*/*.AppImage | head -1)}"
TRY="${XDG_CACHE_HOME:-$HOME/.cache}/plyground-try"
MINE="${XDG_DATA_HOME:-$HOME/.local/share}/BackgammonPlyGround"
SAMPLES=()
start_over() {
  if fuser -s "$TRY/BackgammonPlyGround/plyground.db" 2>/dev/null; then echo "Close the test copy first." >&2; exit 1; fi
  rm -rf "$TRY/BackgammonPlyGround"
  mkdir -p "$TRY/BackgammonPlyGround"
}
case "${1:-}" in
  --fresh) start_over ;;
  --mine)
    [ -f "$MINE/plyground.db" ] || { echo "No data of yours in $MINE" >&2; exit 1; }
    start_over
    # Copied, never written to. Close the installed app first, so that the copy is whole.
    cp "$MINE"/plyground.db* "$MINE"/*.preferences_pb "$TRY/BackgammonPlyGround/"
    rm -f "$TRY/BackgammonPlyGround/plyground.db.lck" ;;
  "") mkdir -p "$TRY/BackgammonPlyGround" ;;
  *) sed -n 2,7p "$0"; exit 2 ;;
esac
if [ ! -f "$TRY/BackgammonPlyGround/plyground.db" ]; then
  for f in gnubg-match-7pt gnubg-match-money gnubg-match-1pt plyground-long-name; do SAMPLES+=("$ROOT/src/test/resources/mat/$f.mat"); done
fi
echo "Version: $APP"
echo "Test data: $TRY (delete it when you are done)"
XDG_DATA_HOME="$TRY" exec "$APP" "${SAMPLES[@]}"
