# THE LINE — Unity Vertical Slice

## Status
Experimental branch: `unity-vertical-slice`.
This is an isolated Unity evaluation. It does not replace or merge the existing `line-engine-lab` work.
Target: Android, fully offline, validated on Samsung Galaxy A54.

## Decision rule
Unity is a candidate, not a commitment. Keep it only if the vertical slice proves better artistic control, animation quality, drawing/physics interaction, Android performance, and iteration speed than the alternatives.

## Artistic north star
The classic La Linea cartoon is the quality reference and starting point, never a ceiling. THE LINE must have its own original character designs, environments, timing, visual language, and storytelling. Do not copy protected character designs, exact shots, or animation sequences. Study broad principles: expressive silhouette, economical linework, clear poses, anticipation, timing, squash/stretch, physical comedy, and interaction between character and drawn world.

## Vertical slice: The Missing Bridge
1. A distinctively designed curly-haired boy enters a fully composed environment.
2. A dog is visible across a ravine.
3. The boy notices the dog and approaches the gap.
4. The player draws a bridge stroke.
5. The stroke has a visible hand-drawn identity and a physical representation.
6. The boy tests the bridge, balances, stumbles/recoveries, then crosses.
7. The dog reacts and the two meet in a short characterful ending.

The scene must feel like a small finished piece of THE LINE, not a programmer-art demo.

## Proposed Unity stack to validate
- Current supported Unity 6 LTS editor available to the project.
- 2D Renderer / URP only if it materially improves the target look; avoid unnecessary rendering complexity.
- Unity 2D Animation / rigging or authored frame animation, chosen per character after visual tests.
- Input System for touch drawing.
- Physics2D for world interaction.
- A custom stroke pipeline for sampling, smoothing, simplification, visual mesh generation, and collision/bridge construction.
- Addressables only if later proven necessary; the first slice should load locally and work offline.
- Android build configured for the A54 after editor version and SDK compatibility are confirmed.

## Art pipeline
The design pipeline is separate from runtime gameplay:
1. Define character model sheets: front/side/three-quarter, silhouette, proportions, line weight, palette.
2. Define pose sheets and timing charts for idle, walk, notice, approach, test, balance, stumble, recover, cross, and reunion.
3. Produce and review environment concept and final layered assets.
4. Import authored assets into Unity without degrading line quality.
5. Keep animation state and physics state synchronized.

Procedural geometry is permitted for physical strokes and technical debug views. It is not a substitute for final character or environment art.

## Acceptance gates
### Art
- Character is recognizable and expressive in silhouette.
- No placeholder circles, primitive stick figures, or generic UI in the final slice.
- Motion has authored timing, anticipation, weight, balance, and recovery.
- Environment has deliberate composition, depth, texture, and visual hierarchy.
- The result is judged against the classic reference and must aim beyond it in interactivity and expressive range.

### Interaction and physics
- Touch drawing is responsive and stable.
- Stroke smoothing does not erase the player's intent.
- The bridge collision follows the drawn path closely enough to feel fair.
- Character feet, balance pose, and movement respond coherently to the bridge.
- Reset and retry are reliable.

### Android
- Offline operation; no network dependency at runtime.
- Stable on Samsung Galaxy A54.
- Target 60 FPS where practical; frame pacing and thermal behavior must be measured, not assumed.
- No crashes, stuck input, runaway physics, or excessive allocations during drawing.
- Record APK size, memory, frame-time observations, and device test evidence.

## Build and evaluation sequence
1. Confirm editor version, package versions, Android modules, and license requirements.
2. Create the minimal Unity project and a reproducible Android build path.
3. Build an art-only character/environment review before implementing the full mechanics.
4. Implement stroke rendering and bridge collision as an isolated test.
5. Integrate character animation and balance.
6. Complete the Missing Bridge slice and test on A54.
7. Compare measured results with the acceptance gates and, if useful, against Godot/Defold.

## Explicit non-goals
- No 1000-level production before the slice passes.
- No general-purpose engine from scratch.
- No merge into `main` without explicit approval.
- No paid assets, subscriptions, or services without explicit approval.
- No claim of successful Android/device testing until an APK has actually been installed and tested on the target device.
