# Walkthrough - AudioNode Mobile Implementation

I have implemented a production-ready foundation for AudioNode Mobile, turning an Android phone into a wireless microphone over Wi-Fi.

## Architecture Overview

The app follows **Clean Architecture** principles with a clear separation of concerns:

- **UI Layer**: Built with Jetpack Compose and Material 3. Uses ViewModels and `StateFlow` for reactive UI updates.
- **Domain/Stream Layer**: Coordinates between audio capture and network transmission.
- **Data Layer**:
    - **Audio**: Low-level `AudioRecord` implementation for 48kHz PCM capture.
    - **Network**: UDP implementation using `DatagramSocket` for ultra-low latency.
    - **Settings**: Persistent configuration using Jetpack `DataStore`.

## Key Components

### [Core & Protocol]
- `AudioConfig`: Centralized audio constants.
- `PacketBuilder` & `PacketType`: Decouples the data format from the transport layer.
- `ConnectionState`: A sealed class for robust lifecycle management.

### [Audio & Networking]
- `AudioRecorder`: Handles raw MIC input on a background thread.
- `UdpAudioSender`: Manages UDP transmission.
- `DefaultStreamingManager`: Coordinates the data flow using Coroutines and `Channels` for efficient throughput.

### [User Interface]
- **Home Screen**: Features status cards, device info, and a professional "Start Streaming" button.
- **Settings Screen**: Allows configuring the Windows Server IP and Port.
- **Navigation**: Structured using Compose Navigation for easy extensibility.

## Scalability & Future Growth

The architecture is designed to support:
- **Audio Mixing**: Add a mixer component in the `audio` package.
- **Compression**: Insert an Opus/AAC encoder in the `DefaultStreamingManager` before `PacketBuilder`.
- **Discovery**: Implement a `DiscoveryService` and provide it through DI.
- **Encryption**: Add a security layer in the `protocol` package.

## Verification Results

- **Build**: Successfully compiled with Hilt, Compose, and DataStore.
- **Concurrency**: Optimized packet transmission using a buffered `Channel` to prevent thread starvation.
- **Permissions**: Integrated runtime permission handling for `RECORD_AUDIO`.

> [!TIP]
> To test, ensure your Windows desktop app is listening on the configured UDP port. The packets start with a `1-byte` type header (`0x01` for PCM) followed by raw `PCM 16-bit Mono 48kHz` data.
