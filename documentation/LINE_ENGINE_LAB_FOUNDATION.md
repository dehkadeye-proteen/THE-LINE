# LINE ENGINE LAB — Game-Specific Engine Foundation

**Status:** Approved direction; prototype specification, not a production-engine claim.  
**Target:** THE LINE on Samsung Galaxy A54 (SM-A546E), Android, offline.  
**Working branch:** `line-engine-lab`  
**Baseline:** `main` remains untouched.

## 1. Mission

Build only the technology THE LINE needs to become the best possible version of itself. This is not a general-purpose engine and is not a platform for future unrelated games.

The game leads. The engine follows.

No subsystem is justified by technical novelty alone. Every subsystem must improve at least one measurable part of the player's experience: visual expression, animation, physical interaction, character behavior, responsiveness, reliability, or performance.

## 2. Non-negotiable product principles

1. **Character before machinery.** The protagonist's acting, timing, silhouette, balance, gaze, and reactions are central.
2. **Lines are first-class world objects.** A line can be drawing, contour, flexible material, bridge, rope, spring, hook, boundary, or narrative gesture.
3. **The world participates.** Objects and environmental elements react legibly to the protagonist and player.
4. **Physics serves comedy and readability.** Physical accuracy is useful only when it creates understandable, delightful outcomes.
5. **Hand-authored feeling.** Procedural systems must not make movement look generic or mechanically smooth.
6. **Offline by construction.** Startup, play, saves, assets, and progression require no network.
7. **A54 is the acceptance device.** Desktop previews are useful, but they do not count as device acceptance.
8. **No mass level production before the vertical slice passes.**

## 3. What we are building

A game-specific runtime composed of replaceable systems:

- **Scene Runtime:** deterministic update loop, scene lifecycle, camera, timing, pause/resume.
- **Line Renderer:** organic strokes, stable thickness, tapered ends, joins, subtle hand-drawn variation, clean layering, efficient batching.
- **Character Actor:** a small procedural rig combined with authored animation curves; body acting carries emotion, with the approved tiny-eye / otherwise-blank face design.
- **Line Interaction:** touch capture, undo/erase, stroke simplification, geometric validation, material assignment, and visual/physical identity kept synchronized.
- **Physical World:** rigid bodies plus purpose-built constraints/material behaviors where required. Physics implementation remains behind an adapter until tested.
- **World Response:** authored environmental reactions, secondary motion, particles, and readable cause/effect.
- **Character Mind:** bounded behavior selection and reactive timing; never steals the player's puzzle-solving role.
- **Audio & Haptics:** event-driven, subtle, optional where appropriate.
- **Android Shell:** lifecycle, display metrics, input, asset packaging, local saves, and performance diagnostics.

## 4. Technology policy

We are building a bespoke engine layer, not insisting on reinventing every low-level technology.

Candidate foundations may include Android's native APIs, OpenGL ES, and a proven 2D physics library. Existing libGDX/Box2D code is a reference and a source of reusable ideas, not a commitment.

Before selecting the runtime foundation, compare a minimal device prototype on:
- stroke quality and rendering control;
- character animation control;
- touch latency and coordinate precision;
- physics stability and extensibility;
- Android lifecycle reliability;
- APK native-library packaging;
- frame pacing, memory, and thermal behavior on A54.

Do not choose a foundation from popularity, familiarity, or theoretical feature lists. Choose from measured prototype results.

## 5. First vertical-slice experiment

Build one short, polished, playable scene: **The Missing Bridge**.

### Player experience
1. The protagonist enters a quiet, hand-crafted environment.
2. A small dog is visible on the other side of a gap.
3. The protagonist notices the dog and approaches the gap.
4. The player draws a line to create a bridge.
5. The line becomes a world object with visible material and believable physical behavior.
6. The protagonist tests it, reacts to its movement, crosses with expressive balance and follow-through, and meets the dog.
7. A small, characterful payoff closes the scene.

The scene must demonstrate the engine's defining qualities, not merely prove that a sprite can move or that a line can be drawn.

### Required visual and interaction proof
- Organic, high-quality line rendering at phone resolution.
- Distinctive protagonist silhouette and recognizable acting.
- Anticipation, weight shift, foot placement, follow-through, and comic recovery.
- Drawn bridge has a coherent visual and physical representation.
- Touch interaction feels immediate and forgiving.
- Dog has a readable silhouette and its own motion personality.
- Layered environment has deliberate depth and composition without burying the minimalist character.
- Sound and small effects support, never obscure, the action.

## 6. Acceptance gates

A prototype is not accepted because it builds.

### Gate A — Android reliability
- Installs, launches, backgrounds, resumes, and exits on A54 without crashing.
- All required native libraries are present in the APK for the selected ABI.
- No network permission or network dependency is required for core play.

### Gate B — Visual quality
- Character and environment are original.
- Silhouette and action remain clear on the physical phone.
- Stroke quality has no obvious jaggedness, flicker, broken joins, or inconsistent thickness.
- Animation has authored timing and personality, not just interpolation.

### Gate C — Interaction and simulation
- Drawing is stable under ordinary fast and slow finger movement.
- Invalid strokes fail gracefully.
- Bridge behavior is understandable and repeatable.
- Physics never traps the character in an unrecoverable state.

### Gate D — Performance
- Target 60 FPS on A54 under the representative scene.
- Frame-time distribution, memory, and thermal behavior are recorded during a sustained test.
- No recurring long frame stalls, runaway allocations, or progressive slowdown.
- If 60 FPS cannot be sustained, identify and measure the bottleneck before lowering the target.

### Gate E — Product judgment
The scene must feel like a small piece of a distinctive game, not a technical demo. If it is merely adequate, revise or discard the implementation before expanding content.

## 7. Build sequence

1. **Audit and isolate:** preserve the existing game; create this lab branch; identify current Android packaging/runtime risks.
2. **Device boot proof:** produce a tiny Android app that reliably opens a rendered scene on A54.
3. **Stroke proof:** implement and benchmark the organic line renderer.
4. **Character proof:** implement the protagonist's rig and one complete expressive action.
5. **Physics proof:** connect a drawn line to a stable bridge interaction.
6. **World and dog:** add environment response and the reunion beat.
7. **Polish pass:** timing, sound, particles, camera, touch feel, and performance.
8. **Acceptance review:** test on A54 and decide whether to continue, revise, or replace the foundation.

Each step must produce a runnable artifact or a measured test result. Documentation alone does not count as completion.

## 8. Explicitly out of scope

- A general-purpose editor or engine for other developers.
- Support for unrelated games or platforms.
- A 1,000-level content pipeline before the slice passes.
- Premature multiplayer, online services, analytics, monetization, or cloud features.
- Rewriting every existing subsystem merely to make the architecture look clean.

## 9. Current known risk

The previously tested APK showed a launch failure on A54. The inspected APK did not expose the expected native-library entries in its top-level ZIP listing. This is a strong packaging/runtime lead, not a proven root cause. The new lab must verify APK contents and startup behavior before attributing the failure to the game code or selecting a new foundation.

## 10. Decision rule

**The quality of THE LINE decides the technology. The technology never decides the quality ceiling of THE LINE.**

A system stays only while it demonstrably helps the game.
