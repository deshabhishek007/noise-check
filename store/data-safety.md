# Play Console — Data Safety form answers

Fill the "Data safety" section in Play Console exactly as below.

## Data collection and sharing
- **Does your app collect or share any of the required user data types?** → **No**
  (The app processes microphone audio in real time to compute dB and discards it; nothing is
  collected, stored, or transmitted. No internet permission is declared.)

## Security practices
- **Is all of the user data encrypted in transit?** → Not applicable (no data is transmitted).
- **Do you provide a way for users to request that their data be deleted?** → Not applicable
  (no data is collected). Settings live only in local app storage and are removed on uninstall.

## Data types — mark ALL as "not collected"
- Location: No
- Personal info: No
- Financial info: No
- Health and fitness: No
- Messages: No
- Photos and videos: No
- Audio files: **No** — microphone audio is analysed live and never recorded or stored
- Files and docs: No
- Calendar: No
- Contacts: No
- App activity: No
- Web browsing: No
- App info and performance: No
- Device or other IDs: No

## Permissions declared
- `RECORD_AUDIO` — real-time sound measurement only (no recording/storage/sharing)
- `android.hardware.microphone` (feature)
- No `INTERNET` permission

> Note: If Play flags the microphone permission, explain in the review notes that audio is
> used only for live SPL measurement and is never recorded, saved, or sent anywhere.
