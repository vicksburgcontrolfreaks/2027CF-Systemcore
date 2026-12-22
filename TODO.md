# TODO: 2027 Systemcore robot

Check items off in a pull request when they're done. Add the date and who did it.

## Decisions (mentors / leads)

- [ ] **Swerve module type.** The placeholder `TunerConstants` in `vendor-pending/` describes **WCP Swerve X2S** (Kraken X60 drive, X44 steer). The robot uses **SDS** modules. Confirmed (Dec 22, 2026):
  - Module: **SDS MK5n**, set to the **R2** drive ratio · Drive ratio: **6.03 : 1** · Steer ratio: **287:11 (about 26.09 : 1)** · Drive motor: **Kraken X60** · Steer motor: **Kraken X44**
  - Wheel: 4" nominal, molded spike grip tread. Ratios are from SDS's MK5n gear-ratio table and product page.
  - Tuner X sets the real values when you regenerate `TunerConstants`. Use these only to check what it produces.
- [ ] **Measure the wheel diameter.** TODO: measure the real diameter of the molded spike-grip wheel on a robot module. The 4" is only nominal, and other spike wheels measure smaller (REV's 4" spiky wheel is 3.66"). A wrong diameter makes odometry distances wrong by the same percentage.
  - How: measure across the tread of each wheel with calipers, with the robot's weight on the wheel if you can. Write down all four and the average.
  - Measured diameters: ______ · Date: ______ · Who: ______
  - Check this after the wheels have been run in. Tread wear changes the diameter.
- [ ] **CAN bus.** Keep the CANivore, or move the swerve to a Systemcore CAN port (`CANPort.CAN_S1`…)?
  - A CANivore needs CTRE's `canivore-usb` package installed on the Systemcore.
  - Decide before regenerating with Tuner X.
- [ ] **Kraken firmware timing.** 2027 Phoenix firmware stops the motors working with 2026 roboRIO code until they're flashed back. Pick when to flash, and which robot keeps 2026 firmware, if any.
- [x] **Protect `main` on GitHub.** Done Dec 22, 2026 (mbombich). A ruleset (Settings → Rules → Rulesets) requires a pull request before merging to `main`. SETUP.md assumes this. Still to confirm: a student account's direct push to `main` is rejected, and the bypass list is what we intend.
- [ ] **Org access.** Add new members to the vicksburgcontrolfreaks org, with write access to this repo.
- [ ] **Claude Code accounts.** Decide who gets Claude Code access and on which account. Update SETUP.md step 8 to match.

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
