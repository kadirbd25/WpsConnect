# WPS Connect (Push-Button)

A minimal Android app (Kotlin, API 26-28 / Android 8.0-9.0) that connects to
a Wi-Fi router using **WPS Push-Button Configuration (PBC)**.

## How it works

1. User presses the physical **WPS button** on their router.
2. User taps **Connect** in the app within ~2 minutes.
3. The app calls `WifiManager.startWps()` with `WpsInfo.PBC` mode.
4. The router and phone negotiate the connection automatically — no
   password or PIN is ever typed or guessed.

## What this app does NOT do

It does not attempt to discover, generate, or brute-force a WPS PIN.
WPS PIN-guessing (exploiting the 8-digit PIN's weak checksum) is a known
attack technique against routers you don't control, and isn't something
this project implements.

If your router only supports **PIN mode** and displays its own PIN on a
label or in its admin page, you can extend `MainActivity.kt` to accept
that PIN as user input and pass it via `WpsInfo.PIN`, but the PIN must
come from the router owner — not be derived by the app.

## Android version limitation

Google restricted the `WifiManager.startWps()` API for regular apps
starting in **Android 10 (API 29)** — on those devices, this flow
largely has to go through system Wi-Fi settings instead. This project
targets API 26-28 where the direct API works, and falls back to opening
system Wi-Fi settings on newer OS versions.

## Opening the project

1. Open Android Studio → **Open** → select the `WpsConnect` folder.
2. Let Gradle sync.
3. Run on a physical device (an emulator has no real Wi-Fi radio to test WPS).

## Permissions

- `ACCESS_FINE_LOCATION` — required by Android for apps using Wi-Fi
  scan/connect callbacks on API 26-28.
- `ACCESS_WIFI_STATE` / `CHANGE_WIFI_STATE` — needed to query and change
  Wi-Fi state.
