# WhatsApp Local Runtime — Node.js 24 Android Spike

## Decision

The user approved using a prerelease Android Node.js 24 runtime for development and testing only.

Pinned experiment inputs:

- Runtime project: `fogtape/nodejs-mobile`
- Runtime line: Node.js 24 LTS, upstream base tag `v24.22.1`
- Runtime release tag: `v24.22.1-0` (prerelease)
- Runtime source recipe commit: `d4aedf536d035bf4eeab7a7a6e18b73d154d0ea5`
- Android full archive: [nodejs-mobile-android-24.22.1-0.zip](https://github.com/fogtape/nodejs-mobile/releases/download/v24.22.1-0/nodejs-mobile-android-24.22.1-0.zip)
- GitHub release asset ID: `666076243`
- Archive size reported by GitHub: `112853733` bytes
- Expected SHA-256 reported by GitHub release asset metadata: `d6fd9f610fe5d81fede8f0d400c5a62723247725a19831835f15abf4f0604250`
- SHA256SUMS asset ID: `666076249` (410 bytes)
- Baileys package: `@whiskeysockets/baileys`
- Baileys version candidate: `7.3.0` (exact pin only; re-check advisory status before installation)
- Baileys minimum engine: Node.js 20.0.0

The SHA-256 above is the digest exposed by GitHub's release asset metadata. The archive has **not yet been downloaded and independently hashed in this workspace**, and the text contents of `SHA256SUMS` have not yet been retrieved. Do not treat this as completed archive verification or integrate the binary until a downloaded archive independently matches this digest and the upstream checksum manifest.

Do not use Baileys versions 7.1.1 through 7.2.1 because the upstream project warns of a critical vulnerability. Do not use floating `latest`, semver ranges, GitHub edge builds, or an unreviewed transitive dependency update.

## Why this combination

Baileys requires Node.js 20 or newer. The approved mobile runtime line is Node.js 24 LTS, rebased onto the official Node.js `v24.22.1` security release, and therefore satisfies the major-version requirement in principle. The mobile release itself remains marked prerelease. This is not proof that the native Android runtime can load every Baileys dependency: the Baileys core includes Rust/WASM components, so an actual Android arm64 runtime smoke test is mandatory.

## Runtime artifact policy

Before adding any runtime binary to the APK:

1. Download only the pinned full Android archive from the upstream GitHub release.
2. Retrieve and verify the archive against the upstream `SHA256SUMS` file and the expected SHA-256 recorded above.
3. Record the exact asset URL, archive SHA-256, extracted library SHA-256, release tag and source commit in the build manifest.
4. Reject missing checksum, mismatch, unexpected ABI, missing headers, or unrecognized archive layout.
5. Keep binary artifacts out of source control. Fetch the pinned and verified artifact in a dedicated build step or store it in an approved immutable artifact location.
6. Initially validate `arm64-v8a`, matching the primary Android test device. Do not claim `armeabi-v7a` or `x86_64` support until each ABI is packaged and tested.

The runtime is prerelease. It must be treated as experimental even if upstream labels the Node.js line LTS.

## Embedding constraints from upstream documentation

- The upstream project describes Node as an embeddable native library (`libnode.so` plus headers), with Android ABIs arm64-v8a, armeabi-v7a and x86_64, and 16 KB page-size support.
- Node must be started in-process through the native embedding API; it is not a shell command and the app must not spawn a child Node executable.
- Only one Node instance per Android app process is supported. The service/controller must own a single runtime lifecycle; restarting Node inside the same process is not supported as a normal recovery path.
- Node's C++ embedder API is not covered by normal Node.js semver stability guarantees; major Node upgrades may break the JNI bridge. Keep the native bridge isolated and pin it to the exact runtime headers.
- Before startup, set `TMPDIR` to `getCacheDir()`, set `HOME` to a private writable app directory, set working directory to an app-private path, and keep device-bound auth state under `getNoBackupFilesDir()`. Never place auth state in auto-backed-up `getFilesDir()`.
- Keep V8 heap bounded with `NODE_OPTIONS=--max-old-space-size-percentage=...`; tune only after memory profiling on the target phone. Set `NODE_COMPILE_CACHE` only inside cache storage.
- Baileys v7 is ESM-only. Package its ESM dependency graph using a reproducible bundle or explicit ESM loader strategy; do not assume CommonJS `require()` will work.
- Validate Baileys Rust/WASM loading on the exact Android runtime build. A Node version check alone is insufficient.

## Proposed architecture

- Android Admin owns the UI and starts/stops a dedicated foreground service only after explicit admin action.
- The service hosts the embedded Node runtime in-process through a native/JNI bridge using the pinned Node 24 embedding API; do not shell out to Termux. The blocking Node event loop must run on a dedicated thread, never the Android main thread.
- The Node process runs a separately packaged, portable JavaScript core. The same core should be runnable in Termux/PC with a supported Node.js version.
- The Android adapter supplies private app storage, lifecycle callbacks, notification status and a narrowly scoped local IPC channel.
- Never bind a control/status HTTP server to `0.0.0.0`. If a loopback bridge is used, require a per-process random capability token, bind only to `127.0.0.1`, and reject requests without the token. Prefer direct JNI callbacks where practical.
- Treat native Node fatal exit as an app-process risk: isolate lifecycle and report a terminal state; do not attempt an in-process Node restart.
- Store WhatsApp session material under app-private storage, encrypted with a key protected by Android Keystore. Never include session files in backup, logs, crash reports or exported diagnostics.
- The existing WhatsApp OTP provider remains independent. No shared repository, endpoint, DTO, configuration, credentials, failover state or verification flow.
- Do not send messages in the initial runtime spike. First prove boot, module loading, QR event delivery, pairing, disconnect detection and reconnect. OTP sending requires a separate reviewed implementation with idempotency and rate limiting.

## Required spike tests

1. Independently verify runtime archive checksum and inspect packaged ABIs.
2. Verify the native bridge uses the matching `node.h`/V8 headers and exactly one runtime instance; exercise controlled shutdown and fatal-error handling.
3. Boot embedded Node in the Admin process on a physical Android arm64 device.
4. Verify exact `process.version` and the mobile build identifier.
5. Load the exact pinned Baileys package and all transitive native/WASM dependencies.
6. Generate and render a real QR pairing payload without logging credentials or QR contents.
7. Pair a dedicated test WhatsApp account and confirm a real authenticated connection.
8. Stop/restart the service, test network loss and reconnect backoff.
9. Confirm force-stop/offline conditions are reported as offline, never as connected.
10. Confirm no public/LAN listening socket exists.
11. Confirm existing OTP screens, provider configuration and send/verify behavior are unchanged.
12. Measure APK size, RAM, CPU, battery and background behavior on the Oppo Reno 5 / Android 13 before considering wider rollout.

## Explicit non-goals

- No transaction bot, catalog, balance query or transaction lookup.
- No member login or WhatsApp-based authentication.
- No change to Fonnte or HTTP fallback.
- No automatic failover or duplicate sending.
- No production activation, Worker/API/D1 change, APK Member change, merge or APK build as part of this spike.

## Acceptance gate

The spike remains experimental until all required tests pass on physical hardware, security review is complete, dependency advisories are rechecked, and the user separately authorizes any merge, APK build or production activation.
