# Implementation Plan - AudioNode Mobile

Design and implement a production-ready Android application that turns a phone into a wireless microphone over local Wi-Fi via UDP.

## User Review Required

> [!IMPORTANT]
> **Clean Architecture & Scalability**: The project will be structured using Clean Architecture to ensure future features (mixer, discovery, etc.) can be added with minimal friction.
> **Decoupling Audio & Networking**: Audio capture (`AudioRecorder`) and network transmission (`AudioSender`) will be in separate classes, coordinated by a `StreamingManager`.
> **Dependency Injection**: Hilt will be used for DI to maintain a decoupled architecture.
> **Network Protocol**: Initial implementation uses UDP for low latency. Reliability mechanisms (like ACK/NACK or Sequence Numbers) are not requested for MVP but the architecture will allow adding them later.
> **Modern State Management**: `StateFlow` will be used for UI state to follow modern Android best practices.

## Proposed Changes

### [Core Infrastructure]

#### [MODIFY] [build.gradle.kts (project)](file:///C:/Users/nameless/Documents/AudioNodeMobile/build.gradle.kts)
- Add Hilt plugin.

#### [MODIFY] [build.gradle.kts (app)](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/build.gradle.kts)
- Add dependencies for Hilt, Navigation, DataStore, and Lifecycle.

#### [NEW] [AudioNodeApplication.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/AudioNodeApplication.kt)
- Standard Hilt application class.

### [Core & Protocol]

#### [NEW] [AudioConfig.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/core/config/AudioConfig.kt)
- Centralized constants for sample rate (48kHz), encoding (PCM 16-bit), and buffer sizes.

#### [NEW] [ConnectionState.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/core/model/ConnectionState.kt)
- Sealed class representing the current connection status (Disconnected, Connecting, Connected, Error).

#### [NEW] [AppLogger.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/core/util/AppLogger.kt)
- Centralized logging utility to ensure consistent logging across the app.

#### [NEW] [PacketType.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/protocol/PacketType.kt)
- Enum defining the types of packets (e.g., PCM_DATA, CONTROL).

#### [NEW] [PacketBuilder.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/protocol/PacketBuilder.kt)
- Handles construction of data packets. Separates protocol logic from networking.

### [Audio & Networking]

#### [NEW] [AudioRecorder.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/audio/AudioRecorder.kt)
- Manages `AudioRecord` for capturing raw PCM audio data.

#### [NEW] [AudioSender.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/network/AudioSender.kt)
- Interface for sending audio packets over the network.

#### [NEW] [UdpAudioSender.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/network/UdpAudioSender.kt)
- Implementation of `AudioSender` using `DatagramSocket` for UDP transmission.

#### [NEW] [StreamingManager.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/stream/StreamingManager.kt)
- Interface for coordinating the flow from `AudioRecorder` to `AudioSender`.

#### [NEW] [DefaultStreamingManager.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/stream/DefaultStreamingManager.kt)
- Implementation that coordinates `AudioRecorder`, `PacketBuilder`, and `AudioSender` using Coroutines.

### [Settings & Data]

#### [NEW] [SettingsRepository.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/settings/SettingsRepository.kt)
- Interface for managing app settings (IP, Port, etc.).

#### [NEW] [DataStoreSettingsRepository.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/settings/DataStoreSettingsRepository.kt)
- Implementation using Jetpack DataStore for persistent settings.

### [UI Layer]

#### [NEW] [MainNavigation.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/ui/navigation/MainNavigation.kt)
- Setup Compose Navigation for Home and Settings screens.

#### [NEW] [HomeViewModel.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/ui/home/HomeViewModel.kt)
- Manages connection state and stream status.

#### [NEW] [HomeScreen.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/ui/home/HomeScreen.kt)
- Material 3 Home screen with status cards and control buttons.

#### [NEW] [SettingsViewModel.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/ui/settings/SettingsViewModel.kt)
- Manages editing and saving configuration.

#### [NEW] [SettingsScreen.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/ui/settings/SettingsScreen.kt)
- Material 3 Settings screen.

### [DI Layer]

#### [NEW] [AppModule.kt](file:///C:/Users/nameless/Documents/AudioNodeMobile/app/src/main/java/com/audionode/mobile/di/AppModule.kt)
- Hilt module for providing repositories and stream implementations.

## Verification Plan

### Automated Tests
- Unit tests for `SettingsRepository` (DataStore logic).
- Mock tests for `HomeViewModel` to verify stream start/stop logic.

### Manual Verification
- Deploy to an Android device.
- Verify `AudioRecord` permission handling.
- Check UI layout and responsiveness in light/dark mode.
- Use a simple UDP listener on a PC to verify data packets are being sent (48kHz Mono 16-bit PCM).
