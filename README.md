# DataPilot

DataPilot is a personal Android control and sync system that allows users to monitor, manage, and interact with their own Android device from a laptop. The system operates locally and securely via cloud/local networking with full user consent.

## Features

- **Real-time Sync**: Notifications, SMS, and device state synchronization.
- **Remote Commands**: Dashboard actions for screenshots, locations, and more.
- **File Management**: Remote file browsing and downloads.
- **Secure Networking**: JWT encryption and pairing-key secured WebSocket connection.

## Architecture

DataPilot consists of three main modules:
1. **Android App (Device Agent)**: Kotlin app that collects data and listens for commands.
2. **Backend Server**: Node.js/Express system handling WebSocket relay and database caching.
3. **Laptop Dashboard**: React/Next.js interface displaying feeds and controlling the device.

## Getting Started

Refer to specific module directories for setup and usage instructions:
- `/android-app`
- `/server`
- `/dashboard`

## Feature Workflows

### 1. Notification Sync
**Android** (`NotificationListenerService`) intercepts notification -> Saved to local Room DB -> Extracted and encrypted -> Sent to **Server** (`POST /api/device/upload`) -> Evaluated and forwarded via Socket.io to **Dashboard**.

### 2. Live Command Dispatch
**Dashboard** User clicks "Capture Screenshot" -> Emits `dispatch_command` to **Server** -> Server pushes `device_command` to connected **Android** websocket -> Android `CommandManager.kt` reads `capture_screenshot` -> triggers `ScreenshotService.kt` -> Utilizes `MediaProjectionManager` to fulfill request -> Result synced to Server.

### 3. Reconnection Handling
If Android loses network, `NetworkChangeReceiver.kt` listens for OS-level connectivity intents. Once back online, the `WebSocketManager` reconnects using exponential backoff (2s, 4s, 8s, etc.). Failed payloads are queued locally.
