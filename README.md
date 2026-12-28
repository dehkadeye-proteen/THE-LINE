# THE LINE

**An offline-first, touch-drawn, physics-driven adventure game.**

THE LINE follows a curious curly-haired boy who makes a new friend in every adventure. He tries to imitate each friend's way of moving and playing, often with funny consequences. The player draws simple lines that become physical objects and help the pair explore the world.

## Project status

**Stage:** concept and architecture foundation  
**Target:** Android first  
**Connectivity:** fully playable offline  
**Planned scope:** 100 adventures × 10 stages = 1,000 stages

This repository is the source of truth for design decisions, architecture, implementation, tests, and release notes. A design document or roadmap entry is not evidence that a feature has already been implemented or tested.

## Product principles

- Offline by default: no account, server, or network dependency during play.
- A distinctive minimalist hand-drawn line-art identity.
- Simple touch controls and readable physical interactions.
- Each adventure introduces a distinct friend, movement style, and mechanic.
- Player creativity matters: drawn lines become useful physical objects.
- Local behavioral intelligence enriches reactions but never takes control away from the player.
- Device sensors are optional enhancements; the game remains complete without them or their permissions.

## Planned technology

The current implementation direction is **Java + libGDX + Android SDK + Box2D**. This is a working technical choice to validate with a small playable vertical slice, not a claim that the engine or APK has already been built.

## Repository map

- `android/` Android application and platform integration
- `core/` shared game loop, scenes, input, and gameplay orchestration
- `physics/` drawing geometry, validation, and Box2D integration
- `line-mind/` local behavior system (Behavior Trees + Utility AI)
- `assets/` original art, animation, audio, and UI assets
- `story/` adventures, stages, characters, and progression data
- `documentation/` design, architecture, art direction, and decisions

## First vertical slice

The first prototype adventure is **The Dog**. It will validate movement, touch-drawn geometry, physics, character reactions, and the complete offline gameplay loop before the project scales to more adventures.

## Development

The project is being developed incrementally. Every milestone should identify what is designed, implemented, and verified separately. Do not describe a feature as complete until it has been built and tested on a real or emulated Android target.

## License and assets

No open-source license or third-party asset license is granted by this repository at this stage. Original project assets and branding must remain distinct; the visual direction may draw on the broad tradition of minimalist line animation, but must not copy protected characters or artwork.
