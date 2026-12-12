# Aiming at BIOBUZZ AprilTag clusters

Student: Hailey Duan
Started: 2026-12-11
Branch: hailey/cluster-targeting (from origin/new at 2f44598, Eleanor's "BASELINE EVERYTHING WORKS")
Assistant: Claude Code (Opus 5.5)

## Goal
Let the robot use **all** of a goal's AprilTags (4 per goal in BIOBUZZ) to find the center of the goal
opening and aim at it, even when some tags are covered. This follows Mr. Cox's plan,
[doc/limelight3a/cluster-targeting-plan.md](../../limelight3a/cluster-targeting-plan.md).

## What I asked for
My requests to Claude, copied word for word, in order. Include follow-ups and corrections.

> we are switching to figuring out how robot can detect the multi-april tags for this season's games. Similar to limelightautotarget, but be able to see like the multiple tags to position itself and shoot

> yeah, we can reimplement limelightextensions and fix null bug, but first mainly to be able to do the multi-april tags Mr. Cox did, yes we are using branch new, eleanor said, yes sounds good

> what do you mean there's no timmyrobot, then what is the robot, yeah we're fixing limelightautotarget and mainly making it to detect multiple april tags, ok sure i can first chat with eleanor- what need to ask her

> to-do fix IMU in the robot, what problem with turret being servo turretServo, yes again will fix/make limelightautotarget work for this robot, yes we will rename everything that says billy to timmy, replace all billy with timmy, limelight will be mounted on turret, robot turret turn the shooter, again, yes we will bring it back and change it to use clusters,  shoot at the scoring goal that is up, no she is not editing now, yes ok for 7

> Q1: it doesn't work, Q2: i am not sure, Q3: not null ig

> Q2: no nothing works; Q3: return desired FiducialResult o null; erm

> ok: he fix is: check whether the result is null first, and if it is, return null; before calling anything on it.

> *the

> Right after the Limelight starts, getLatestResult() is idk. The code called idk on it anyway, so the OpMode idk and the driver idk.

> null; .getFiducialResults(), "it doesn't work" ; "no nothing works"

> HELP ME HELP ME HELP ME

> emrmm

> check

> check

> check

> because if the limelight sends a picture and it's a bad one it would not check that; it should stop actually idek;

> done, how many tasks left and how long take total all tasks to be complete

> ok but we only have 4 more days and we need to complete hopefully all of it by tonght by 8pm

> let's start

> just do cox's plan

> which tasks are in cox's plan

> check

> check

> check

> checky check

> (asked Claude to fix the line 18 syntax error in TagCluster.java)

> check

> check

> check

> yes

> check

> check

> im doing that later b/c it is not connecting

> stop for tonight

## Plan
Numbered steps, written down before any code changed. The task numbers match the cluster plan.

0. Bring the Limelight docs onto this branch. `new` doesn't have them, so copy them unchanged from master:
   `doc/limelight3a/*.md` and `doc/FlintLessons/Advanced/apriltag-clusters.md`.
1. (Task 1) Fix the null bug in `LimelightExtensions`. `getLatestResult()` can be null, so check it and also check
   `isValid()` in `tryGetFiducial` and `tryFindOneOf`. Hailey explains the bug first, then fixes it and removes the
   TODO: `TeamCode/.../Extensions/LimelightExtensions.java`
2. (Task 2) `TagCluster` class: name, member tag IDs, and each tag's offset from the goal center. Add constants for
   the four BIOBUZZ clusters: `TeamCode/.../Extensions/TagCluster.java` (new)
3. (Task 3) A probe OpMode that shows each visible tag's ID, tx and camera-space x/y/z. Bench test it with a
   printed tag to **measure** the Limelight's axis signs, and record them in the plan's Results section:
   `TeamCode/.../OpModes/LimelightClusterProbe.java` (new), `doc/limelight3a/cluster-targeting-plan.md`
4. (Task 4) Estimate the goal center from one tag: `LimelightExtensions.estimateClusterOrigin(...)`
5. (Task 5) Average the estimate over every visible tag in the cluster: `LimelightExtensions.tryGetClusterOrigin(...)`
6. (Task 6) Turn the center into a horizontal aim angle.
7. (Task 7) Aim the turret at the cluster. On `new`, `LimelightAutoTarget` and the targeter in `BillyRobot` are
   commented out. Decide with Eleanor how to bring targeting back using a `TagCluster` before writing this step.
8. (Task 8, stretch) Try the Limelight field map (MegaTag) and compare.

Show a mentor after each task, as the plan asks. Use one small commit per step.

## What changed
One line per change: file, what changed, why.

- Step 0: Claude copied `doc/limelight3a/` (README, api, cluster-targeting-plan, data-shapes, java-objects) and
  `doc/FlintLessons/Advanced/apriltag-clusters.md` from master unchanged, because `new` doesn't have them. These are docs only.
- Step 1, `LimelightExtensions.java` `tryGetFiducial`: Hailey saved `getLatestResult()` in a variable, returns `null`
  if it is `null` or not `isValid()`, and only then calls `.getFiducialResults()`. This means no NullPointerException before
  the first frame or if the Limelight drops out.
- Step 1, `LimelightExtensions.java` `tryFindOneOf`: the same fix.
- Step 1: Hailey added the `LLResult` import and deleted the TODO, because the bug is fixed.
- Step 2 (Task 2), `Extensions/TagCluster.java` (new): Hailey wrote the class. It has `name` and `tagIds`; the constructor
  builds the 4 IDs from the first ID (first + 0..3).
- Step 2: Hailey added `OFFSET_X/Y/Z`, each tag's offset from the cluster center in **meters**: inches from the plan's
  table × `INCH = 0.0254`, in the order L1, L2, R1, R2. All four goals share the same layout, so the arrays are static.
- Step 2: Hailey added `indexOf(tagId)`, which returns the tag's spot 0–3 or -1, and `contains(tagId)`.
- Step 2: Hailey added constants `RED_SCORING` (30), `RED_AUDIENCE` (34), `BLUE_AUDIENCE` (38) and `BLUE_SCORING` (42).
  A bug was caught first: she had written `30-33`, which Java treats as subtraction (= -3), not a range.
- Step 3 (Task 3), `OpModes/LimelightClusterProbe.java` (new): a bench-test TeleOp. For each visible tag it prints
  the ID, tx, camera-space x/y/z (meters) and yaw, or "no target" (null, invalid, or no tags).

## Decisions
- Built on Eleanor's `new` branch, not master. Hailey: "yes we are using branch new, eleanor said".
  `new` has no TimmyRobot, and `LimelightAutoTarget` is commented out, so step 7 depends on what Eleanor plans.
- The cluster plan aims the **turret** at the goal center. Driving the robot to a shooting spot is not part of
  this plan. It could come later, maybe with Task 8's field map.
- Answers from Eleanor (relayed by Hailey, 2026-12-11):
  - Timmy's hardware runs `BillyRobot` on `new`. Everything named Billy will be renamed to Timmy. That's a
    **separate task on its own branch**, not part of this one.
  - The **turret** turns the shooter, and the **Limelight is mounted on the turret**, so the camera turns with
    the shooter. Aiming means turning the turret until the goal center is straight ahead of the camera.
  - Bring `LimelightAutoTarget` back and change it to aim at clusters.
  - Target the **scoring** goal (Red scoring tags 30–33, Blue scoring tags 42–45).
  - Eleanor isn't editing these files right now.
  - Pipeline 0 for AprilTags with a 3.25 in tag size is OK.
- The turret is a `CRServo` (continuous rotation) named `turretServo`. Power-based aiming (`setPower`) works the
  same as before. It has no position sensor or travel limits, so check that the Limelight cable can't wrap.
- Note: `new` doesn't have `AGENTS.md` or `doc/ProcessLogs/README.md`. Claude still follows master's AGENTS.md rules.

## Deviations and approvals
- `LimelightClusterProbe` fetches the `limelight` itself and calls `telemetry.update()` directly, instead of going
  through `Robot`. This is a test-only bench tool that Mr. Cox's plan asks for (Task 3), and it drives nothing.
- Claude suggested a faster version that averages `tx` and skips the rotation math, so aiming could work by 8 pm.
  Hailey dropped it ("just do cox's plan"). We follow Mr. Cox's plan as written.

## Testing
For each change: run on hardware / compiled only / not tested, and what I saw.

- 2026-12-11, step 1: `./gradlew :TeamCode:compileDebugJavaWithJavac` passes. **Compiled only.** Nothing on `new`
  calls these methods yet, because `LimelightAutoTarget` is commented out. The plan's check for this step is that
  a TeleOp started with the Limelight unplugged doesn't crash. That can be tested once Task 3's probe OpMode
  exists.
- 2026-12-11, step 2: `TagCluster` compiles. **Compiled only.** Nothing uses it yet.
- 2026-12-11, step 3: `LimelightClusterProbe` compiles. The bench measurements haven't been taken yet. The Limelight wasn't connecting on 2026-12-11, so they were put off.

## In my own words
Written by me, not by Claude.

**The null bug (Task 1), before fixing it:**

Hailey filled in the blanks of a sentence Claude gave her. Her words are in **bold**:

Right after the Limelight starts, `getLatestResult()` is **null**. The code called **.getFiducialResults()** on it
anyway, so the OpMode **"it doesn't work"** and the driver **"no nothing works"**.

Her earlier answers: "Q1: it doesn't work, Q2: i am not sure, Q3: not null ig", then "Q2: no nothing works;
Q3: return desired FiducialResult o null; erm".

**Questions about the fix (Claude asked, Hailey answers):**

1. Why check `!result.isValid()` as well as `result == null`?
2. After the fix, the Limelight is unplugged and `tryGetFiducial` returns `null`. What should the turret code do
   with that `null`?

My answers:

because if the limelight sends a picture and it's a bad one it would not check that; it should stop actually idek;

## Still unknown
- Which robot runs `new`: Billy's code on Timmy's hardware? Check the hub configuration names (`limelight`, turret motor).
- The Limelight's camera-space axis signs. Task 3 measures them, so don't guess.
- The Limelight pipeline's tag size must be set to 3.25 in (82.55 mm) in the web UI before any distance is right.

## Commits
A commit can't contain its own hash, so add each hash the next time you update this log.
