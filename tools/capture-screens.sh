#!/usr/bin/env bash
# Captures the app running on a real Android device image: the launch with its intro, Now
# Playing with the live background over a real track, and the Live background row and sheet.
#
# This exists because a rendered frame cannot prove a video moves, and he has been burned by
# pictures that did not match the build. Everything here comes off the emulator's framebuffer
# and screen recorder, from the APK this job built.
set -euo pipefail

PKG=${PKG:-com.seven.play7.debug}
ACT=${ACT:-com.seven.play7.MainActivity}
OUT=${OUT:-/tmp/capture}
TAP=${TAP:-tools/tap.py}

mkdir -p "$OUT"

say() { echo "[capture] $*"; }

shot() { adb exec-out screencap -p > "$OUT/$1.png"; say "shot $1"; }

dump() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  adb pull /sdcard/ui.xml "$OUT/ui.xml" >/dev/null 2>&1 || true
}

# tap a node by visible text, waiting up to $2 seconds for it to appear
dismiss_anr() {
  # A device under software emulation can throw "isn't responding". Tapping Wait keeps the
  # run honest: the app carries on, and the log records that it happened.
  if coords=$(dump >/dev/null 2>&1; python3 "$TAP" "$OUT/ui.xml" "isn't responding"); then
    say "dismissing a not-responding dialog"
    adb shell input tap $coords >/dev/null 2>&1 || true
    sleep 2
    if coords=$(dump >/dev/null 2>&1; python3 "$TAP" "$OUT/ui.xml" "Wait"); then
      adb shell input tap $coords >/dev/null 2>&1 || true
      sleep 3
    fi
  fi
}

tap_text() {
  local needle=$1 tries=${2:-15}
  for _ in $(seq 1 "$tries"); do
    dismiss_anr
    dump
    if coords=$(python3 "$TAP" "$OUT/ui.xml" "$needle"); then
      say "tap '$needle' at $coords"
      # shellcheck disable=SC2086
      adb shell input tap $coords
      return 0
    fi
    sleep 1
  done
  say "could not find '$needle'"
  return 1
}

record() { # name, seconds
  local name=$1 secs=$2
  adb shell screenrecord --time-limit "$secs" --size 720x1280 --bit-rate 6000000 "/sdcard/$name.mp4" &
  local pid=$!
  sleep $((secs + 2))
  wait "$pid" || true
  adb pull "/sdcard/$name.mp4" "$OUT/$name.mp4" >/dev/null
  adb shell rm -f "/sdcard/$name.mp4"
  say "recorded $name.mp4"
}

adb wait-for-device
adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true

# The library: one real track, scanned into MediaStore so the app finds it the way it finds
# his. The app never needs to know this is a test.
# Under software emulation the device answers adb before its storage is ready, and a
# push into a directory that does not exist yet aborts the connection. Wait for the boot
# to finish, create the directory, then push with retries.
for _ in $(seq 1 60); do
  [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 5
done
adb shell mkdir -p /sdcard/Music || true
for attempt in 1 2 3 4 5; do
  if adb push /tmp/test_track.mp3 /sdcard/Music/test_track.mp3; then
    break
  fi
  say "push failed on attempt $attempt, waiting"
  sleep 10
  adb shell mkdir -p /sdcard/Music || true
done
adb shell ls -l /sdcard/Music/ || true
adb shell content call --uri content://media --method scan_volume --arg external_primary || true
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE \
  -d file:///sdcard/Music/test_track.mp3 || true
sleep 2

adb shell pm grant "$PKG" android.permission.READ_MEDIA_AUDIO || true
adb shell pm grant "$PKG" android.permission.READ_EXTERNAL_STORAGE || true
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true

# A first launch, then a settle, so the cold start that is recorded is on a device that has
# already paid its dex and cache costs. The intro still plays: the process is killed before
# the recorded launch, and the intro is once per process.
adb shell am start -W -n "$PKG/$ACT" >/dev/null 2>&1 || true
sleep 25
say "version on the device: $(adb shell dumpsys package "$PKG" | grep -m1 versionName || true)"

# 1. A cold start, recorded from before the process exists, so the intro is on film.
adb shell am force-stop "$PKG"
adb shell screenrecord --time-limit 9 --size 720x1280 --bit-rate 6000000 /sdcard/intro.mp4 &
REC=$!
sleep 1
adb shell am start -W -n "$PKG/$ACT" >/dev/null
sleep 5
shot 01_intro_mark
sleep 4
wait "$REC" || true
adb pull /sdcard/intro.mp4 "$OUT/intro.mp4" >/dev/null
adb shell rm -f /sdcard/intro.mp4
say "recorded intro.mp4"

# 2. Now Playing, over a real track, with the eagle behind it.
sleep 1
tap_text "Aurora Test Track" 20 || tap_text "test_track" 10 || true
sleep 2
shot 02_now_playing_background
record now_playing 8
sleep 1
shot 03_now_playing_later_a
sleep 2
shot 04_now_playing_later_b

# 3. The picker he will use: Settings > Appearance > Live background.
tap_text "Back" 6 || adb shell input keyevent 4
sleep 1
adb shell input keyevent 4
sleep 1
tap_text "More" 10 || true
tap_text "Settings" 10 || true
tap_text "Appearance" 10 || true
shot 05_appearance_row
tap_text "Live background" 10 || true
sleep 1
shot 06_live_background_sheet

# Evidence that the sound reached the audio system, not just the speaker widget.
adb shell dumpsys audio > "$OUT/audio_dump.txt" 2>/dev/null || true
adb logcat -d > "$OUT/logcat.txt" 2>/dev/null || true

say "done"
ls -l "$OUT"
