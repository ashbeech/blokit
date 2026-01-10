# Grass™ – Touch it.

Create physical distance between you and your infinite scroll distraction, via this app and an NFC tag.

## Features

- 🔒 Block distracting apps with Screen Time API
- 📱 Multiple custom modes (Work, Focus, Family Time, etc.)
- 🏷️ NFC tag activation for physical commitment
- ⏱️ Track focus time with built-in timer
- 🎨 Clean, modern SwiftUI interface
- 👥 Share modes between users

## NFC Tags to Buy (UK)

**Recommended: NTAG215 Tags**

Buy from these UK suppliers:

1. **Amazon UK** (Prime delivery):

   - Search: "NTAG215 NFC Tags"
   - Price: £8-12 for 10 tags
   - Link example: NTAG215 NFC Stickers/Cards

2. **The Card Group UK**

   - NTAG215 white PVC cards or stickers
   - Professional quality
   - https://www.thecardgroup.co.uk

3. **TagsForDroid UK**

   - NTAG215 compatible tags
   - Various form factors (stickers, cards, keyfobs)

4. **eBay UK**
   - Search: "NTAG215 NFC"
   - Cheaper in bulk (20-50 tags)

**Specifications:**

- Chip: NTAG215 or NTAG216
- Memory: 504-888 bytes (plenty for our use)
- Form factor: Whatever you want to 3D print around
  - 25mm round stickers (easiest to embed)
  - 30mm square cards
  - Key fob style

**What NOT to buy:**

- Mifare Classic (older, less compatible)
- NTAG213 (smaller memory, but would work)
- Generic "NFC tags" without chip specification

## Requirements

- iOS 16.0+
- Xcode 15.0+
- Apple Developer Account (for Screen Time API entitlements)
- Physical device (NFC doesn't work in Simulator)

## Setup Instructions

### 1. Xcode Configuration

1. Open `Grass.xcodeproj` in Xcode
2. Update Team & Bundle ID:
   - Select project in Navigator
   - Under "Signing & Capabilities"
   - Choose your Team
   - Change Bundle Identifier to something unique (e.g., `com.yourname.grass`)

### 2. Add Required Capabilities

The project includes these capabilities (already configured in project):

- ✅ Family Controls
- ✅ Near Field Communication Tag Reading

You'll need to:

1. Request Family Controls entitlement from Apple:

   - Go to https://developer.apple.com/contact/request/family-controls-distribution
   - Fill out the form explaining your use case
   - Wait 1-3 business days for approval

2. Add NFC entitlement:
   - Already configured in the project
   - No approval needed

### 3. Build & Run

```bash
# Connect your iPhone
# Select it as the target device in Xcode
# Press Cmd+R to build and run
```

### 4. First Launch Setup

1. Grant Family Controls permission (one-time setup)
2. Grant NFC reading permission
3. Set a Screen Time passcode (write it down!)
4. Create your first mode

### 5. NFC Tag Programming

1. Open Shortcuts app on iPhone
2. Create new Automation > NFC
3. Scan your blank NFC tag
4. Add action: "Open App" → Select "Grass"
5. Name it (e.g., "Grass Lock")
6. Repeat for unlock tag

## TestFlight Distribution

**Yes, TestFlight is the way to go for testing with your partner.**

### Steps:

1. **Archive the app:**

   ```
   Xcode → Product → Archive
   ```

2. **Upload to App Store Connect:**

   - Window → Organizer
   - Select your archive
   - Click "Distribute App"
   - Choose "App Store Connect"
   - Follow prompts

3. **Create TestFlight Beta:**

   - Go to https://appstoreconnect.apple.com
   - Select your app
   - Go to TestFlight tab
   - Add internal testers (you + partner)
   - Must use email associated with Apple ID

4. **Install on devices:**
   - Both download TestFlight app from App Store
   - Accept invitation email
   - Install Grass app from TestFlight

**Note:** You need an active Apple Developer Program membership (£99/year) to use TestFlight.

### Alternative for Quick Testing (No TestFlight):

If you both have Macs and Xcode installed:

1. Connect iPhone via USB
2. Open project in Xcode
3. Select device as target
4. Press Cmd+R
5. Builds will last 7 days before needing rebuild

## Project Structure

```
Grass/
├── Grass/
│   ├── GrassApp.swift                # App entry point
│   ├── Models/
│   │   ├── GrassMode.swift           # Data model for modes
│   │   └── FocusSession.swift        # Timer/session tracking
│   ├── ViewModels/
│   │   ├── GrassViewModel.swift      # Main business logic
│   │   └── ModeEditorViewModel.swift # Mode creation/editing
│   ├── Views/
│   │   ├── MainView.swift            # Home screen
│   │   ├── ModeSelectionView.swift   # Choose mode
│   │   ├── ModeEditorView.swift      # Create/edit modes
│   │   ├── ActiveSessionView.swift   # While locked
│   │   ├── AppSelectionView.swift    # Pick apps to block
│   │   └── Components/
│   │       ├── GrassButton.swift     # Main action button
│   │       └── ModeCard.swift        # Mode display card
│   ├── Services/
│   │   ├── ScreenTimeManager.swift   # Screen Time API wrapper
│   │   ├── NFCManager.swift          # NFC tag reading
│   │   └── StorageManager.swift      # UserDefaults persistence
│   └── Info.plist
├── Grass.xcodeproj
└── README.md
```

## Usage

### Creating a Mode

1. Tap "+" to create new mode
2. Name it (e.g., "Deep Work")
3. Choose apps to block OR apps to allow
4. Save

### Activating with NFC

1. Select a mode
2. Tap phone to NFC tag
3. Apps are blocked immediately
4. Timer starts

### Activating without NFC

1. Select a mode
2. Long-press the deactivate button (3 seconds)
3. Apps are blocked
4. Timer starts

### Deactivating

1. Tap phone to unlock NFC tag
2. Or use "Unblokr" button in app

## 3D Printing the Case

The NFC tag should be embedded in your 3D printed case. Design considerations:

- Leave 2-3mm space for the tag
- Don't cover with metal (blocks NFC signal)
- Position tag near top/center for easy scanning
- Consider a slot design for inserting/removing tag

Tag dimensions (25mm round sticker):

- Diameter: 25mm
- Thickness: 0.5mm

## Troubleshooting

**"Family Controls authorization failed"**

- Make sure you've requested the entitlement from Apple
- Check it's approved in your developer account

**NFC not reading**

- Only works on physical devices (not simulator)
- Hold phone near tag for 2-3 seconds
- Try different position/angle

**Apps not blocking**

- Check Screen Time is enabled in Settings
- Verify app has Screen Time permissions
- Try restarting device

**TestFlight install fails**

- Verify tester email matches Apple ID
- Check they've accepted invitation
- Try removing and re-adding tester

## License

Copyright (c) 2026 Ash Beech. All rights reserved.

This software is proprietary and confidential. Unauthorized copying, modification, distribution, or use of this software, via any medium, is strictly prohibited.

## Credits

**Built with:**

- SwiftUI
- FamilyControls Framework
- CoreNFC
- ManagedSettings

Designed and built by Ash Beech.
