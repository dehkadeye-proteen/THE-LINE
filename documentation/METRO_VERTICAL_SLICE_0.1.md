# Metro Adventure | Vertical Slice 0.1

Status: First gameplay-system prototype and stage design. Rendering, input integration, full stage completion, Android build, and device validation remain pending.

## Stage premise

The boy arrives at a crowded metro platform and meets a small mouse who knows the station's narrow passages. A wave of commuters separates them. The boy must read the pedestrian flow, wait for a safe opening, and reach the mouse without pushing through the crowd.

## First playable stage target

- Scene: one platform, one train-door zone, one safe waiting zone, one mouse rendezvous point.
- Cast: protagonist, mouse, a small bounded set of stylized commuter silhouettes.
- Player goal: reunite with the mouse and board only when the door zone is safe.
- Primary input: touch movement and the existing draw gesture, with generous mobile touch targets.
- Fail/retry: no punishment for waiting; an unsafe timing choice returns the boy to the safe platform area.
- Completion: boy and mouse reach the marked safe waiting area together.

## Implemented code foundation

- `core/src/main/java/com/theline/core/MetroCrowdFlow.java` provides a deterministic, bounded pedestrian-flow simulation.
- The system uses fixed arrays, fixed per-agent speed variation, wraparound lanes, local spacing response, and a capped delta time.
- It has no network, Android permission, sensor, rendering, or third-party dependency.
- The simulation is intentionally simple. It is not a full crowd AI and does not model real passenger behavior.

## Local verification performed

- Compiled the class with the installed Java compiler.
- Ran a 20-second, 12-agent deterministic check.
- Confirmed positions remain finite and within the lane bounds.
- Confirmed two independent instances produce identical positions for the same update sequence.

These checks validate only the standalone Java class. They do not prove that the Android application builds or that the system is integrated into the game.

## Remaining implementation tasks

1. Add metro scene rendering in the project's line-art style.
2. Connect `MetroCrowdFlow.update` to the game loop and draw commuter silhouettes from its positions.
3. Add a mouse character with a clear rendezvous behavior.
4. Add safe-gap detection and a player-visible timing cue.
5. Connect stage completion and restart to local progression.
6. Run the Android CI build, install the APK, and test touch behavior on a physical device.

## Acceptance criteria

- Crowd motion is deterministic and bounded.
- Crowd count is capped per stage and never obscures touch controls or the player.
- The player can wait safely and identify a traversable gap.
- The mouse remains visible and the goal is understandable without long text.
- The stage works fully offline.
- The stage passes Android build and physical-device tests before being marked complete.
