# Lyvora

Lyvora is an Android music prototype built with Kotlin and Jetpack Compose. It explores discovery, playlists, a persistent mini-player and a full-screen listening view with lyrics.

## Run the Android app

Open the repository in Android Studio with JDK 17, Android SDK 36 and Android Build Tools 36.0.0. Run the `app` configuration on an emulator or a device with Android 8 or later.

The Android client expects the gateway on port `8787` through device loopback. Start the gateway on the development machine and run `adb reverse tcp:8787 tcp:8787` with a device or emulator connected.

## Run the gateway

```sh
cd backend
npm test
npm start
```

The gateway requires Node.js 20 or later. It connects to Audius and LRCLIB. Catalog availability and lyrics coverage depend on those services. By default, the authentication secret changes when the gateway restarts. Set `AUTH_SECRET` in the server environment to preserve sessions across restarts.

`app/` contains the Compose app. `backend/` contains the catalog, lyrics, cache and authentication code.

## Android preview

<p>
  <img src="docs/screenshots/home.jpg" alt="Lyvora discovery feed and mini-player" width="230">
  <img src="docs/screenshots/album.jpg" alt="Lyvora album view with playback controls and track list" width="230">
</p>

Screens from the Android prototype using catalog artwork supplied by Audius.
