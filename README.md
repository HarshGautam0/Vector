<div align="center">

# 🖥️ Vector Desktop Launcher

**A sleek, Windows-inspired desktop workspace and custom Android launcher built with Jetpack Compose.**

<p>
  <kbd>🤖 Android 8.0+ (API 26)</kbd> &nbsp;
  <kbd>🟣 Kotlin 100%</kbd> &nbsp;
  <kbd>🎨 Jetpack Compose</kbd> &nbsp;
  <kbd>🪟 Dual Desktops</kbd>
</p>

*Transform your Android tablet or phone into a dual-workspace desktop with a floating taskbar, resizable native widgets, custom photo frames, and zero-overlap grid management.*

</div>

---

## ✨ Key Features

### 🗂️ Dual Isolated Virtual Desktops (`Desktop 1` & `Desktop 2`)
Switch seamlessly between **two completely independent workspaces** from the taskbar pill:
* **Separate Layouts:** Desktop 1 and Desktop 2 maintain their own app shortcuts, grid positions, and custom setups.
* **Independent Widgets & Frames:** Widgets, pinch-to-resize dimensions, and Photo Frames placed on Desktop 1 never appear on or interfere with Desktop 2.
* **Isolated Taskbars:** Each desktop tracks its own recently launched apps and pinned items.
* **Per-Desktop Personalization:** Set distinct home wallpapers, sticky notes, grid alignment preferences, and workspace themes for each desktop.

### 🧩 Strict Zero-Overlap & Snap-to-Grid Engine
* **Smart Auto-Placement:** Newly added app shortcuts, native Android widgets, and Photo Frames automatically find the first open space without displacing already-settled icons.
* **Snap-to-Grid Alignment Toggle:** Enable **Snap icons to grid** in Desktop Settings to automatically align dragged icons into crisp rows and columns, or turn it off for freeform pixel placement.
* **Collision-Free Drag & Pinch-Resize:** Drag icons anywhere or two-finger pinch-resize widgets and photo frames with built-in boundary and collision protection.

### 🚀 Interactive Start Menu & Animated Drag-and-Drop
* **Instant Search & App Grid:** Filter installed apps in real time from a clean Windows-style Start Menu.
* **Animated Drag-to-Desktop:** Long-press and drag any app icon out of the Start Menu—the menu fades away while a live floating icon glides under your finger onto the desktop.
* **Quick App Info / Uninstall:** Long-press and hold any app in the Start Menu (or on the taskbar) to open an **App info / Uninstall** popup directly.

### 🎨 Rich Customization & Wallpaper Controls
* **11 Curated Themes & 12 Accent Colors:** Choose from *Aurora Blue*, *Midnight Black*, *Neon Purple*, *Ocean Teal*, *Light Glass*, *Graphite*, *Rose Gold*, *Forest Green*, *Sunset*, *Arctic Silver*, and *Crimson Night*.
* **Taskbar Modes:** Switch between a frosted glass transparent taskbar or accent-tinted taskbar styling.
* **Custom Adaptive Vector Icon:** Features a custom Windows-inspired 4-tile desktop launcher icon (`ic_launcher.xml`).

### 🛠️ Built-In Desktop Tools & Widgets
* **Native Android Widget Host:** Long-press any empty space on the desktop to pick, bind, configure, and pinch-resize system widgets.
* **Independent Photo Frame:** Display a movable, pinch-resizable photo frame on your desktop separate from your wallpaper.
* **Integrated Utilities:** Quick access to **Weather** (with GPS city auto-detection via Open-Meteo), **Notes**, **Calendar**, **Calculator**, **Stopwatch**, **Timer**, and **Local Music Player**.

---

## 🏗️ Project Architecture

```text
app/src/main/
├── AndroidManifest.xml                  # Permissions, queries, and Home/Launcher activity setup
├── res/drawable/
│   └── ic_launcher.xml                  # Custom 4-tile rounded desktop vector icon
└── java/com/lava/desktop/
    ├── MainActivity.kt                  # App entry point and edge-to-edge Compose host
    ├── DesktopScreen.kt                 # Main desktop canvas, Start Menu, taskbar, panels & utilities
    ├── VectorExtras.kt                  # VirtualDesktopPill, PinchMovableBox & safe app info helpers
    └── VectorUpdates.kt                 # DesktopWorkspaceManager & GridCollisionManager (Snap-to-Grid)
```

---

## ⚙️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin (JVM 17) |
| **UI Toolkit** | Jetpack Compose & Material 3 |
| **Widget Hosting** | Android `AppWidgetHost` & `AppWidgetManager` |
| **Persistence** | Partitioned `SharedPreferences` (`DesktopWorkspaceManager`) |
| **Weather Data** | Open-Meteo Geocoding & Forecast REST API |
| **CI/CD** | GitHub Actions (`:app:assembleDebug`) |

---

## 🚀 Getting Started

### Prerequisites
* **Android Studio** Ladybug or newer (JDK 17)
* **Android Device / Tablet** running Android 8.0 (API 26) or higher

### Build & Run
1. **Clone the repository:**
   ```bash
   git clone https://github.com
   cd Vector
   ```
2. **Build the Debug APK via Gradle:**
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. **Locate the APK:**
   Find the compiled APK at `app/build/outputs/apk/debug/app-debug.apk` (or download it from your **GitHub Actions** workflow artifacts).

---

## 📋 Permissions Used

| Permission | Purpose |
| :--- | :--- |
| `INTERNET` | Fetches live weather forecasts and geocoding data. |
| `ACCESS_COARSE_LOCATION` | Detects your current city for local weather updates. |

---

<div align="center">
  <sub>Built with ❤️ using Kotlin & Jetpack Compose</sub>
</div>
