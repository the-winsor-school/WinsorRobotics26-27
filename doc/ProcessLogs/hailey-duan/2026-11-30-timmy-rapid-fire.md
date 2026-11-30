# Rapid fire for Timmy

Student: Hailey Duan
Started: 2026-11-30
Branch: hailey/timmy-rapid-fire (made from hailey/sequence-builder, with master merged in to
bring TimmyRobot)
Assistant: Claude Code (Opus 5.5)

## Goal
Give Timmy, this season's robot, a one-press rapid fire like Billy's. Today Timmy's driver
holds y for the flywheel and x for the pusher by hand. Billy and Timmy use the same kinds
of parts (`DoubleShooter`, `PusherServo`), so one shared rapid-fire class should serve both,
varied by constructor arguments (AGENTS.md rule 8) instead of a copied `TimmyRapidFire`.

## What I asked for
My requests to Claude, copied word for word, in order. Include follow-ups and corrections.

> for the billyrapidfire, we have to make it to work with this year's robot which is Timmy, and also what is the npurpose of sequence builder versus old state machine and if we add that to billyrapidfire for this year's Timmy robot what would it accomplish

> sry would billyrapidfire if we make it for timmy be a teleop if press button or not?

> can we create it but eleanor said not at least for the bots n tea party this weekend, and we can create it on another banch

> also to-do is for timmy's red and blue teleops we have to update them with the april ID tags for this year

> she deleted testinghoodangle lol, sooo what is step 0?

> she didn't push yet

> yes can we start step 1 and we can do step 0 when she pushes it, and i'll let you know

> ok see check step 0

> ok never mind back to step 1

> ok check and let's do step 1a

> checkcheck again

> check again, where change line 99 in android studio or vscode

> check again

> erm help with fields part

> check and help again

> check

> check

> check

> help with 3.

> check

> you rebuilt it

> check

> check step 1

> check, and please explain again about crash

> eleanor didn't make a strategy yet, she said she will do it later

## Plan
Numbered steps, written down before any code changed.

0. Fix the merge fallout: master's new `OpModes/TestingHoodAngle.java` still calls the old
   `new BillyRobot(hardwareMap, telemetry, TARGET_TAG_ID)`, which no longer compiles on this
   branch. Switch it to `BillyRobotBuilder`, the same as BillyTeleOpRED.
1. Turn `BillyRapidFire` into a shared `RapidFire`. Its constructor takes what it uses: the
   assembly's autonomous behaviors (for `reportStatus`), the flywheel and pusher behaviors,
   the parts it claims, the flywheel power and the number of shots. `BillyMA` builds it
   with Billy's numbers (power 0.6), so Billy behaves the same:
   `AutonStrategies/BillyRapidFire.java` → `AutonStrategies/RapidFire.java`,
   `RobotModel/Mechs/Assemblies/BillyMA.java`
2. Give `TimmyMA` macros the way `BillyMA` has them: a `MacroManager`, a `RapidFire` built
   with Timmy's numbers, `requestRapidFire()`, `cancelMacro(...)`, `macroClaims()`:
   `RobotModel/Mechs/Assemblies/TimmyMA.java`
3. Add the buttons in `TimmyRobot` (which buttons: ask Eleanor):
   `RobotModel/Robots/TimmyRobot.java`
4. Test on Timmy and tune the power and timings, then answer the "In my own words"
   questions. Pull request only after the three builder branches merge, and not before the
   Bots n Tea Party this weekend.

## What changed
One line per change: file, what changed, why.

- 2026-11-30: Claude made this branch from hailey/sequence-builder and merged origin/master
  into it (a1d7e7c), at Hailey's request. The merge had no conflicts.
- Step 0 is on hold: Eleanor deleted `TestingHoodAngle` on her computer but hasn't pushed.
  Once she does, merge master in again. Don't edit the file here, or that merge would
  conflict.
