# PocketSSH

A modern, secure, and intuitive SSH client for Android, built with Kotlin and Jetpack Compose.

## Overview
PocketSSH allows developers and system administrators to manage and connect to remote servers directly from their Android devices. Designed with security and ease-of-use in mind, it leverages native Android hardware-backed security (Android KeyStore) and Biometric authentication to securely store SSH credentials and private keys. 

## Key Features & Domain Model
- **Secure Host Storage**: Saves remote host profiles (IP, Port, Username, Label).
- **Biometric Vault (`BiometricSecretVault`)**: Utilizes `AES/GCM/NoPadding` encryption tied to the Android KeyStore. Requires explicit Biometric prompt authentication (fingerprint/face) to decrypt saved passwords or private keys before establishing an SSH connection.
- **SSH Connectivity Engine**: Powered by JSch, handling both Password and Public Key authentication methods seamlessly.
- **Modern Jetpack Compose UI**: Features a sleek, responsive interface utilizing Material Design 3, including a scrollable host carousel and a robust command runner interface.
- **Terminal & TouchBar**: A dedicated terminal panel for reading outputs and a specialized "TouchBar" of quick-access keys/commands optimized for mobile typing.

## Prerequisites
- Android Studio (Iguana or newer recommended)
- Java Development Kit (JDK) 17+
- Android SDK (Min SDK 24 / Target SDK 34)
- A physical Android device with Biometric capabilities (for full KeyStore testing, though emulators can simulate biometrics)

## Installation & Setup

1. **Clone the repository**:
   ```bash
   git clone git@github.com:Pras2005/pocketssh.git
   ```

2. **Open the project**:
   - Open Android Studio.
   - Select **File > Open** and navigate to the cloned `pocketssh` directory.
   - Allow Gradle to sync and download necessary dependencies.

3. **Build and Run**:
   - Select a physical device or emulator from the run configurations.
   - Click the green **Run** (Play) button or use the Gradle wrapper from the terminal:
     ```bash
     ./gradlew assembleDebug
     ```

## Project Structure
```text
pocketssh
├── app/
│   ├── build.gradle.kts                 # App-level build configurations
│   └── src/main/
│       ├── AndroidManifest.xml          # App permissions and declarations
│       └── java/com/mad/mobileassist/
│           ├── MainActivity.kt          # Primary Compose activity
│           ├── PocketSshApp.kt          # Application class
│           ├── data/
│           │   ├── BiometricSecretVault.kt  # KeyStore/Biometric encryption wrapper
│           │   ├── SecureHostStorage.kt     # SharedPrefs based host metadata storage
│           │   └── SshSessionRepository.kt  # JSch SSH execution engine
│           ├── domain/
│           │   └── SshModels.kt         # Data classes (Host, Commands)
│           ├── presentation/
│           │   ├── SshViewModel.kt      # MVI/MVVM logic bridge
│           │   ├── components/          # Reusable Compose UI widgets
│           │   └── screens/
│           │       └── SshWorkbenchScreen.kt # Main dashboard UI
│           └── ui/theme/                # Material 3 typography and colors
├── build.gradle.kts                     # Project-level build configurations
└── settings.gradle.kts                  # Gradle modules config
```
