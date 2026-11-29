# Carrier Integration Plan — Voicemail √

## Product constraint
Voicemail √ must remain a companion app. It must never request the Android default-dialer role.

## Why a different integration is required
Android's public VisualVoicemailService is bound only to the current default dialer. The standard visual-voicemail SMS send API also requires the current default dialer. Therefore this project will not build its core sync around those APIs.

## Integration strategy
Use only carrier-authorized interfaces:
1. Prefer a documented carrier API, partner SDK, or carrier-approved authentication flow.
2. If a carrier supports voicemail-to-email or another official delivery/export mechanism, evaluate it as an optional message source.
3. Do not scrape carrier apps, reverse engineer private endpoints, intercept private SMS, or collect carrier account passwords.
4. If a carrier offers no supported non-dialer integration, mark it unsupported rather than promising compatibility.

## First target: Mint Mobile
Research and verify:
- Whether Mint offers a documented third-party voicemail API or partner program.
- Whether Mint supports voicemail-to-email or another authorized message delivery option.
- Which Android third-party voicemail apps Mint officially documents and what setup mechanism they use.
- Whether the Motorola device and Mint plan expose a supported integration path that does not require default-dialer status.

No API endpoint, credentials, or protocol should be guessed or hardcoded.

## App architecture
- Carrier adapter interface: each supported carrier implements its own authorized connection.
- Message model: stable message ID, caller number/name when supplied, received timestamp, duration, read state, audio source, and source carrier.
- Local inbox: display and manage only messages the app is authorized to receive.
- Playback: stream or download audio only from authorized sources; handle expired links and network failures.
- Privacy: store credentials securely with Android Keystore-backed encryption; never log passwords, tokens, or voicemail audio.
- Clear status: show connected, setup required, unsupported, or connection error per carrier.

## Development milestones
1. Verify build and install the starter APK on a real device.
2. Complete the inbox UI using clearly labeled sample messages (not fake live voicemail).
3. Establish the Mint integration facts above before writing a network client.
4. Implement one verified authorized source end-to-end.
5. Test new message, playback, read/unread, deletion, reconnect, SIM changes, and failure states.
6. Add additional carrier adapters only after each is independently verified.

## Current status
The existing app is a UI starter. It does not currently sync, download, transcribe, or play real voicemail. No carrier integration has been verified yet.
