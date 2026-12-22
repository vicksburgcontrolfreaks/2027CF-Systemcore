# TODO: 2027 Systemcore robot

Check items off in a pull request when they're done. Add the date and who did it.

## Decisions (mentors / leads)

- [ ] **Swerve module type.** The placeholder `TunerConstants` in `vendor-pending/` describes **WCP Swerve X2S** (Kraken X60 drive, X44 steer). The robot uses **SDS** modules. Confirmed (Dec 22, 2026):
  - Module: **SDS MK5n**, set to the **R2** drive ratio · Drive ratio: **6.03 : 1** · Steer ratio: **287:11 (about 26.09 : 1)** · Drive motor: **Kraken X60** · Steer motor: **Kraken X44**
  - Wheel: 4" nominal, molded spike grip tread. Ratios are from SDS's MK5n gear-ratio table and product page.
  - Tuner X sets the real values when you regenerate `TunerConstants`. Use these only to check what it produces.
- [ ] **Calibrate the wheel size by driving a measured distance.** The 4" is only nominal, and other spike wheels measure smaller (REV's 4" spiky wheel is 3.66"). A wrong diameter makes odometry distances wrong by the same percentage.
  - Starting value: a caliper reading on Dec 22, 2026 gave **4.015"** (mbombich). It's a rough number. Calipers don't account for slip or for the wheel squashing under the robot's weight. Using 4.00" instead would under-read distance by about 0.4% (about 2.4" over a 54 ft field).
  - How (needs Phoenix 6, so after the vendor library is out):
    1. Mark a straight line of at least 10 ft with a tape measure, on the same floor we drive on.
    2. With the robot's full weight on it (battery and bumpers on), drive it straight along the line at low speed. Read the distance odometry reports.
    3. Compare it to the tape. Repeat three times and average.
    4. New wheel diameter = current diameter × (tape distance ÷ odometry distance).
  - Measured: tape ______ · odometry ______ · new diameter ______ · Date: ______ · Who: ______
  - Repeat this after the wheels have been run in. Tread wear changes the result.
- [x] **CAN bus.** Decided Dec 22, 2026 (mbombich): **keep the CANivore.** It is required to unlock the license we have on the Kraken motors, so the swerve stays on the CANivore, not a Systemcore CAN port.
  - A CANivore needs CTRE's `canivore-usb` package installed on the Systemcore. Check CTR-Phoenix.md in SystemcoreTesting for the package that matches our Systemcore image version.
  - Choose the CANivore bus when regenerating with Tuner X. Use `new CANBus("<name>")` with the CANivore's real name. Don't guess it: read it in Tuner X.
  - [ ] Install `canivore-usb` on the Systemcore (ask before downloading).
- [ ] **CAN IDs.** The IDs below were set on purpose and confirmed by mbombich on Dec 22, 2026. They match the numbering in the old `2027CF` repo, but the 2026 file called them placeholders, so check them in Tuner X once the robot is connected.

  | Module | Drive (Kraken X60) | Steer (Kraken X44) | CANcoder |
  |---|---|---|---|
  | Front Left | 1 | 2 | 3 |
  | Front Right | 4 | 5 | 6 |
  | Back Left | 7 | 8 | 9 |
  | Back Right | 10 | 11 | 12 |

  - Pigeon 2 ID: **13** (chosen Dec 22, 2026 by mbombich's decision. The next number after the modules. The Pigeon is still at the factory default, `0`.)
  - [ ] **Assign Pigeon 2 ID 13** in Tuner X Preview, then check it shows up as 13 on the CANivore. (Wait for the firmware decision first, as for the other devices.)
  - CANivore name: ______ (read it in Tuner X)
  - Encoder offsets, inversions and module positions are **not** known. Tuner X measures them when you regenerate.
- [ ] **Kraken firmware timing.** 2027 Phoenix firmware stops the motors working with 2026 roboRIO code until they're flashed back. Pick when to flash, and which robot keeps 2026 firmware, if any.
- [x] **Protect `main` on GitHub.** Done Dec 22, 2026 (mbombich). A ruleset (Settings → Rules → Rulesets) requires a pull request before merging to `main`. SETUP.md assumes this. Tested: a direct push to `main` is rejected (GH013), and there are no bypass actors.
- [ ] **Org access.** Add new members to the vicksburgcontrolfreaks org, with write access to this repo.
- [ ] **Claude Code accounts.** Decide who gets Claude Code access and on which account. Update SETUP.md step 8 to match.

## Systemcore image

- [x] **Update the Systemcore to a `2027.1.x` image.** Done Dec 22, 2026 (mbombich). Our unit is a **Production** unit, hardware type `systemcorebeta`, and it came with `limelightosr-2027.0.0-beta17`. That image is from the 2027 alpha-7/8 era and doesn't match WPILib **2027.1-1**. We flashed `limelightosr-2027.1.0-beta-release (271)` from [LimelightVision/systemcore-os-public](https://github.com/LimelightVision/systemcore-os-public/releases).
  - Production and Beta units use the **Beta** images (`limelightsystemcorebeta-…llupdate`). Don't use the Alpha images, and don't use the `usb` variant unless the unit boots from USB.
  - How: `http://robot.local/configure`, then the flash button at the bottom. Keep everything when it asks what to save. Don't cut power during the flash.
  - Check the version at `http://robot.local`: **Active OS Release** should read `2027.1.0-beta-release`. Confirmed Dec 22, 2026: `limelightosr-2027.1.0-beta-release`, OS hash `9f611a5e…45140` (matches release 271's source commit), active slot B.
  - The page also offers a **bootloader update** (`2026-09-25`; we have `2025-11-27`). We have not applied it. Ask a lead before doing that.
  - Use the **2027 Driver Station**. The NI Driver Station doesn't work with beta images.
  - Compatibility reference: the table in the [SystemcoreTesting README](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/README.md).

## Waiting on vendors (check weekly)

Use the WPILib Dependency Manager, or [SystemcoreTesting](https://github.com/wpilibsuite/SystemcoreTesting). We need builds for WPILib **2027.1-1** (beta). Alpha builds don't work.

- [ ] CTRE Phoenix 6: Kraken, CANcoder, Pigeon 2, swerve
- [ ] PhotonLib: vision
- [ ] PathPlannerLib: autos

## Port the drivetrain (after Phoenix 6 is out)

Follow [vendor-pending/PORTING.md](vendor-pending/PORTING.md).

- [ ] Install Phoenix 6 and build.
- [ ] Update the Kraken, CANcoder and Pigeon firmware with Tuner X Preview.
- [ ] Regenerate `TunerConstants.java` with the Tuner X Swerve Project Generator (real CAN IDs, inversions, encoder offsets, ratios).
- [ ] Add back the changes in `CommandSwerveDrivetrain`:
  - PathPlanner `configureAutoBuilder()`
  - vision `addVisionMeasurement` / `samplePoseAt` overrides
  - **fix driver perspective**: blue forward = 180°, red forward = 0°
- [ ] Move the driver controls from `RobotContainer` into `Robot.java`: field-centric drive, slow mode, X-lock, re-zero heading, vision pose snap.
- [ ] Replace SmartDashboard with `Telemetry`, and the auto `SendableChooser` with `Selectable`.
- [ ] Check that re-zeroing the heading gives a **field** heading (blue robot facing red wall = 180°).
- [ ] Test in simulation, then on blocks, then on the floor.

## Port vision (after PhotonLib is out)

- [ ] Port `Vision.java` to 2027 names.
- [ ] **Fix `isOnField()`** for the center origin: x from −L/2 to L/2, y from −W/2 to W/2.
- [ ] Switch the field layout to the 2027 field in `org.wpilib.fields.Fields` once it's published.
- [ ] Measure the real camera positions (the current values are placeholders).
- [ ] Match camera names to the PhotonVision UI.

## Autos (after PathPlannerLib is out)

- [ ] Check how the 2027 PathPlannerLib flips paths for red before trusting `shouldFlipPath`.
- [ ] Remake paths for the 2027 field. Don't reuse 2026 paths without converting them.

## Docs

- [ ] Have a new member follow SETUP.md on a fresh computer, and fix every step that confuses them.
- [ ] Update the WPILib version in README.md, CLAUDE.md and SETUP.md when the kickoff (non-beta) release comes out.
