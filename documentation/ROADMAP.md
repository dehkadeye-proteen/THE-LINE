# THE LINE | Roadmap

## Phase 0: Foundation
- [x] Establish project concept and core principles.
- [x] Record initial art direction and architecture.
- [ ] Confirm Android build toolchain and minimum supported Android version.
- [ ] Create a reproducible starter project.
- [ ] Add automated build and smoke-test instructions.

## Phase 1: Playable vertical slice
- [ ] Render the original line-art boy and a simple scene.
- [ ] Implement touch movement and drawing.
- [ ] Convert a drawn bridge into a Box2D body.
- [ ] Implement basic dog movement and reactions.
- [ ] Implement Comedy Engine event model and deterministic director.
- [ ] Add first authored, reactive, and ambient comedy beats from the comedy specification.
- [ ] Complete one end-to-end stage offline.
- [ ] Verify on a physical Android device.

## Phase 2: First adventure
- [ ] Author all ten dog-adventure stages.
- [ ] Add success/failure states and restart behavior.
- [ ] Add local progression and save migration.
- [ ] Add sound and optional haptic feedback.
- [ ] Playtest difficulty and touch accuracy.

## Phase 3: Production foundation
- [ ] Create reusable adventure and stage data formats.
- [ ] Add authoring validation tools.
- [ ] Define performance budgets for low- and mid-range devices.
- [ ] Add regression tests for physics and saves.

## Phase 4: Content expansion
- [ ] Build further distinct animal adventures.
- [ ] Maintain unique mechanics and authored stage variety.
- [ ] Track content completeness and quality, not only stage count.
- [ ] [x] Approve the five-adventure **The Crowded City** collection concept (50 proposed stages); see `CITY_CROWDS_ADVENTURES.md`.
- [x] Add and locally verify a standalone deterministic metro crowd-flow prototype (integration and rendering remain pending).
- [ ] Prototype crowd-flow readability in the integrated Android scene after the build pipeline is reliable.
- [ ] Develop the metro, bus, clean-air, accessible-sidewalk, and last-tree adventures as separate mechanics-led chapters.

## Release gate

No public release until offline behavior, privacy/permission handling, save integrity, performance, accessibility basics, and device compatibility have been tested.
