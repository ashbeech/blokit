# Grass App

Create physical distance between you and your infinite scroll distraction, via this app and an NFC tag.

Available for **iOS** and **Android**.

## Features

- 🔒 Block distracting apps (Screen Time API on iOS, Accessibility Service on Android)
- 📱 Multiple custom modes (Work, Focus, Family Time, etc.)
- 🏷️ NFC tag activation for physical commitment
- ⏱️ Track focus time with built-in timer
- 🎨 Clean, modern native UI (SwiftUI on iOS, Jetpack Compose on Android)
- 🔐 Strict Mode to prevent uninstallation during sessions (Android)

## Project Structure

```
Grass/
├── ios/                    # iOS app (Swift/SwiftUI)
│   ├── Grass/
│   ├── Grass.xcodeproj/
│   ├── GrassTests/
│   └── GrassUITests/
├── android/                # Android app (Kotlin/Jetpack Compose)
│   ├── app/
│   ├── gradle/
│   └── build.gradle.kts
├── LICENSE
└── README.md
```

## NFC Tags to Buy (UK)

**Recommended: NTAG215 Tags**

Buy from these UK suppliers:

1. **Amazon UK** (Prime delivery):

   - Search: "NTAG215 NFC Tags"
   - Price: £8-12 for 10 tags

2. **The Card Group UK**

   - NTAG215 white PVC cards or stickers
   - https://www.thecardgroup.co.uk

3. **TagsForDroid UK**

   - NTAG215 compatible tags
   - Various form factors (stickers, cards, keyfobs)

4. **eBay UK**
   - Search: "NTAG215 NFC"
   - Cheaper in bulk (20-50 tags)

**Specifications:**

- Chip: NTAG215 or NTAG216
- Memory: 504-888 bytes
- Form factor: 25mm round stickers work great

---

# iOS Setup

## Requirements

- iOS 16.0+
- Xcode 15.0+
- Apple Developer Account (for Screen Time API entitlements)
- Physical device (NFC doesn't work in Simulator)

## Setup Instructions

### 1. Xcode Configuration

1. Open `ios/Grass.xcodeproj` in Xcode
2. Update Team & Bundle ID:
   - Select project in Navigator
   - Under "Signing & Capabilities"
   - Choose your Team
   - Change Bundle Identifier to something unique (e.g., `com.yourname.grass`)

### 2. Add Required Capabilities

The project includes these capabilities (already configured):

- ✅ Family Controls
- ✅ Near Field Communication Tag Reading

You'll need to:

1. Request Family Controls entitlement from Apple:

   - Go to https://developer.apple.com/contact/request/family-controls-distribution
   - Fill out the form explaining your use case
   - Wait 1-3 business days for approval

2. NFC entitlement is already configured (no approval needed)

### 3. Build & Run

```bash
cd ios/
# Connect your iPhone
# Select it as the target device in Xcode
# Press Cmd+R to build and run
```

### 4. First Launch Setup

1. Grant Family Controls permission (one-time setup)
2. Grant NFC reading permission
3. Create your first mode and select apps to block

### 5. NFC Tag Programming (Optional)

1. Open Shortcuts app on iPhone
2. Create new Automation > NFC
3. Scan your blank NFC tag
4. Add action: "Open App" → Select "Grass"
5. Name it (e.g., "Grass Lock")

---

# Android Setup

## Requirements

- Android 8.0 (API 26)+
- Android Studio Hedgehog or newer
- Physical device with NFC support

## How It Works

The Android version uses:

- **Accessibility Service** - Monitors `TYPE_WINDOW_STATE_CHANGED` to detect blocked apps
- **Display Overlay** (`TYPE_APPLICATION_OVERLAY`) - Shows fullscreen blocking screen
- **Device Admin** - Optional "Strict Mode" to prevent uninstallation during sessions
- **NFC** - Same trigger/unlock flow as iOS

## Setup Instructions

### 1. Open in Android Studio

```bash
cd android/
# Open the 'android' folder in Android Studio
```

### 2. Build & Run

1. Connect your Android phone via USB
2. Enable Developer Options and USB Debugging
3. Click Run (or press Shift+F10)

### 3. Grant Permissions

On first launch, you'll need to grant:

1. **Accessibility Service** (Required)

   - Settings → Accessibility → Grass → Enable
   - This allows the app to detect when blocked apps are opened

2. **Display Over Other Apps** (Required)

   - Settings → Apps → Grass → Display over other apps → Allow
   - This allows the blocking overlay to appear

3. **Device Administrator** (Optional - for Strict Mode)
   - Prevents the app from being uninstalled during focus sessions
   - Can be enabled in-app

### 4. Configure Apps to Block

1. Tap "Configure Apps" in the app
2. Select which apps you want to block during focus sessions
3. Apps will be blocked when you start a session

### 5. Using NFC

- Simply tap your NFC tag to toggle blocking on/off
- The app handles NFC tags automatically via foreground dispatch
- Works with blank NTAG215/216 tags (no programming needed)

## Google Play Submission

To publish on Google Play, you'll need to submit the **Accessibility API Permission Declaration Form**:

1. Go to Google Play Console → Policy → App content
2. Select "Sensitive app permissions"
3. Fill out the Accessibility Services declaration:
   - **Core functionality:** "Deterministic rule-based automation for digital wellbeing"
   - **User benefit:** "Helps users maintain focus by blocking distracting apps"
   - Explain that the service only monitors window state changes to detect blocked apps

This is standard for app blockers — AppBlock, Brick, and similar apps have all gone through this process.

---

## Troubleshooting

### iOS

**"Family Controls authorization failed"**

- Make sure you've requested the entitlement from Apple
- Check it's approved in your developer account

**NFC not reading**

- Only works on physical devices (not simulator)
- Hold phone near tag for 2-3 seconds

### Android

**Accessibility Service keeps turning off**

- Some manufacturers aggressively kill background services
- Disable battery optimization for Grass
- Add to "protected apps" if your phone has this feature

**Overlay not showing**

- Verify "Display over other apps" permission is granted
- Some phones require additional permissions in Settings

**Apps still opening despite blocking**

- Ensure Accessibility Service is enabled and running
- Check that the app is in your blocked list

---

## License

Copyright (c) 2026 Ash Beech. All rights reserved.

This software is proprietary and confidential. Unauthorized copying, modification, distribution, or use of this software, via any medium, is strictly prohibited.

---

## Credits

**Built with:**

- iOS: SwiftUI, FamilyControls, CoreNFC, ManagedSettings
- Android: Kotlin, Jetpack Compose, Accessibility API, NFC API

Designed and built by Ash Beech.
