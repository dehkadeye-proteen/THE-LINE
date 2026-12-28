# Vertical Slice 0.1: Drawn Bridge

## Implemented source
- Android landscape launcher with no network or sensor permissions.
- Java 17, libGDX 1.13.1 and Box2D physics module.
- Paper-like background and minimalist line-art placeholder character.
- Touch drag captures a stroke; release creates static Box2D collision segments.
- Drawn bridges remain visible after the finger is released.
- On-screen RESET and CLEAR controls work by touch.
- Keyboard shortcuts R and C remain available for desktop testing.
- GitHub Actions workflow attempts a debug APK build and uploads the APK as a short-lived artifact.

## Prototype limits
- This is a mechanics test, not the finished curly-haired protagonist or the Dog adventure.
- Drawing currently has no undo, smoothing, self-intersection validation, or stroke limits.
- The player body is a physics placeholder with simple line-art limbs.
- No successful APK build or physical-device test has been confirmed yet.

## Acceptance checks
1. GitHub Actions completes `:android:assembleDebug`.
2. Install on an Android device and verify landscape launch.
3. Draw a line and verify that it remains visible and physically supports the player.
4. Verify RESET and CLEAR touch controls.
5. Check at least 60 seconds of play for crashes and frame-time spikes.
