# THE LINE | Technical Architecture

## Platform and runtime direction

- Android-first application.
- Java + libGDX for application/game framework.
- Box2D for 2D rigid-body simulation.
- Android SDK for lifecycle, permissions, and sensor access.
- All essential gameplay content and logic packaged locally.

This stack is a proposed implementation baseline. Validate it with a minimal Android build and device test before committing to long-term engine-specific assumptions.

## Logical modules

### Android App
Owns Android lifecycle, app configuration, platform services, and packaging.

### LINE CORE
Owns game states, scenes, input routing, progression, save/load, and orchestration.

### PHYSICS
Owns drawing capture, geometry simplification, smoothing, validation, collider generation, and safe physics-world updates.

### LINE MIND
Owns local character behavior using Behavior Trees and Utility AI. It may select reactions and actions, but must not solve the central player puzzle without permission.

### LINE SENSE
Provides optional normalized sensor events such as tilt, motion, and haptic feedback. Core gameplay must not depend on these events.

### PERMISSION CORE
Centralizes Android runtime permission requests. Request only when a user explicitly activates a feature that needs the permission. Explain the purpose before requesting it.

## Drawing-to-physics pipeline

1. Capture pointer coordinates in world space.
2. Record points while the player drags.
3. Simplify noisy points while preserving intended shape.
4. Smooth the resulting path.
5. Validate length, curvature, self-intersections, and allowed geometry.
6. Convert accepted geometry into a visual stroke and physics collider.
7. Apply object limits and safe collision filters.
8. Allow undo, erase, and redraw.
9. Update physics objects only at safe simulation boundaries.

## Offline requirements

- No network call is required for startup, gameplay, progression, or saves.
- Store progress locally with versioned save data.
- Bundle all required stage definitions, art, animation, and audio.
- Gracefully handle low storage and interrupted saves.
- No analytics or telemetry by default.

## Sensors and permissions

Potential optional inputs include accelerometer, gyroscope, and vibration/haptics. Use platform-supported APIs and capability checks. A device without a sensor, or a player who declines a permission, must still be able to play the full game.

Camera, microphone, and location are not required for the current design and must not be requested without a separately approved feature.

## Quality gates

- Stable frame pacing on target Android devices.
- Bounded drawing point count and physics body count.
- Deterministic save/load behavior.
- No crashes when sensors are unavailable.
- Offline verification with network disabled.
- Repeatable tests for geometry validation and stage completion.

## Comedy Engine

The Comedy Engine is a lightweight coordinator within LINE MIND. It consumes normalized player, physics, character, and stage events; evaluates authored comedy rules with deterministic Utility AI scoring; and emits animation/audio/optional-haptic cues. It has three layers: authored story beats, reactive player/world responses, and low-frequency emergent idle moments. It must not own puzzle completion, secretly alter critical physics, interrupt active drawing, or remove player control. The game must remain fully playable with it disabled. See `COMEDY_ENGINE.md` for the detailed v1.0 specification.


## City Crowd and Environment Systems

The Crowded City collection uses lightweight, authored environmental systems rather than a heavyweight general-purpose crowd simulator.

### CROWD FLOW
- Represents passengers and pedestrians as small groups or individual agents following authored lanes and waypoint flows.
- Uses local steering, simple separation, and bounded state machines.
- Prioritizes readability, predictable puzzle timing, and stable frame pacing over simulation realism.
- Keeps crowd entities within per-stage budgets; distant figures may use non-interactive visual loops.
- Never allows crowd behavior to obscure touch targets, the protagonist, or the player's drawn objects.

### CITY ENVIRONMENT
- Models wind, visible pollution zones, shade, water, and small green spaces with deterministic, stage-authored rules.
- Environmental systems communicate cause and effect visually.
- No live air-quality data, location access, network connection, or sensor permission is required.

### Accessibility and safety
- Transport and street puzzles reward waiting, route planning, and considerate movement.
- Do not reward pushing through passengers, entering traffic, or blocking accessible paths.
- Crowd density and motion must remain legible on small screens and adjustable through stage design.

Detailed story and stage direction: `CITY_CROWDS_ADVENTURES.md`.
