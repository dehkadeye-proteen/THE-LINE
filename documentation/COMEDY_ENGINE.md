# THE LINE | Comedy Engine Design v1.0

Status: Approved design direction; implementation not yet complete.
Target: Android-first, fully offline, Java + libGDX + Box2D.
Scope: Character comedy, physical reactions, player-created comedy, and small emergent moments.

## 1. Design promise

Comedy is a gameplay system, not a layer of random jokes. THE LINE should feel like a living hand-drawn cartoon: readable, physical, warm, surprising, and never cruel. The boy and each animal have recognizable comic personalities. Humor must support friendship, curiosity, and player agency.

The visual language remains original minimalist line art. Do not copy protected characters, animation sequences, sound signatures, or assets from existing cartoons.

## 2. Three comedy layers

### A. Authored Comedy
Hand-authored, story-critical beats with exact timing and staging:
- A planned slip, failed imitation, surprised pause, reunion, or friendship gag.
- Used at key story moments and tutorial beats.
- Must never obscure the objective or make a required interaction ambiguous.
- Can be replayed consistently and tested deterministically.

### B. Reactive Comedy
Contextual reactions to player and world events:
- A crooked bridge flexes; the boy pauses, tests it with one foot, then proceeds cautiously.
- A drawn spring launches the boy into a harmless exaggerated bounce.
- A rope can snag a foot or curl around an object when the geometry permits.
- Characters react to near misses, falls, successful rescues, unexpected shapes, and each other's actions.
- Reactions are selected from authored animation/action clips, not generated as arbitrary physics changes.

### C. Emergent Comedy
Low-frequency, optional idle interactions:
- The boy doodles with his foot, looks toward the player, or imitates a nearby animal.
- The dog briefly chases its tail or fetches the wrong object.
- The cat investigates an object and pretends nothing happened.
- Small background creatures may appear in designated safe areas.
- These moments must not interrupt drawing, puzzle execution, critical animation, or accessibility cues.

## 3. Runtime architecture

Comedy Engine is a coordinator inside LINE MIND, not a separate heavyweight AI model and not a replacement for gameplay state logic.

Suggested components:
- `ComedyEventBus`: publishes normalized events from input, physics, stage logic, and character controllers.
- `ComedyContext`: read-only snapshot of current stage, character state, player activity, recent gags, and safety constraints.
- `ComedyDirector`: chooses whether a comedy beat is appropriate and selects a candidate.
- `ComedyRuleSet`: authored rules and eligibility conditions.
- `ComedyBeat`: data record describing trigger, actor, animation cue, optional sound/haptic cue, priority, cooldown, and interruption policy.
- `ComedyMemory`: bounded recent-history store used to prevent repetition.
- `ComedyFeedback`: routes selected cues to animation, audio, and optional haptics.
- `CharacterPersonalityProfile`: per-character traits, preferred reactions, movement style, and reaction weights.

The engine communicates through events and commands. It must not directly mutate Box2D bodies during the physics step. Any physical response must be requested through the existing physics-safe command queue and remain within authored safety limits.

## 4. Event vocabulary

Initial event families:
- Player: `DRAW_STARTED`, `DRAW_COMPLETED`, `DRAW_REJECTED`, `ERASED`, `RETRY`, `IDLE`.
- Physics: `LANDED`, `SLIPPED`, `BOUNCED`, `NEAR_MISS`, `OBJECT_FLEXED`, `FELL`, `RECOVERED`.
- Character: `IMITATION_ATTEMPT`, `IMITATION_FAILED`, `LOOK_AT_PARTNER`, `FRIEND_RESCUED`, `PLAY_STARTED`, `PLAY_ENDED`.
- Stage: `OBJECTIVE_REVEALED`, `CHECKPOINT_REACHED`, `STAGE_COMPLETED`, `STAGE_FAILED`.

Events should carry compact typed data (actor, target, position, intensity, stage time, and source). Avoid stringly-typed gameplay state where practical.

## 5. Selection logic

Use deterministic, lightweight rule evaluation plus Utility AI scoring:
1. Reject candidates that violate hard safety or stage constraints.
2. Reject candidates whose actor is busy, airborne in a critical sequence, interacting with UI, or required for puzzle completion.
3. Reject recently used beats and beats on cooldown.
4. Score eligible beats using context fit, personality fit, novelty, and authored priority.
5. Apply a small seeded variation only among similarly scored candidates.
6. Trigger at most one foreground comedy beat at a time.

Suggested initial tuning (to be playtested):
- Foreground comedy cooldown: 4–8 seconds.
- Ambient gag cooldown per character: 18–35 seconds.
- Never repeat the same gag twice in immediate succession.
- During active drawing, foreground comedy is suppressed.
- After repeated failure, prefer supportive encouragement or a helpful reaction over another joke.
- Critical story beats always outrank optional gags.