- Step 1a (f376d38 "refactor"): Android Studio's Refactor → Rename turned
  `BillyRapidFire` into `RapidFire` (the file, the class and BillyMA's use of it). Claude
  had said to also rename in comments, which was a mistake: it rewrote mentor-owned Flint
  lessons and past process logs, which describe the old name on purpose. Claude restored
  `doc/FlintLessons/` and the two earlier logs to how they were before f376d38, and fixed
  the two doc links that pointed at the old file name. The rename in
  `AbstractRobotObjectModel.md`, `ControlStrategyExpansionPlan.md`, `Migration-2026-27.md`,
  `NewRobotDesignWorkflow.md` and `TelemetryContract.md` was kept (small name fixes, which
  AGENTS.md allows). Android Studio also removed an unused `Servo` import from BillyMA.
- Step 1a, continued: `name()` returns `"RapidFire"`, which is the name shown on the Driver
  Station.
- Step 1b-i (2026-11-30): `RapidFire` no longer holds Billy's `AutonomousBillyMA`. Its
  constructor takes what it uses: `reporter` (for `reportStatus`), `flywheel`
  (`DoubleShooter`), `pusher` (`PusherServo`), `flywheelPower` and the ball count. `cancel()`
  and `reset()` use those fields, and the hard-coded 0.6 became `flywheelPower`. `BillyMA`
  passes Billy's parts and 0.6, so Billy behaves the same. `claims()` still names Billy's
  parts (that's step 1b-ii).
- While switching branches in GitHub Desktop, the RapidFire edits went into a stash and the
  BillyMA edit (made while on master) came back as a conflict. Claude recovered the RapidFire
  edits from the stash (0dfc92f), resolved BillyMA to this branch's version and re-applied
  Hailey's one changed line. No work was lost.
- Commit 80cf242 accidentally saved the OLD RapidFire body (an editor still had the old
  text open and saved it over the fixed file), while BillyMA already called the new
  constructor, so that commit doesn't compile. At Hailey's request ("you rebuilt it"),
  Claude rebuilt RapidFire from her 1b-i version (stash 0dfc92f) plus the 1b-ii lines she had
  just typed (`<P>`, the `claimedParts` field and parameter). Lesson: edit a file in only one
  editor at a time.
- Step 1b-ii (2026-11-30): `RapidFire<P>` is generic over the robot's part list. The
  constructor takes `Set<P> claimedParts`, and `claims()` returns it, so RapidFire no longer
  mentions Billy anywhere. `BillyMA` holds a `RapidFire<Part>` and passes
  `EnumSet.of(Part.PUSHER, Part.FLYWHEEL)`, the same parts as before.

## Decisions
- Eleanor (who wrote TimmyRobot/TimmyMA) said rapid fire is not for this weekend's Bots n
  Tea Party, so it lives on its own branch and won't be merged before then.
- One shared `RapidFire` instead of a copied `TimmyRapidFire`, because AGENTS.md rule 8 says
  to vary robots with constructor arguments.
- In TeleOp it's a button press: one press shoots all the balls, another button cancels,
  and the driver keeps driving. The same state machine can be a step in an autonomous
  routine later.

## Deviations and approvals
- Builds on hailey/sequence-builder, whose SequenceBuilder hasn't been approved by a mentor
  yet (see that log).
- Steps 2 and 3 change Eleanor's Timmy code. Check with her before merging.

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

- After the merge: does NOT compile until step 0 is done (TestingHoodAngle uses the old
  BillyRobot constructor).
- Step 1b-i: compiles except for the TestingHoodAngle errors (2026-11-30). Not run on Billy.
- Step 1b-ii: compiles except for the TestingHoodAngle errors (2026-11-30). Not run on Billy.
  To test on Billy: gamepad2 a still shoots 3, and b still cancels.

## In my own words
Written by me, not by Claude.

## Still unknown
- FOUND 2026-11-30 (on master, Eleanor's code): `TimmyMA.strategy` is declared but never
  set, and `TimmyMA.giveInstructions` calls `strategy.execute(...)`. `Robot.update` calls
  `giveInstructions(gamepad2)` every loop, so a Timmy TeleOp should crash with a
  NullPointerException as soon as START is pressed, unless Eleanor has an unpushed fix. Told
  Hailey to tell Eleanor before the Bots n Tea Party. Step 2 here will set a strategy like
  BillyMA's, but the fix for master should come from Eleanor.
  Update: Eleanor confirmed she hasn't written TimmyMA's strategy yet and will do it later.
  Step 2 waits for her strategy to be on master, so the two versions don't clash.
- For a mentor: the Flint lessons still say `BillyRapidFire`. They were left as they were
  because lessons are mentor-owned.
- Timmy's flywheel power for shooting (its TeleOp uses 0.45, adjustable by ±0.05) and the
  push/retract timings. These need tuning on Timmy.
- Which buttons Timmy's rapid fire and cancel should use (ask Eleanor and the drivers).
- Merging master into this branch kept Hailey's drive-only Simple Mecanum TeleOp, so the
  `SpinnyIntakeMA` that master has there is not in this branch. Check which one is wanted.
- The same TestingHoodAngle break will happen when hailey/billy-robot-builder merges into
  master. That branch needs the same fix before its pull request.
- Separate to-do (not this branch): TimmyTeleOpRed and TimmyTeleOpBlue both use
  `tagID = 20`, a placeholder. They need this season's red and blue AprilTag IDs.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.
