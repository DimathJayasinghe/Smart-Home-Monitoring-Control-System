#!/usr/bin/env bash
# Runs backend (Firebase emulators), web simulator, and mobile app together
# for local demo/dev. Ctrl+C stops everything.
set -e

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
FIREBASE="$ROOT/simulator/node_modules/.bin/firebase"
SDK="${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}"
ADB="$SDK/platform-tools/adb"
EMULATOR="$SDK/emulator/emulator"

PIDS=()
cleanup() {
  echo ""
  echo "Stopping..."
  for pid in "${PIDS[@]}"; do
    kill "$pid" 2>/dev/null || true
  done
  wait 2>/dev/null || true
}
trap cleanup EXIT INT TERM

port_in_use() {
  local port="$1"
  (echo >"/dev/tcp/127.0.0.1/$port") >/dev/null 2>&1
}

require_port_free() {
  local port="$1"
  local name="$2"
  if port_in_use "$port"; then
    echo "ERROR: $name port $port is already in use."
    echo "Stop the existing dev stack first (Ctrl+C in its terminal), then run ./dev.sh again."
    exit 1
  fi
}

require_port_free 4000 "Firebase Emulator UI"
require_port_free 5001 "Functions emulator"
require_port_free 8080 "Firestore emulator"
require_port_free 5173 "Web simulator"

echo "==> Building functions"
(cd "$ROOT/functions" && npm run build --silent)

echo "==> Starting Firebase emulators (firestore, functions, ui)"
"$FIREBASE" emulators:start --project smart-home-mad-project --only firestore,functions &
PIDS+=($!)

echo "==> Waiting for Firestore emulator"
until curl -s -o /dev/null "http://localhost:8080"; do sleep 1; done

echo "==> Seeding demo data"
(cd "$ROOT" && npm run seed --silent)

echo "==> Starting local automation worker (safety cutoffs + schedules)"
(cd "$ROOT" && npx ts-node scripts/localAutomation.ts) &
PIDS+=($!)

echo "==> Starting web simulator (http://localhost:5173)"
(cd "$ROOT/simulator" && npm run dev -- --host --strictPort) &
PIDS+=($!)

if [ -x "$ADB" ] && "$ADB" devices | grep -qw device; then
  echo "==> Android device/emulator already connected"
elif [ -x "$EMULATOR" ]; then
  AVD="$("$EMULATOR" -list-avds | head -n1)"
  if [ -n "$AVD" ]; then
    echo "==> Booting Android emulator ($AVD)"
    "$EMULATOR" -avd "$AVD" -netdelay none -netspeed full >/dev/null 2>&1 &
    PIDS+=($!)
    echo "==> Waiting for emulator to boot (can take a minute)"
    "$ADB" wait-for-device
    until [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 2; done
  else
    echo "==> No AVD found (create one in Android Studio), skipping mobile install"
  fi
else
  echo "==> Android SDK emulator not found at $EMULATOR, skipping mobile install"
fi

if [ -x "$ADB" ] && "$ADB" devices | grep -qw device; then
  echo "==> Installing + launching mobile debug app"
  (cd "$ROOT/mobile" && ./gradlew -q installDebug) || echo "mobile install failed, skipping"
  "$ADB" shell am start -n com.smarthome.app/.MainActivity >/dev/null 2>&1 || true
fi

echo ""
echo "All up. Firestore/Functions UI: http://localhost:4000  Web: http://localhost:5173"
echo "Press Ctrl+C to stop."
wait