All timing and weights must be data-driven and adjustable without changing core gameplay code.

## 6. Character personality starting points

### The Boy
Curious, expressive through posture, impulsive, affectionate, easily distracted, and determined. His comedy comes from overconfidence, imitation, awkward recovery, and sincere attempts to help. Never portray him as stupid or helpless.

### Dog
Energetic, affectionate, scent-led, distractible, and eager to play. Tail, ears, body lean, and movement rhythm communicate emotion.

### Cat
Independent, observant, precise, proud, and secretly affectionate. Use pauses, controlled movement, and understated reactions.

### Frog
Elastic, enthusiastic, and poor at judging jump distance. Comedy comes from timing, overshooting, and recovery.

### Bird
Quick, curious, and easily distracted by small objects. Keep flight/glide readable and physically bounded.

### Turtle
Patient, steady, and quietly stubborn. Contrast its pace with the boy's impatience without making the turtle a nuisance.

Profiles are starting data, not rigid stereotypes. Each character needs variation and moments of kindness.

## 7. Physical comedy and player-created drawings

- Reactions may change pose, animation, sound, and non-critical decorative motion.
- Gameplay-affecting forces, impulses, and collisions remain owned by stage/physics rules.
- A comedy reaction must never secretly invalidate a valid player drawing or sabotage a nearly completed solution.
- Strange drawings should be handled gracefully: classify shape, apply physics limits, and offer playful visual reactions where appropriate.
- Invalid drawings should receive clear, gentle feedback rather than ridicule.
- Any gag involving a fall must include a quick, understandable recovery path unless falling is the authored stage challenge.

## 8. Animation and audio direction

Animation:
- Use anticipation, pause, overshoot, squash/stretch, recoil, follow-through, and settle.
- Keep the hand-drawn line weight and silhouette readable.
- Build reusable short clips from a character rig; avoid one-off animation code inside stage logic.
- Facial detail is not required; posture, head angle, hair bounce, tail, limbs, and timing carry expression.

Audio:
- Short original Foley and vocal-like nonverbal cues.
- Pencil-on-paper, soft impacts, spring twangs, paw steps, tiny surprise cues, and warm friendship motifs.
- No long voice dialogue required.
- Every sound and haptic cue must be independently configurable and disableable.
- Core information must never be conveyed by sound alone.

## 9. Offline, performance, and privacy

- No network, remote model, analytics, microphone, camera, or location access is needed.
- Use local authored data and compact event records.
- Bound event queues, recent-history memory, and active animation count.
- Use seeded randomness for reproducible bug reports and tests.
- Avoid per-frame object allocation in hot paths.
- Optional haptics go through LINE SENSE and must degrade gracefully when unavailable.

## 10. Accessibility and player comfort

- No flashing, startling high-volume audio, or rapid screen shake as a comedy requirement.
- Provide independent settings for sound and haptics.
- Do not punish slow play, repeated attempts, or unusual drawing styles.
- Never block controls or hide the puzzle during an optional gag.
- Offer reduced-motion behavior by shortening or disabling exaggerated secondary motion.

## 11. Initial implementation sequence

1. Define event types, immutable context snapshots, beat data, and bounded comedy memory.
2. Add a deterministic rule-based ComedyDirector with no animation dependencies.
3. Connect existing movement and reunion events to authored beats.
4. Add one reactive drawing gag and one gentle recovery gag.
5. Add dog personality profile and a small set of idle behaviors.
6. Add audio hooks only after animation cues are stable.
7. Add cat/frog/bird/turtle profiles as their adventures are authored.

Do not implement dozens of random gags before the first playable stage is stable.

## 12. Acceptance criteria

- The game remains fully playable with Comedy Engine disabled.
- No comedy beat fires during active drawing or a critical puzzle action.
- Optional beats never change the central puzzle solution or remove player control.
- The same seed and event sequence produce the same selection.
- Cooldowns prevent immediate repetition.
- After repeated failures, supportive reactions take priority.
- Event queues and history remain bounded during a long session.
- Missing audio/haptic capabilities cause no crash.
- All core gameplay works offline with permissions denied.
- Each implemented gag can be triggered in a deterministic test scene.

## 13. First playable comedy set

For the first dog adventure, prioritize a small, polished set:
1. The boy hears a sound, freezes, then slowly turns his whole body toward it.
2. He tries to imitate the dog's run and briefly over-rotates.
3. The dog chases its tail once in a safe idle window.
4. A player-drawn bridge flexes visually; the boy tests it with one foot.
5. A harmless slip ends in a quick, dignified recovery.
6. At reunion, the boy and dog mirror each other's head tilt before celebrating.

This set is a design target. It is not a claim that the animations or runtime system are already implemented.
