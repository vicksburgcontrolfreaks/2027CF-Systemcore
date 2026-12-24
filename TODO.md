# TODO: 2027 Systemcore robot

Check items off in a pull request when they're done. Add the date and who did it.

## Decisions (mentors / leads)

- [ ] **Swerve module type.** The placeholder `TunerConstants` in `vendor-pending/` describes **WCP Swerve X2S** (Kraken X60 drive, X44 steer). The robot uses **SDS** modules. Confirm the exact SDS module, gear ratio, wheel size and Kraken models, and write them here:
  - Module: ______ · Drive ratio: ______ · Wheel diameter: ______ · Drive motor: ______ · Steer motor: ______
- [ ] **CAN bus.** Keep the CANivore, or move the swerve to a Systemcore CAN port (`CANPort.CAN_S1`…)?
  - A CANivore needs CTRE's `canivore-usb` package installed on the Systemcore.
  - Decide before regenerating with Tuner X.
- [ ] **Kraken firmware timing.** 2027 Phoenix firmware stops the motors working with 2026 roboRIO code until they're flashed back. Pick when to flash, and which robot keeps 2026 firmware, if any.
- [ ] **Protect `main` on GitHub.** In Settings → Branches, add a rule for `main` that requires a pull request before merging. SETUP.md assumes this.
- [ ] **Org access.** Add new members to the vicksburgcontrolfreaks org, with write access to this repo.
- [ ] **Claude Code accounts.** Decide who gets Claude Code access and on which account. Update SETUP.md step 8 to match.

## Waiting on vendors (check weekly)

Use the WPILib Dependency Manager, or [SystemcoreTesting](https://github.com/wpilibsuite/SystemcoreTesting). We need builds for WPILib **2027.1-1** (beta). Alpha builds don't work.

- [x] CTRE Phoenix 6: Kraken, CANcoder, Pigeon 2, swerve. **Released Dec 23, 2026** as `27.0.0-beta-1` for WPILib 2027.1-1. Checked Dec 24 (mbombich).
  - Vendordep `Phoenix6-frc2027.1-1-latest.json` is in `vendordeps/` and the project builds with it.
  - Needs **device firmware `27.0.X`** (the changelog lists `27.0.0.0` for Talon FX, CANcoder and Pigeon 2). It is **not** compatible with 2027 alpha firmware, and the library doesn't support the roboRIO.
  - Needs **Phoenix Tuner X Preview 2027.0.X**. We updated to `2027.0.0.0` from the Microsoft Store.
  - CANivore package for our image (`2027.1.0-beta-release`): `canivore-usb_1.18_systemcoreos_27.1.ipk`, downloaded. Still to install on the Systemcore: web page → Add Package.
  - Next: the release-day checklist in [vendor-pending/PORTING.md](vendor-pending/PORTING.md). The firmware decision comes first.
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
