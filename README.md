# Floating Bubble App

A native Android application that creates a floating bubble overlay with customizable click actions.

## Features

- **Floating Bubble**: Draggable bubble that appears on top of all apps
- **Multi-Click Detection**: Single, double, and triple click support
- **Customizable Actions**: 
  - Toggle Flashlight
  - Simulate Back Button
  - Open Camera
  - Show Toast Message
- **Persistent Service**: Works even when app is closed
- **Easy Configuration**: Simple UI to set up click actions

## Requirements

- Android 7.0 (API 24) or higher
- Overlay permission (automatically requested)
- Camera permission (for camera and flashlight features)

## Installation

1. Download the APK file
2. Enable "Install from unknown sources" in your device settings
3. Install the APK
4. Grant overlay permission when prompted
5. Grant camera permission when prompted

## Usage

1. Open the app
2. Configure your preferred actions for single, double, and triple clicks
3. Toggle ON the floating bubble
4. The bubble will appear on your screen
5. Drag it anywhere and use your configured click actions

## Permissions

- `SYSTEM_ALERT_WINDOW` - For floating overlay
- `CAMERA` - For camera access and flashlight
- `FLASHLIGHT` - For flashlight control

## Development

Built with:
- Java
- Android SDK
- Native Android UI (no external libraries)

## Author

Created for learning Android development

## License

Open source - feel free to modify and use