#!/usr/bin/env bash
set -euo pipefail

DNS_HOST="dns.adguard.com"
MODE="ignore"
DNS_MODE="hostname"

if [ "${1:-}" = "--restore" ]; then
    MODE="allow"
    DNS_MODE="opportunistic"
fi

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

# Configure Private DNS (sets custom hostname on debloat; resets to opportunistic on --restore)
adb -s "$TARGET" shell settings put global private_dns_mode "$DNS_MODE"
if [ "$DNS_MODE" = "hostname" ]; then
    adb -s "$TARGET" shell settings put global private_dns_specifier "$DNS_HOST"
else
    adb -s "$TARGET" shell settings delete global private_dns_specifier >/dev/null 2>&1 || true
fi

echo "Set Media Center USB ops to '$MODE' and private_dns_mode to '$DNS_MODE' ($DNS_HOST) on $TARGET"

# Configure Aerial Views as default screensaver and allow overlay/background execution
adb -s "$TARGET" shell settings put secure screensaver_components com.neilturner.aerialviews/.ui.screensaver.DreamActivity
adb -s "$TARGET" shell settings put secure screensaver_default_component com.neilturner.aerialviews/.ui.screensaver.DreamActivity
adb -s "$TARGET" shell settings put secure screensaver_enabled 1
adb -s "$TARGET" shell cmd appops set com.neilturner.aerialviews SYSTEM_ALERT_WINDOW allow
adb -s "$TARGET" shell cmd appops set com.neilturner.aerialviews RUN_IN_BACKGROUND allow
adb -s "$TARGET" shell cmd appops set com.neilturner.aerialviews RUN_ANY_IN_BACKGROUND allow
