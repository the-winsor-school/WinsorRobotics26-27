# TeleOp turn signs in MecanumDrive

Student: Hailey Duan
Started: 2026-12-01
Branch: hailey/teleop-turn-signs (from master)
Assistant: Claude Code (Opus 5.5)

## Goal
Fix the TODO in `MecanumDrive.drive(Gamepad)` (around line 230): in TeleOp, turning in
place makes the wheels fight each other instead of rotating cleanly. Timmy now uses
`MecanumDrive` too (hailey/timmy-drive), so this affects both robots.

## What I asked for
My requests to Claude, copied word for word, in order. Include follow-ups and corrections.

> to-dos errors

> to-do a)

> help with questions

> lb = -1, rf = 1, rb = -1

> yes, i think lf and lb match and rf and rb match

> so q3 is they don't match?

2026-12-11:

> what else to-do

> ok

> i might need some help still

> + -, - +, - -

> The code was wrong because the auton and teleop sign should be the same sign, but they were different because of the inconsistency in the code.

> The left and right wheels should be in the same direction, and the Teleop numbers flipped the direction instead, so it wouldn't go in the desired direction for when a driver turned.

> The two left wheels don't go the same way as each other, but go the same way as teh right wheels. We found that the lb and rf wheels had diferent signs.

> The robot didn't go the desired way as the robot would be pushed in opposite directions and would then not work.

> check

> ok

> i'll test later when i have time

## Plan
Numbered steps, written down before any code changed.

1. Hailey explains the bug in her own words (recorded below under "In my own words").
2. Hailey fixes the two signs the TODO points to, and removes the TODO in the same commit:
   `RobotModel/DriveTrain/Mecanum/MecanumDrive.java`
3. Test on a robot: a pure turn (right stick only) spins in place cleanly, and forward and
   strafe are unchanged.

## What changed
One line per change: file, what changed, why.

- `MecanumDrive.java` `drive(Gamepad)`: Hailey changed `lb` to `y2 + turn` and `rf` to `y2 - turn`, so both left
  wheels share the turn sign and both right wheels get the opposite sign, the same as the autonomous `drive`.
- Same file: Hailey removed the TODO above those lines and the two `// swapped sign` comments, which
  were wrong after the fix.

## Decisions
- This is a TODO that mentors left on purpose, so Hailey explains the bug first and fixes it
  herself with hints. Claude doesn't give the answer.

## Deviations and approvals

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

- 2026-12-11: `./gradlew :TeamCode:compileDebugJavaWithJavac` passes. **Compiled only, not tested on a robot yet.**
- Still to test, on Billy and on Timmy (hailey/timmy-drive): right stick only should spin in place
  cleanly, with no shuddering. Note which way it spins for right stick → right. Also check that forward and strafe are unchanged.

## In my own words
Written by me, not by Claude.

**The bug, before fixing it:**

The two left wheels don't go the same way as each other, but go the same way as teh right wheels. We found that the lb and rf wheels had diferent signs. The robot didn't go the desired way as the robot would be pushed in opposite directions and would then not work.

(Hailey's own answers, copied from her messages on 2026-12-11. Claude asked guiding questions: Q1 plug in turn = 1 with the left stick at rest; Q2 how a tank spins; Q3 do the left wheels match, do the right wheels match; Q4 compare the TeleOp turn signs with the auton ones.)

## Still unknown
- The turn direction also depends on Eleanor's minus sign (`turn = -GetRightStickX`, from
  36e03ec) and on each robot's wheel directions. After the fix, check which way the robot
  turns on both Billy and Timmy, not just that it turns cleanly.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.
