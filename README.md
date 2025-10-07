# Edge Detection (Android + OpenCV C++ + OpenGL ES + Web TS)

This project demonstrates a real-time camera pipeline on Android:

- Camera frames captured on Android
- Frames processed in native C++ using OpenCV via JNI (Canny/Grayscale)
- Output rendered using OpenGL ES 2.0 as a texture
- A minimal TypeScript web viewer that can display a sample processed frame and stats

## Project Structure

```
/app      - Android app (Kotlin)
/jni      - C++ OpenCV processing (lives under app/src/main/cpp)
/gl       - OpenGL renderer classes (under app/src/main/java/.../gl)
/web      - TypeScript web viewer
```

Android Studio will recognize everything under `app/`. Native code and GL live inside the module.

## Prerequisites

- Android Studio (Giraffe+), Android SDK 35
- NDK and CMake installed via SDK Manager
- OpenCV Android SDK downloaded: place somewhere on disk, e.g. `C:/opencv/OpenCV-android-sdk`
- Set environment variable `OpenCV_DIR` to `.../OpenCV-android-sdk/sdk/native/jni`
  - On Windows (PowerShell): `$env:OpenCV_DIR = 'C:/opencv/OpenCV-android-sdk/sdk/native/jni'`

## Build (Android)

1. Open Android Studio → Open this folder
2. Ensure NDK + CMake are installed
3. Sync Gradle; Build → Make Project
4. Run on a device (minSdk 24)

If CMake cannot find OpenCV, verify `OpenCV_DIR` points to the `sdk/native/jni` folder from the OpenCV Android SDK.

## Web Viewer

Under `/web` you'll find a minimal TS project:

- `npm install`
- `npm run build` (outputs to `web/dist`)
- Open `web/public/index.html` in a browser

## Notes

- The native C++ implements a JNI API to accept RGBA frames and returns an edge-detected buffer. For performance, you would normally texture directly using PBOs/GL interop; here we keep it simple.
- Toggle between raw and edges with the UI button.
- FPS overlay is updated in `MainActivity`.

## Git

Initialize and push to your repository:

```
# inside project root
git init
git add .
git commit -m "chore: initial scaffold (Android + NDK + OpenCV + GL + Web)"
# then create a new GitHub repo and set remote
# git branch -M main
# git remote add origin <your_repo_url>
# git push -u origin main
```

