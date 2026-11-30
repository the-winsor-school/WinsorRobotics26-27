# Timmy on this year's drive train

Student: Hailey Duan
Started: 2026-11-30
Branch: hailey/timmy-drive (from master)
Assistant: Claude Code (Opus 5.5)

## Goal
Timmy uses `OldMecanumDrive`, last year's drive train, because this year's `MecanumDrive`
crashed "about imu" when Eleanor tried it. Fix the cause so Timmy uses `MecanumDrive` like
Billy, and the IMU is fetched and set up in one place (AGENTS.md rule 1).

## What I asked for
My requests to Claude, copied word for word, in order. Include follow-ups and corrections.

> eleanor used the code from last year (without the IMU) b/c this year's code doesn't work (with the IMU) so please explain IMU thing and how we can fix it now *top priority

> crashes about imu

> Fix these problems in TimmyRobot.java#L92, TimmyRobot.java#L93 (editor syntax errors)

## Plan
Numbered steps, written down before any code changed.

1. In `TimmyRobot`, move the IMU setup (get "imu", initialize, resetYaw) ABOVE the drive
   train, because the drive train needs the IMU handed to it:
   `RobotModel/Robots/TimmyRobot.java`
2. Build Timmy's drive with `MecanumDriveBuilder` (same wheel directions as today: lf F,
   lb F, rf F, rb R) and `.imu(imu)` instead of `OldMecanumDrive`, and change the
   `AutonomousTimmyRobot` types from `OldMecanumDrive.AutonomousOldMecanumDrive` to
   `MecanumDrive.AutonomousMecanumDrive`: `RobotModel/Robots/TimmyRobot.java`
3. Test on Timmy: INIT doesn't crash; forward, strafe and turn go the right way.
4. Only after step 3 passes, and with Eleanor's OK: delete `OldMecanumDrive.java`, because
   nothing else uses it.

## What changed
One line per change: file, what changed, why.

- Steps 1–2 (2026-11-30): `RobotModel/Robots/TimmyRobot.java`. The IMU is now fetched,
  initialized and reset at the top of the constructor, before the drive train. The drive
  train is built with `MecanumDriveBuilder` (lf F, lb F, rf F, rb R, the same directions
  `OldMecanumDrive` had) and `.imu(imu)`. `AutonomousTimmyRobot` uses
  `MecanumDrive.AutonomousMecanumDrive`. The import changed from `OldMecanumDrive` to
  `MecanumDriveBuilder`. Hailey changed the types and pasted the builder. While she moved
  the IMU block, the outline from Claude's instructions ended up pasted in as code, and the
  old drive train plus duplicate mechAssembly/limelight lines were left in. At her request
  ("Fix these problems"), Claude rewrote that part of the constructor in the planned order.
  Timmy now fetches "imu" in one place.

## Decisions
- Why it crashed: this year's `MecanumDrive` doesn't fetch the IMU itself; the robot has to
  set it up first and pass it in. In `TimmyRobot`, the IMU block came after the drive train,
  so the drive train got an IMU that didn't exist yet.
- The TeleOp driving math is identical in `OldMecanumDrive` and `MecanumDrive` (compared
  line by line), except for the turn sign below. Neither uses the IMU in TeleOp.
- `ImuBuilder` isn't on master yet (it's on hailey/imu-builder), so this branch moves the
  existing IMU lines instead. They can switch to `ImuBuilder` after that branch merges.

## Deviations and approvals
- This changes Eleanor's `TimmyRobot`. She asked for help with it; check with her before
  merging.

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

- Steps 1–2: compiled only (passed 2026-11-30). NOT yet run on Timmy. To test: the Timmy
  TeleOp reaches INIT without the IMU crash. Then check forward, strafe and turn. (START may
  still crash because TimmyMA's strategy isn't set yet; that's Eleanor's separate fix.)

## In my own words
Written by me, not by Claude.

## Still unknown
- Turn direction: Eleanor's "fixing driving" commit (36e03ec, Nov 21) changed `MecanumDrive`
  to `turn = -GetRightStickX(...)`. `OldMecanumDrive` doesn't have that minus sign. So after
  this change, Timmy's turn direction may flip compared to what drivers have now. Check on
  Timmy. That minus sign also affects Billy, which was tested before Nov 21 without it, so
  Billy may now turn backwards on master. If so, the turn should be fixed per robot instead
  of in `MecanumDrive` for everyone.
- Timmy's hub orientation (logo RIGHT, USB UP) was copied from Billy and hasn't been checked.
  It only matters for `turnToAngle()` in autonomous.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.
