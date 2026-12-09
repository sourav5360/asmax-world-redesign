# ASMAX World — Redesigned Android Companion App

A clean, dark-mode-first Jetpack Compose Android companion app for ASMAX motorcycle helmet intercoms with real Android Bluetooth/BLE scanning, GATT battery reading, and system `AudioManager` volume/mute control.

## Features
- **Home**: Real Bluetooth/BLE headset scanning & connection, live auto-detect (`ACL_CONNECTED` / `ACL_DISCONNECTED`), GATT/BT battery readout, Intercom Mode switcher (`Free Mesh`, `Group Mesh`, `CloudTalk 5G`), quick controls (`Intercom`, `Microphone`, `"Hi Max"`, `Music Share`), and real system volume slider.
- **Sound**: Equalizer presets (`Balanced`, `Highway`, `Bass`, `Vocal`), Intercom / Music / Navigation balance sliders, Music Ducking (`-60%`), Wind Noise Cancellation (ENC), Speed-Sensitive Volume, and Helmet LED customization.
- **Settings**: Bluetooth device picker, Helmet Profile switcher, Firmware OTA flow, Voice Prompt Language, Auto-Answer Calls, Crash Detection toggle, and direct Android Background Battery Optimization settings.

## Building Locally
1. Open the project in **Android Studio** (or install **JDK 17** and Android SDK Platform 36).
2. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
