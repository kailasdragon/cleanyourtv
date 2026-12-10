#!/usr/bin/env bash
set -euo pipefail

MODE="ignore"
[ "${1:-}" = "--restore" ] && MODE="allow"

HOST="${TV_HOST:-192.168.29.56}"
case "$HOST" in
    *:*) TARGET="$HOST" ;;
    *)   TARGET="$HOST:5555" ;;
esac

adb connect "$TARGET" >/dev/null 2>&1 || true

for op in RUN_IN_BACKGROUND RUN_ANY_IN_BACKGROUND SYSTEM_ALERT_WINDOW; do
    adb -s "$TARGET" shell cmd appops set com.jamdeo.tv.mediacenter "$op" "$MODE"
done

echo "Set com.jamdeo.tv.mediacenter USB popup ops to '$MODE' on $TARGET"
