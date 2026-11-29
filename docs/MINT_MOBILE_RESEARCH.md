# Mint Mobile integration research

Checked against Mint Mobile's public help pages on 2026-11-29.

## What Mint publicly documents
- Mint says Android devices may need a third-party visual voicemail app and instructs customers to follow that app developer's setup steps.
- Mint's public help page does not publish a third-party developer API, API credentials, or a supported endpoint for retrieving mailbox messages.
- Mint's Android voicemail guide describes saving/exporting/archive options on some Android devices. This supports a manual import workflow when the phone or carrier voicemail app exposes an audio file.

## Development decision
Do not assume Mint exposes an API just because it recommends third-party voicemail apps. Before implementing live sync, request confirmation from Mint support or obtain official developer/partner documentation for the exact supported protocol.

## Current non-default-dialer feature path
Implement manual import of voicemail audio files selected by the user through Android's system document picker. Copy selected audio into app-private storage and play it inside Voicemail √. This is not automatic synchronization and does not claim to connect to Mint's mailbox.

## Sources
- Mint Mobile, "How do I set up visual voicemail?": https://www.mintmobile.com/help/how-do-i-set-up-visual-voicemail/
- Mint Mobile, "How to change & setup voicemail on Android": https://www.mintmobile.com/blog/how-to-change-voicemail-on-android/
