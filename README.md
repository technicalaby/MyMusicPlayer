# My Music Player

A lightweight, fast, 100% offline Android Music Player built with **Kotlin**, **Jetpack Compose (Material 3)**, and **Android Media3 ExoPlayer**.

- No database (no SQLite, Room, Firebase, or backend)
- No login or internet connection required
- Plays local audio directly from your Android phone

---

## Features

- **Home Screen**: App logo & branding, Currently Playing hero card with album art, title, artist, live progress bar, playback controls, library shortcuts, and Recently Played songs.
- **All Songs Screen**: Automatically scans local audio via Android `MediaStore` (`MP3`, `WAV`, `M4A`, `AAC`, `OGG`, `FLAC`), live search by song/artist/album, alphabetical & artist/recent sorting, and Shuffle All.
- **Now Playing Screen**: Full-screen dark player with album artwork, seek bar, Play/Pause, Next, Previous, Shuffle, Repeat (`Off` / `All` / `One`), Favorite toggle, and Volume slider.
- **Mini Player**: Persistent bottom bar showing song name, artist, album art, Play/Pause, and Next button. Tap anywhere on it to open the full Now Playing screen.
- **Favorites & Recently Played**: Stored locally on your device using `SharedPreferences` (no database).
- **Background Playback**: Powered by Media3 `MediaSessionService` with foreground playback notification controls, lock-screen controls, audio focus handling, and headphone unplug pause support.
- **Modern Dark UI**: Black & dark grey surfaces with customizable Purple / Blue accent colors.
- **Android 7.0+ Support**: Handles `READ_MEDIA_AUDIO` on Android 13+ and `READ_EXTERNAL_STORAGE` on Android 7.0–12L.

---

## Project Structure

```text
MyMusicPlayer/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mymusicplayer/app/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── test/java/com/mymusicplayer/app/
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── .github/
│   └── workflows/
│       └── build-apk.yml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── .gitignore
```

---

## Beginner Guide: How to Upload to GitHub & Generate Your APK

You do **not** need Android Studio installed on your computer. GitHub Actions will compile the Android APK in the cloud for free!

### Step 1: Create a GitHub Repository
1. Sign in to [GitHub](https://github.com).
2. Click the **+** icon in the top-right corner and select **New repository**.
3. Name it `MyMusicPlayer`, choose Public or Private, and click **Create repository** (leave "Add a README" unchecked).

### Step 2: Upload the Project to GitHub

#### Option A: Using Git in Terminal / PowerShell
Open PowerShell inside the `MyMusicPlayer` folder and run:

```powershell
git init
git add .
git commit -m "Initial commit: My Music Player Android app"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/MyMusicPlayer.git
git push -u origin main
```

*(Replace `YOUR_USERNAME` with your GitHub username.)*

#### Option B: Uploading via GitHub Website
1. On your new empty repository page, click **uploading an existing file**.
2. Drag and drop **all files and folders inside `MyMusicPlayer/`** (make sure `.github/workflows/build-apk.yml` and `gradlew` are included).
3. Click **Commit changes** to the `main` branch.

### Step 3: Build & Download the APK from GitHub Actions
1. Open your repository on GitHub and click the **Actions** tab at the top.
2. You will see a workflow run named **Build Android APK** automatically running (triggered by your push to `main`).
   - You can also start a build manually anytime by clicking **Build Android APK** → **Run workflow** → **Run workflow**.
3. Wait 2–4 minutes until the run shows a green checkmark.
4. Click on the completed workflow run.
5. Scroll down to the **Artifacts** section and click **My-Music-Player-APK**.
6. A `.zip` file will download. Extract it to get `app-debug.apk`.

### Step 4: Install the APK on Your Android Phone
1. Copy `app-debug.apk` to your Android phone (via USB cable, Google Drive, or messaging yourself).
2. Tap `app-debug.apk` on your phone.
3. If prompted, allow **Install unknown apps** for your file manager/browser.
4. Tap **Install**, open **My Music Player**, and grant **Music and audio** permission when asked.

---

## Local Build Instructions (Optional, if using Android Studio)

If you prefer building locally:
1. Install **Android Studio** with **JDK 17** and **Android SDK 35**.
2. Open the `MyMusicPlayer` folder in Android Studio.
3. Wait for Gradle sync to complete, or run:

```bash
./gradlew assembleDebug
```

The generated APK will be located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
