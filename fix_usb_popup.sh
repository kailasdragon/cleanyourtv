#!/usr/bin/env bash
set -euo pipefail

MODE="ignore"
DNS_MODE="off"
[ "${1:-}" = "--restore" ] && { MODE="allow"; DNS_MODE="opportunistic"; }

HOST="${TV_HOST:-192.168.29.56}"
case "$HOST" in
    *:*) TARGET="$HOST" ;;
    *)   TARGET="$HOST:5555" ;;
esac

adb connect "$TARGET" >/dev/null 2>&1 || true

# Suppress Vu/Hisense Media Center USB Device Connect popup
for op in RUN_IN_BACKGROUND RUN_ANY_IN_BACKGROUND SYSTEM_ALERT_WINDOW; do
    adb -s "$TARGET" shell cmd appops set com.jamdeo.tv.mediacenter "$op" "$MODE"
done

# Disable custom Private DNS on debloat; restore automatic mode on --restore
adb -s "$TARGET" shell settings put global private_dns_mode "$DNS_MODE"
[ "$DNS_MODE" = "off" ] && adb -s "$TARGET" shell settings delete global private_dns_specifier >/dev/null 2>&1 || true

echo "Set Media Center USB ops to '$MODE' and private_dns_mode to '$DNS_MODE' on $TARGET"
