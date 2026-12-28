# THE LINE — Visual Failure Audit 0.1

**Date:** 2026-12-28  
**Branch:** `line-engine-lab`  
**Inspected build:** workflow run #19, commit `7c20980f6fc1ce2c1964518a757fe8e281631e63`  
**Decision:** Stop adding gameplay features until the visual foundation is replaced.

## Executive finding

The unacceptable result is not primarily an Android build or native-library packaging failure. The inspected APK builds successfully, the engine unit tests pass, and CI verifies the ARM native libraries. The visual failure is explained by the current scene implementation itself: it is a primitive rendering test presented as if it were a game scene.

The code does not yet contain a real art/animation pipeline, a designed environment, or a character rig. It draws a few geometric primitives directly in the game loop.

## Confirmed causes in the current implementation

### 1. No authored visual assets or scene composition
- The repository contains no character sheets, environment illustrations, sprite atlases, vector assets, or animation assets for this slice.
- The background is a single near-white clear color.
- There is no foreground/midground/background composition, atmospheric depth, deliberate negative-space design, or environmental storytelling.
- The ground is two thin horizontal lines. The gap is empty space, not a designed obstacle.

### 2. Character scale and acting are inadequate
- The boy is drawn from a handful of circles and straight line segments.
- The dog is also drawn from circles and straight segments.
- There is no skeletal/procedural rig, authored pose library, walk cycle, anticipation, foot placement, follow-through, or expressive balance animation.
- The physics body is a single circle and is not a coherent character collision rig.
- The character's visual parts are not driven by a rig attached to the physical body. Movement therefore cannot produce convincing weight shifts or limb reactions.
- The boy and dog are too small relative to the composition to carry the scene.

### 3. Drawing is not yet a designed line-art system
- ShapeRenderer's basic line primitives are used directly.
- There is no stable organic stroke renderer with controlled width, joins, caps, taper, smoothing, or hand-authored character.
- The preview stroke and committed stroke are not a complete visual/material system.
- Each drawn segment becomes a separate thin box fixture. There is no material behavior, bending, rope/bridge model, or controlled bridge deformation.

### 4. UI is visually disconnected from the world
- Four large solid black rectangles are used as controls.
- English labels and instructions are drawn directly with the default BitmapFont.
- The controls have no visual language, touch feedback, safe-area adaptation, or integration with the scene.
- The interface competes with the scene instead of disappearing into the experience.

### 5. Camera and layout are not validated against the device
- A fixed 16:9 world is placed in an ExtendViewport without a composition pass for the A54's taller display.
- There is no device screenshot test or automated visual regression baseline.
- Scene elements are positioned with hard-coded world coordinates.
- No proof exists that the intended focal hierarchy survives the actual device aspect ratio and UI insets.

## Important implementation gaps

- `CharacterBalanceModel` exists as a unit-tested data model but is not connected to the rendered character.
- `LineStroke` exists as geometry processing but is not connected to the active gameplay renderer/physics path.
- `FixedStepClock` exists but the current game loop still uses a capped variable delta and a fixed Box2D step call.
- There is no dog AI, no character-to-dog interaction, and no authored reunion animation.
- The current success trigger is a hard-coded horizontal coordinate, not a designed encounter.

## Corrective decision

Do not polish the current primitive scene by merely enlarging the circles, thickening lines, or adding decorative shapes. That would preserve the wrong foundation.

Replace the presentation layer in this order:

1. **Composition and camera:** establish a device-tested scene frame, safe areas, focal hierarchy, and character scale before drawing detail.
2. **Character design:** create original, consistent boy and dog model sheets with the approved blank-face/tiny-eyes rule; build a small pose set before implementing movement.
3. **Stroke renderer:** implement a single controlled stroke pipeline for character contours, environment, and player-drawn objects, with stable width, joins, caps, taper, and smoothing.
4. **Environment art:** create a deliberately sparse but authored environment with clear near/far layers and a readable gap.
5. **Character acting:** connect visual rig and collision body; implement idle, notice, approach, test, balance, stumble, recover, and reunion poses.
6. **Bridge interaction:** make one drawn line visibly continuous with its physical representation and give it a tested, readable response.
7. **UI:** replace black rectangles and debug-style labels with restrained in-world controls and localized copy.
8. **Device proof:** capture A54 screenshots/video and measure frame pacing before judging acceptance.

## Acceptance gate for the next build

The next APK must not be sent for user approval merely because it installs or runs.

It must show:
- a readable and distinctive boy and dog at phone size;
- a composed environment rather than a blank field;
- intentional visual hierarchy and consistent stroke treatment;
- a clear, expressive character action;
- a player-drawn bridge that looks and behaves as one object;
- touch controls that do not dominate the composition;
- stable rendering on the actual A54 screen.

A build that fails any of these visual checks remains an internal experiment.

## Current CI evidence

For commit `7c20980f6fc1ce2c1964518a757fe8e281631e63`, workflow run #19 completed successfully. The core unit tests, Android debug assembly, native-library packaging verification, and artifact upload all passed. This confirms build/package health only; it does not certify visual quality or on-device gameplay.

Artifact: `the-line-engine-lab-debug-apk` (3,370,140 bytes; expires 2026-12-31).

## Final principle

**The next milestone is not another feature. It is the first scene that looks and feels unmistakably like THE LINE.**
