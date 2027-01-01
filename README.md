<div align="center">

# 🖥️ Vector Desktop Launcher

**A sleek, Windows-inspired desktop workspace and custom Android launcher built with Jetpack Compose.**

[![Android](https://shields.io)](https://android.com)
[![Kotlin](https://shields.io)](https://kotlinlang.org)
[![Jetpack Compose](https://shields.io)](https://android.com)
[![API](https://shields.io)](https://android.com)

*Transform your Android tablet or phone into a dual-workspace desktop with a floating taskbar, resizable native widgets, custom photo frames, and zero-overlap grid management.*

</div>

---

## ✨ Key Features

### 🗂️ Dual Isolated Virtual Desktops (`Desktop 1` & `Desktop 2`)
Switch seamlessly between **two completely independent workspaces** from the taskbar pill:
* **Separate Layouts:** Desktop 1 and Desktop 2 maintain their own app shortcuts, grid positions, and custom setups.
* **Independent Widgets & Frames:** Widgets, pinch-to-resize dimensions, and Photo Frames placed on Desktop 1 never appear on or interfere with Desktop 2.
* **Isolated Taskbars:** Each desktop tracks its own recently launched apps and pinned items.
* **Per-Desktop Personalization:** Set distinct home wallpapers, sticky notes, and workspace themes for each desktop.

### 🧩 Strict Zero-Overlap Grid & Collision Engine
* **Smart Auto-Placement:** Newly added app shortcuts, native Android widgets, and Photo Frames automatically find the first open space on the active desktop—never stacking on top of existing items.
* **Collision-Free Drag & Pinch-Resize:** Drag icons anywhere or two-finger pinch-resize widgets and photo frames with built-in boundary and collision protection.

### 🎨 Rich Customization & Wallpaper Controls
* **Home & Lock Screen Wallpapers:** Set custom home screen backgrounds per desktop, plus a dedicated **Lock Screen Wallpaper** picker (`WallpaperManager.FLAG_LOCK`) to update the native Android lock screen directly.
* **11 Curated Themes & 12 Accent Colors:** Choose from *Aurora Blue*, *Midnight Black*, *Neon Purple*, *Ocean Teal*, *Light Glass*, *Graphite*, *Rose Gold*, *Forest Green*, *Sunset*, *Arctic Silver*, and *Crimson Night*.
* **Taskbar Modes:** Switch between a frosted glass transparent taskbar or accent-tinted taskbar styling.

### 🛠️ Built-In Desktop Tools & Widgets
* **Windows-Style Start Menu:** Instant app search, scrollable app grid, and long-press drag-to-desktop shortcut creation.
* **Native Android Widget Host:** Long-press any empty space on the desktop to pick, bind, configure, and pinch-resize system widgets.
* **Independent Photo Frame:** Display a movable, pinch-resizable photo frame on your desktop separate from your wallpaper.
* **Integrated Utilities:** Quick access to **Weather** (with GPS city auto-detection via Open-Meteo), **Notes**, **Calendar**, **Calculator**, **Stopwatch**, **Timer**, and **Local Music Player**.

---

## 🏗️ Project Architecture

```text
app/src/main/
├── AndroidManifest.xml                  # Permissions, queries, and activity declarations
└── java/com/lava/desktop/
    ├── MainActivity.kt                  # App entry point and edge-to-edge Compose host
    ├── DesktopScreen.kt                 # Main desktop canvas, taskbar, panels, and utilities
    ├── VectorExtras.kt                  # VirtualDesktopPill, PinchMovableBox, and app info helpers
    └── VectorUpdates.kt                 # LockScreenWallpaperHelper, DesktopWorkspaceManager & GridCollisionManager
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
   cd vector_main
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
| `SET_WALLPAPER` | Applies images directly to the native Android lock screen. |

---

## 📝 Note on MDM-Managed Devices
On institutional or enterprise MDM-managed tablets (such as government-distributed tablets), the device administrator policy may restrict third-party apps from registering as the default `HOME` launcher. Vector works both as a standalone full-screen desktop workspace app (`CATEGORY_LAUNCHER`) and, on standard consumer Android devices, as a full default Home screen replacement (`CATEGORY_HOME`).

---

<div align="center">
  <sub>Built with ❤️ using Kotlin & Jetpack Compose</sub>
</div>
