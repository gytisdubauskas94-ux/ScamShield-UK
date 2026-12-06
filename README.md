# ScamShield UK — Android starter (0.1.0)

This is an early native Android foundation, not a finished security product.

## Included
- Kotlin + Jetpack Compose dashboard in the approved dark teal / aqua direction.
- Android Sharesheet text receiver (`ACTION_SEND`, `text/plain`).
- Basic local warning-pattern demonstration.
- ML Kit dependencies prepared for on-device OCR and barcode/QR work.
- GitHub Actions workflow to build a debug APK without a local PC.

## Important limitations
- The current checker is a demonstration heuristic, not threat intelligence.
- It does not verify domains, phone numbers, senders, sellers, or message authenticity.
- A result with no warning signs does not mean safe.
- QR/OCR libraries are included but their user flows are not implemented yet.
- No notification access, SMS access, call-log access, VPN, or background monitoring is requested.
- This build has not been compiled or tested on a physical Samsung device in this environment.

## Build without Android Studio
Push this project to a GitHub repository. Open the repository's Actions tab, choose
"Build ScamShield Android APK", and run the workflow. Download the
`ScamShield-UK-debug-apk` artifact from the completed workflow run.

Requires GitHub Actions availability for the repository. No paid API key is required.
