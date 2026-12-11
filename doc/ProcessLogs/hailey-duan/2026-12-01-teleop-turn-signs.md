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

## Plan
Numbered steps, written down before any code changed.

1. Hailey explains the bug in her own words (recorded below under "In my own words").
2. Hailey fixes the two signs the TODO points to, and removes the TODO in the same commit:
   `RobotModel/DriveTrain/Mecanum/MecanumDrive.java`
3. Test on a robot: a pure turn (right stick only) spins in place cleanly, and forward and
   strafe are unchanged.

## What changed
One line per change: file, what changed, why.

## Decisions
- This is a TODO that mentors left on purpose, so Hailey explains the bug first and fixes it
  herself with hints. Claude doesn't give the answer.

## Deviations and approvals

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

## In my own words
Written by me, not by Claude.

**The bug, before fixing it:**

## Still unknown
- The turn direction also depends on Eleanor's minus sign (`turn = -GetRightStickX`, from
  36e03ec) and on each robot's wheel directions. After the fix, check which way the robot
  turns on both Billy and Timmy, not just that it turns cleanly.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.
