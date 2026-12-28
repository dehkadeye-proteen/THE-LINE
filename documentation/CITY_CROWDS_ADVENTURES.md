# THE LINE | City Crowds Adventure Collection

Status: Approved content direction; design specification, not implemented gameplay.
Collection: **The Crowded City**
Proposed scope: 5 adventures × 10 stages = 50 stages, subject to playtesting and content review.
Platform: Android-first, fully offline.

## Narrative premise

The curly-haired boy enters a dense city hoping to make new friends. During the journey he meets small city-dwelling animals and discovers how crowding, pollution, unsafe or obstructed walking routes, and the loss of green spaces affect both people and animals.

The collection should communicate through physical comedy, environmental storytelling, and player experience. It must not become a lecture or a sequence of didactic messages. The tone remains warm, curious, humane, and playful. People in crowded environments are not villains; the city systems and awkward situations create the obstacles.

## Visual and creative constraints

- Follow `ART_DIRECTION.md`: original minimalist black line art on a sparse paper-like background.
- The protagonist retains the locked two-small-eyes, otherwise-blank face design.
- Crowds are represented with readable silhouettes, rhythmic movement, and carefully limited detail. Avoid visually noisy scenes that obscure touch interaction.
- Use original characters, compositions, animation, sound, and level layouts. Do not copy protected characters or frames from existing works.
- Comedy must never humiliate vulnerable people, mock disability, or make unsafe behavior appear desirable.
- Critical crossings and transport interactions should reward patience, awareness, and safe choices.

## Adventure 1: The Metro Has No Room

**New friend:** A small mouse who knows the station's hidden passages.

**Story:** The boy meets the mouse in a crowded station. When the mouse is separated from him by the flow of passengers, the boy must find a considerate way to reunite with the new friend.

**Core mechanics:**
- Read and anticipate moving crowd flows.
- Wait for safe gaps rather than pushing through.
- Use station geometry, benches, signs, and permitted drawn structures to create a route.
- Board and exit a train within clear timing windows.
- Keep the mouse visible and safe without controlling every passenger.

**Comedy beats:** The boy gets carried a few steps by the crowd's flow; the mouse slips through a tiny gap and waits with exaggerated impatience; the boy carefully follows the wrong queue before noticing the mouse.

## Adventure 2: The Bus That Swings

**New friend:** An energetic dog who often gets distracted and misses the correct stop.

**Story:** The boy and dog ride a busy bus. Turns and braking make the journey a balancing puzzle, and the dog repeatedly becomes fascinated by something outside.

**Core mechanics:**
- Balance using handrails and hanging straps.
- React to acceleration, turns, and braking.
- Secure or reposition loose objects.
- Identify the correct stop using visual landmarks.
- Help the dog leave safely without rushing or blocking other passengers.

**Comedy beats:** The boy and dog swing in opposite directions; the dog's ears and tail lag behind every turn; both prepare to exit one stop too early.

## Adventure 3: The City That Could Not Breathe

**New friend:** A tired little bird searching for clean air and a safe place to rest.

**Story:** The bird struggles to cross a polluted, built-up district. The boy helps it navigate air currents and find greener pockets.

**Core mechanics:**
- Read wind direction and moving air.
- Navigate around visible pollution clouds without treating pollution as a collectible.
- Use fans, vents, rooftops, and safe passages to redirect airflow.
- Plant and protect small greenery where the level allows.
- Reach a clean resting place.

**Comedy beats:** The bird's feathers briefly point in every direction; the boy's carefully drawn route gets rearranged by a gust; a leaf travels farther than either character intended.

**Environmental message:** Pollution has consequences, but solutions are shown as collective, practical improvements rather than a simplistic one-action fix.

## Adventure 4: The Sidewalk Belongs to Everyone

**New friend:** A slow-moving turtle trying to cross a busy neighborhood.

**Story:** The sidewalk is cluttered by poorly placed objects and conflicting movement. The boy helps make a safe, accessible route.

**Core mechanics:**
- Identify and move movable obstructions.
- Draw ramps and short bridges where appropriate.
- Preserve clear paths and safe crossing points.
- Coordinate different movement speeds.
- Avoid sending characters into traffic or rewarding unsafe shortcuts.

**Comedy beats:** The boy builds an elaborate ramp where a tiny detour would work; the turtle arrives calmly after the boy has exhausted himself; a misplaced sign becomes an accidental obstacle for the boy himself.

## Adventure 5: The Last Tree in the City

**New friend:** A proud, curious cat who has claimed a tiny patch of shade near the last tree.

**Story:** The boy discovers a small tree surrounded by buildings and hard surfaces. With the cat and earlier friends, he helps restore a neglected corner as a shared green space.

**Core mechanics:**
- Solve light, water, and space puzzles.
- Carry and position soil, seeds, and water.
- Create connected paths and small habitats.
- Invite earlier friends into the restored space.
- Build a tiny rooftop or courtyard garden as the collection finale.

**Comedy beats:** The cat claims every newly planted patch as a personal throne; the dog digs in the wrong place; the mouse relocates a seed; the bird gives an overconfident flying demonstration.

## Collection structure

The five adventures are connected by a simple journey through the city. Each adventure has ten stages with varied purposes:
1. Meet the new friend and establish the setting.
2. Learn the central movement or environmental mechanic.
3. Introduce a small obstacle.
4. Combine the mechanic with drawing.
5. Deliver a short authored comedy beat.
6. Add a new constraint or route choice.
7. Revisit an earlier skill in a new context.
8. Create a multi-step physical puzzle.
9. Prepare for the reunion or local resolution.
10. Finish the adventure with a memorable visual payoff and a new friendship.

This is a pacing template, not a rigid formula. Stage mechanics, layouts, and comedy must vary; do not produce ten near-identical levels per adventure.

## Cross-adventure continuity

- Friends met in earlier adventures may make brief appearances in later stages.
- The final green-space adventure brings the friends together.
- Reuse of characters must add a new action or story beat, not merely decorate the background.
- The ending celebrates friendship and a small, tangible improvement to the neighborhood. It does not claim that one garden has solved the city's structural problems.

## Offline implementation requirements

- Bundle all level data, art, animation, and audio locally.
- No network, account, remote model, or server dependency.
- Use deterministic, testable crowd and environmental behavior with strict entity limits.
- Crowd simulation must be lightweight: authored lanes and local steering take priority over expensive full-agent simulation.
- Provide clear touch targets and avoid hiding the protagonist or drawing surface behind crowd silhouettes.
- Optional sensors and haptics are not required for completion.

## Acceptance criteria

- Each adventure has a distinct friend, central mechanic, and visual identity while preserving the shared art direction.
- The player can understand the objective through visuals and interaction without long text.
- Crowds remain readable and do not overwhelm the screen or input.
- Pollution and crowding are represented thoughtfully, without demeaning people who rely on public transport or walk.
- Safe, considerate solutions are more rewarding than pushing, blocking, or unsafe shortcuts.
- The five adventures remain fully playable offline.
- The collection contributes 50 proposed stages only after each stage passes quality and playtesting gates.
