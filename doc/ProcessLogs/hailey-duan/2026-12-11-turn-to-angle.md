# turnToAngle overshoot in MecanumDrive

Student: Hailey Duan
Started: 2026-12-11
Branch: hailey/turn-to-angle (from master at 1caba0e)
Assistant: Claude Code (Opus 5.5)

## Goal
Fix problem (2) in the TODO on `MecanumDrive.AutonomousMecanumDrive.turnToAngle` (around line 25):
`spin()` always turns at full power, but the loop only stops inside a 1-degree window, so the robot
overshoots, turns back, and never settles. Problem (1) in the same TODO (the method blocks with a
`while` loop and `TrySleep`) stays as a TODO for later.

## What I asked for
My requests to Claude, copied word for word, in order. Include follow-ups and corrections.

> ok, what's the next to-do that isn't tesing

> *testing

> ok

> ok

> can you delete the old turn-to-angle

> ok

> ok

> it checks it 0.1 second in 100 miliseconds; i don't think it comes smaller?

> i am not sure, it is smaller than one step? yes it's past the target and repeats/is tedious?

> the power never gets smaller and always uses full power, and the window is smaller than one step, and so it just goes past and repeats it really tediously.

> check, power gets less if closer to 0?

> check

> ok

> help

> erm help a little

> check a little

> still need a little help\

> check

> ok check/help

> check

> check

> the math.min?; b/c still need some work?

> 4 is bigger than 1, so gives 4; k

> it picks 1

## Plan
Numbered steps, written down before any code changed.

1. Hailey explains the overshoot bug in her own words (recorded below under "In my own words").
2. Hailey makes the turn power scale down as the robot gets close to the target angle, and widens the
   stopping window: `RobotModel/DriveTrain/Mecanum/MecanumDrive.java`
3. Hailey rewrites the TODO so it keeps only problem (1), the blocking loop, because that part
   isn't fixed yet: same file.
4. Compile.
5. Test on a robot. This needs an OpMode that calls `turnToAngle`, because nothing does yet.

## What changed
One line per change: file, what changed, why.

- `MecanumDrive.java` `spin()`: Hailey added a `double power` parameter, and all four wheels now use `dir * power`, so
  callers choose how fast to turn.
- `MecanumDrive.java` `turnToAngle()`: Hailey changed both `spin` calls to pass `Math.abs(smol) / 10`, so the power shrinks
  as the robot gets closer to the target (the same idea as `-tx / 10` in LimelightAutoTarget).
- `MecanumDrive.java` `turnToAngle()`: Hailey made the power one variable,
  `Math.max(Math.min(Math.abs(smol) / 10, 1.0), MIN_TURN_POWER)`. It is never above 1 (motor maximum), and never
  below the minimum, so the robot doesn't stall short of the target and loop forever.
- `MecanumDrive.java`: Hailey added the constant `MIN_TURN_POWER = 0.2` with a comment. 0.2 is a guess and needs
  tuning on the robot.
- `MecanumDrive.java`: Hailey widened the stopping window from 1° to 2°.
- `MecanumDrive.java`: Hailey rewrote the TODO to keep only the unfixed problem, that the method blocks, and removed
  the part about the overshoot.

## Decisions
- Fixing only problem (2) now. Hailey chose this ("ok") when Claude suggested doing the smaller
  overshoot part first and keeping the blocking part as a TODO.
- The branch was first created by mistake as `hailey/turn-to/angle` from `e14c2ae`, an old FTC SDK
  commit with none of the team's code. Claude made `hailey/turn-to-angle` from `origin/master`
  instead. The mistaken branch had no commits of its own.
- 124 untracked " 2" duplicate files (for example `BillyMA 2.java`) appeared at 4:56 pm on 2026-12-11. They are probably
  iCloud sync copies, because the repo is in `~/Documents`, and they broke the build. Claude checked that each one was an
  exact copy of a real file (`MecanumDrive 2.java` matched master's version) and deleted them, with Hailey's OK ("ok").
  Moving the repo out of iCloud-synced Documents is a question for Mr. Cox.

## Deviations and approvals

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

- 2026-12-11: the `spin(direction, power)` and `Math.abs(smol) / 10` changes compile. Compiled only.
- 2026-12-11: the final version (power limits, `MIN_TURN_POWER`, 2° window, rewritten TODO) passes
  `./gradlew :TeamCode:compileDebugJavaWithJavac`. **Compiled only, not run on a robot.** Nothing calls
  `turnToAngle` yet, so a test needs an OpMode that calls it. Check that the robot turns to the angle and stops
  without wiggling, and that `MIN_TURN_POWER` is enough to move it.

## In my own words
Written by me, not by Claude.

**The bug, before fixing it:**

the power never gets smaller and always uses full power, and the window is smaller than one step, and so it just goes past and repeats it really tediously.

(Hailey's own answer from 2026-12-11. Claude's guiding questions: Q1 how often the loop checks `smol`; Q2 whether
`spin()`'s power ever gets smaller; Q3 how far one step turns at 90°/s compared with the 1° window; Q4 what
happens when it's 5° away.)

**Questions about the fix (Claude asked, Hailey answers):**

1. The robot is 40° from the target. What power does the formula give, and which part of the line decides it?
2. Why did we keep the TODO instead of deleting it?

My answers:

the math.min?; b/c still need some work?

4 is bigger than 1, so gives 4; k

it picks 1

## Still unknown
- Nothing calls `turnToAngle` yet, so it can't be checked on the robot until there is an auton or
  test OpMode that uses it.
- `OldMecanumDrive.turnToAngle` has the same code. It isn't part of this fix.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.
