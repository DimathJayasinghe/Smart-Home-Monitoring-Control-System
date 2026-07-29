#!/usr/bin/env bash
# Runs backend (Firebase emulators), web simulator, and mobile app together
# for local demo/dev. Ctrl+C stops everything.
set -e

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
FIREBASE="$ROOT/simulator/node_modules/.bin/firebase"
ADB="${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}/platform-tools/adb"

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

echo "==> Building functions"
(cd "$ROOT/functions" && npm run build --silent)

echo "==> Starting Firebase emulators (firestore, auth, functions, ui)"
"$FIREBASE" emulators:start --project smart-home-mad-project --only firestore,auth,functions &
PIDS+=($!)

echo "==> Waiting for Firestore + Auth emulators"
until curl -s -o /dev/null "http://localhost:8080" && curl -s -o /dev/null "http://localhost:9099"; do sleep 1; done

echo "==> Seeding demo data + demo login (demo@smart-home-mad-project.local / demopassword123)"
(cd "$ROOT" && npm run seed --silent)

echo "==> Starting web simulator (http://localhost:5173)"
(cd "$ROOT/simulator" && npm run dev -- --host) &
PIDS+=($!)

if [ -x "$ADB" ] && "$ADB" devices | grep -qw device; then
  echo "==> Installing + launching mobile debug app on connected device/emulator"
  (cd "$ROOT/mobile" && ./gradlew -q installDebug) || echo "mobile install failed, skipping"
  "$ADB" shell am start -n com.smarthome.app/.MainActivity >/dev/null 2>&1 || true
else
  echo "==> No Android device/emulator detected, skipping mobile install"
  echo "    (start one, then: cd mobile && ./gradlew installDebug)"
fi

echo ""
echo "All up. Firestore/Auth/Functions UI: http://localhost:4000  Web: http://localhost:5173"
echo "Press Ctrl+C to stop."
wait
