# 🚀 MyLauncher

A modern, privacy-friendly Android home-screen launcher built with **Kotlin** and **Jetpack Compose**.

MyLauncher lets you organize your apps your way with multiple home pages, drag-and-drop rearranging, folders, a favorites dock, hidden apps, fast search, and deep visual customization.

[![Android](https://img.shields.io/badge/Android-8.0%2B-green)](https://developer.android.com/about/versions)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blue)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-purple)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)
[![Build APK](https://img.shields.io/badge/GitHub%20Actions-Build%20APK-blue)](.github/workflows/android.yml)

---

## ✨ Features

### 🏠 Home screen
- Use MyLauncher as your default Android home launcher.
- Arrange apps across multiple home-screen pages.
- Swipe left or right to move between pages.
- Long-press and drag app icons to rearrange them.
- Drop one app onto another to create a folder.
- Add frequently used apps to the bottom dock.

### 📁 Folders
- Create folders by dropping one app icon onto another.
- Open, rename, and manage folders.
- Add or remove apps from folders.
- Reorder apps inside a folder.

### 🔍 App drawer
- View all installed launchable apps.
- Quickly search apps by name or package name.
- Launch apps with one tap.
- Add apps to the home screen.
- Hide apps from the drawer and home screen.

### 🎨 Customization
- Choose a home-screen grid size: 4x4, 5x5, or 6x6.
- Change app icon size.
- Choose icon shape: circle, rounded, or square.
- Show or hide app labels.
- Switch between system, light, and dark themes.
- Choose an accent color.
- Set a custom wallpaper from your gallery.

### 🛠️ App actions
Long-press an app icon to access:
- App info
- Uninstall
- Remove from home screen
- Add to dock
- Move to another page
- Add to folder

### 💾 Data and privacy
- Your layout, folders, dock, hidden apps, and settings are saved locally.
- Layout and settings remain after restarting your phone.
- Back up and restore your launcher setup using a JSON file.
- No ads.
- No analytics or tracking.
- No unnecessary permissions.

---

## 📸 Screenshots

| Home screen | App drawer | Settings |
|---|---|---|
| ![Home screen placeholder](docs/screenshots/home.png) | ![App drawer placeholder](docs/screenshots/drawer.png) | ![Settings placeholder](docs/screenshots/settings.png) |

> Add your own screenshots later in a `docs/screenshots` folder and replace the image files above.

---

## 📱 Requirements

- Android 8.0 or newer
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 36
- Kotlin 2.0+
- Jetpack Compose

---

## 🏗️ Build in Android Studio

1. Open **Android Studio**.
2. Select **File → Open**.
3. Choose the downloaded or cloned `MyLauncher` project folder.
4. Wait for Gradle to finish syncing.
5. Connect your Android phone with USB debugging enabled.
6. Click **Run ▶️**.

### Build a debug APK manually

```bash
./gradlew :app:assembleDebug
```

The APK will be created here:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📲 Install the APK on your phone

1. Download the APK to your phone.
2. Open the APK file.
3. If Android asks, allow installation from your browser or file manager.
4. Tap **Install**.
5. Press the Home button.
6. Select **MyLauncher**.
7. Choose **Always** when Android asks which home app to use.

### Change the default launcher later

Go to:

```text
Settings → Apps → Default apps → Home app
```

Then select another launcher.

---

## ☁️ Build using GitHub Actions

This repository includes a GitHub Actions workflow that builds a debug APK automatically.

1. Push your project to GitHub.
2. Open the **Actions** tab.
3. Select the latest **Build Android APK** workflow run.
4. Download the artifact named **MyLauncher-debug-apk**.
5. Install the APK on your Android phone.

The workflow runs on every push and can also be started manually using **Run workflow**.

---

## 🧩 Project structure

```text
MyLauncher/
├─ .github/workflows/android.yml
├─ app/
│  └─ src/
│     ├─ main/
│     │  ├─ AndroidManifest.xml
│     │  ├─ java/com/example/mylauncher/
│     │  │  ├─ MainActivity.kt
│     │  │  ├─ data/
│     │  │  └─ ui/
│     │  └─ res/
│     └─ test/
│        └─ java/com/example/mylauncher/
├─ .gitignore
├─ LICENSE
├─ README.md
├─ build.gradle.kts
├─ gradle.properties
└─ settings.gradle.kts
```

---

## 🔐 Permissions

| Permission | Why it is needed |
|---|---|
| `SET_WALLPAPER` | Used only when you choose an image and set it as your wallpaper. |

MyLauncher does **not** request contacts, location, microphone, camera, storage, or Internet permissions.

---

## 🧪 Tests

Run unit tests with:

```bash
./gradlew test
```

The included tests cover important launcher-layout operations, including:

- Moving an app to an empty grid cell
- Creating a folder by dropping one app onto another
- Adding an app to an existing folder

---

## 🗺️ Future improvements

- Home-screen widgets
- Notification badge counts
- Cross-page drag-and-drop
- Icon pack support
- Swipe-down universal search
- App drawer categories and sorting
-
