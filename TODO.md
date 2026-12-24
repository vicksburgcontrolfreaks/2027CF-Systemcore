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
- [x] **Protect `main` on GitHub.** Done Dec 22, 2026 (mbombich). A ruleset (Settings → Rules → Rulesets) requires a pull request before merging to `main`. SETUP.md assumes this. Tested: a direct push to `main` is rejected (GH013), and there are no bypass actors.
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

## Handoff (as of Dec 24, 2026, mbombich)

Work was done away from the robot. Read this before you pick it up.

**Where the work is**
- PR #1 (`mbombich/repo-init`): swerve module specs, CAN bus decision (keep the CANivore), CAN ID table, wheel calibration plan, Systemcore image note. Not merged yet.
- `mbombich/port-prep`: Phoenix 6 `27.0.0-beta-1` vendordep, three small helpers with 13 unit tests (`FieldGeometry`, `DriverPerspective`, `DriveInput`), the release-day checklist in [vendor-pending/PORTING.md](vendor-pending/PORTING.md). The two branches merge without conflicts. Some wording in PR #1's CAN bus and wheel items is now out of date (the `canivore-usb` package is known, and Phoenix 6 is out). This note is correct where they disagree.
- `main` builds. Both branches build and pass their tests.

**State of the robot (Production Systemcore)**
- Image: `limelightosr-2027.1.0-beta-release` (271). The 2027 Driver Station connects and enables it. Team number is set.
- Nothing is deployed except the empty template. **No firmware has been flashed.** The CANivore package is **not installed** yet. Pigeon 2 ID 13 is **not assigned**. The CANivore name is **not known**.

**Files we downloaded (they're only on mbombich's computer, get them again from here)**
- `canivore-usb_1.18_systemcoreos_27.1.ipk`: `https://ctre.download/files/systemcore/canivore-usb_1.18_systemcoreos_27.1.ipk`, 154,772 bytes, SHA-256 `506cce456e225987583ca484483bdad22ddafe9ebd5a34021a06615ba703d36d`.
- OS update: `limelightsystemcorebeta-limelightosr-2027.1.0-beta-release.llupdate` from the [Limelight systemcore-os-public release 271](https://github.com/LimelightVision/systemcore-os-public/releases/tag/limelightosr-2027.1.0-beta-release-271). Already flashed. 764,252,160 bytes, SHA-256 `dcab8213a19fba1c4f8f67f9fee3221aa1ce8f9ae6e5a0db75786c87bcd48c82`.
- Ask a mentor before downloading or installing anything.

**Next steps, in order**
1. Merge PR #1, then open and merge a PR for `mbombich/port-prep`.
2. Decide the firmware question (TODO "Kraken firmware timing" and the PORTING.md checklist, step B). The new library needs firmware `27.0.X`.
3. Plug the CANivore into one of the Systemcore's four **USB-A** ports (the single USB-C port labeled **Link** is the computer connection, a device port). The USB-A choice is from the Limelight spec sheet and is still to confirm in CTRE's docs. Then install the `.ipk` at `http://robot.local`, **Add Package**.
4. Deploy a small Phoenix 6 program that creates a Pigeon 2 (ID 13) so Tuner X can list devices.
5. In Tuner X Preview (`2027.0.0.0`): read the CANivore name, compare the device IDs with the CAN ID table above, assign the Pigeon, update firmware after the decision in step 2.
6. Run the Tuner X swerve generator, then port the code with the checklist in PORTING.md.

Vision and autos still wait on PhotonLib and PathPlannerLib. Neither had a 2027.1-1 build on Dec 24.
