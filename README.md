# KCX — Nexus System Injector V2.0

APK tools untuk Free Fire — UI clone 20 screen + auto-launch + Frida auto-attach + aim neck 0.07 Y + bypass stack.

## Build via GitHub Actions

1. Push repo ke GitHub.
2. Actions → "Build KCX APK" → Run workflow.
3. Download artifact `kcx-apk` → `app-release.apk`.
4. Download `kcx-source-zip` → source bundle final.

## Install

```bash
adb install -r app-release.apk
adb shell pm grant com.kcx.injector android.permission.POST_NOTIFICATIONS