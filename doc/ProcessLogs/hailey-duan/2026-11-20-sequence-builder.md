# Sequence builder for macros

Student: Hailey Duan
Started: 2026-11-20
Branch: hailey/sequence-builder (made from hailey/billy-robot-builder, because it uses the
`rapidFireShots` setting from there)
Assistant: Claude Code (Opus 5.5)

## Goal
Build a timed macro like `BillyRapidFire` as a list of steps that reads top to bottom,
instead of hand-chaining `IState` methods (`startShooter` → `fire` → `retract` →
`stopShooter`). This is the advanced "grow RobotBuilder" project in `Robot.java`.

## What I asked for
My requests to Claude, copied word for word, in order. Include follow-ups and corrections.

> ok i'll do that later, what other builders on to do list?

> yes i can do that

> yes we can continue

> bruh we can start coding now he approves anything

> yes, i commiteed, make branch and get step 1

> i will do this next time

### 2026-11-30

> what other builders to do

> can you lease do both

> ok can you check if it's good now

> keep going on sequencebuilder step1

> help/hint with piece 2, help with piece3

> please check i'm still kinda confused

> check and help again

> can you fix them

> next

> how many steps are there

> help and check

> check and help

> check and help

## Plan
Numbered steps, written down before any code changed.

1. Create `SequenceBuilder`. `new SequenceBuilder(machine)` takes the `StateMachine` it
   belongs to. `.doAndWait(action, millis)` adds a step to a list, and `build()` chains
   the steps from last to first with the machine's existing `doAndWait`, returning the
   first `IState`: `AutonStrategies/SequenceBuilder.java`
2. Rewrite `BillyRapidFire` to use it. `reset(n)` builds spin up → n × (push, retract) →
   stop, with a `for` loop, and each step reports its status when it starts:
   `AutonStrategies/BillyRapidFire.java`
3. Test on Billy, answer the "In my own words" questions, then open a pull request (after
   hailey/imu-builder and hailey/billy-robot-builder have merged).

## What changed
One line per change: file, what changed, why.

- 2026-11-30: The step 1 skeleton (9f3b1cc) had been committed onto hailey/billy-robot-builder
  by mistake. Claude moved this branch to that commit and reverted it on
  billy-robot-builder (98f269f), at Hailey's request.
- Step 1 (2026-11-30): `AutonStrategies/SequenceBuilder.java`. `.doAndWait(action, millis)`
  only records the step in two lists (`actions`, `waits`). `build()` walks the lists from
  the last step to the first, calling `machine.doAndWait(action, wait, next)`, because each
  state has to be given the state that comes after it. It returns the first step. Hailey
  wrote it in pieces with hints; at first she copied StateMachine's timer code into the
  builder's `doAndWait`, which was taken back out because the waiting is StateMachine's job.
- 2026-11-30: Claude removed trailing spaces in `SequenceBuilder.java` and fixed a capital
  B in its Javadoc, at Hailey's request ("can you fix them").
- Step 2 (2026-11-30): `AutonStrategies/BillyRapidFire.java`. `reset(ballCount)` now builds
  the whole macro with `SequenceBuilder`: spin up (0.6, 2200 ms), then a `for` loop of push
  (1000 ms) and retract (1000 ms) once per ball, then stop (0 ms). Each step calls
  `reportStatus(...)` when it starts, with the same status names as before. The old
  `startShooter`/`fire`/`retract`/`stopShooter` methods are removed. Hailey filled in the
  spin-up step; Claude gave her the finished `reset()` after the stop step ended up nested
  inside the fire step, and she was asked to explain it back.

## Decisions
- `SequenceBuilder` goes in `AutonStrategies/`, the same package as `StateMachine`.
  `doAndWait` is `protected`, and Java lets classes in the same package call protected
  methods. So the builder can reuse `doAndWait` (and its timer) without changing the
  `StateMachine` base class, which AGENTS.md says needs a mentor's approval.
- Repeats use a plain `for` loop in the macro instead of a `.repeat(...)` method, which keeps
  the builder small. `.repeat(...)` could be a later stretch.

## Deviations and approvals
- AGENTS.md says to ask a mentor before adding a new design pattern or framework, and to
  record the approval here. Hailey started before asking Mr. Cox. Her reason: "he approves
  anything." Not approved yet; Mr. Cox should confirm on the pull request.

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

- Step 1: compiled only (passed 2026-11-30). Nothing uses the builder until step 2.
- Step 2 (commit 5d293e7): compiled only (passed 2026-11-30). Not yet run on Billy. To test: gamepad2 a shoots
  3 balls with the same timing as before, and the Driver Station shows each status as its
  step starts. b still cancels mid-sequence (flywheel stops, pusher retracts). With
  `.rapidFireShots(1)`, it shoots one.

## In my own words
Written by me, not by Claude.

Claude's questions (2026-11-30):
1. `SequenceBuilder.build()` walks the steps from last to first. Why can't it go first to
   last?
2. Why does the stop step in `BillyRapidFire.reset()` wait 0 ms?
3. With `ballCount = 0`, how many balls does rapid fire shoot now, and how many did the old
   code shoot? Why are they different?

My answers:

## Still unknown
- For a mentor: these docs still quote BillyRapidFire's old `startShooter()`/`fire()`/
  `retract()`/`stopShooter()` chain, which is now built with SequenceBuilder in `reset()`:
  `doc/FlintLessons/05-assembly-control-strategies.md`,
  `doc/FlintLessons/09-autonomous-strategies-state-machines.md`,
  `doc/FlintLessons/Advanced/state-machines.md` (mentor-owned lessons) and Field Guide
  chapters 4 and 12. They were left alone. `doc/TelemetryContract.md` still matches,
  because the status names didn't change.
- Two quirks in today's `BillyRapidFire` that the rewrite should fix (check them on Billy):
  - `reset(0)` still shoots one ball, because `fire()` runs before `--ballCount > 0` is
    checked.
  - The whole chain of states is built at once inside `reset()`, so every
    `reportStatus(...)` line (startShooter, fire, retract, ...) is added to telemetry at
    that moment, not when each step actually runs.
- This branch includes the untested commits from hailey/imu-builder and
  hailey/billy-robot-builder.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.

- 9f3b1cc: started sequencebuilder (skeleton; first committed on the wrong branch)
- bc403c3: SequenceBuilder: doAndWait steps and build() (step 1)
- 5d293e7: BillyRapidFire uses SequenceBuilder (step 2)
