# TODO: 2027 Systemcore robot

Check items off in a pull request when they're done. Add the date and who did it.

## Decisions (mentors / leads)

- [ ] **Swerve module type.** The placeholder `TunerConstants` in `vendor-pending/` describes **WCP Swerve X2S** (Kraken X60 drive, X44 steer). The robot uses **SDS** modules. Confirmed (Dec 22, 2026):
  - Module: **SDS MK5n**, set to the **R2** drive ratio · Drive ratio: **6.03 : 1** · Steer ratio: **287:11 (about 26.09 : 1)** · Drive motor: **Kraken X60** · Steer motor: **Kraken X44**
  - Wheel: 4" nominal, molded spike grip tread. Ratios are from SDS's MK5n gear-ratio table and product page.
  - Tuner X sets the real values when you regenerate `TunerConstants`. Use these only to check what it produces.
  - **Module positions** (mbombich, Dec 27, 2026): the wheels form a **21.75" square, measured wheel center to wheel center**. From the robot's center that is **±10.875"** (±0.2762 m) in X and Y. +X is forward and +Y is left. Enter these in the Tuner X generator, then compare its output to this table.

    | Module | X (forward) | Y (left) |
    |---|---|---|
    | Front Left | +10.875" | +10.875" |
    | Front Right | +10.875" | −10.875" |
    | Back Left | −10.875" | +10.875" |
    | Back Right | −10.875" | −10.875" |
- [ ] **Calibrate the wheel size by driving a measured distance.** The 4" is only nominal, and other spike wheels measure smaller (REV's 4" spiky wheel is 3.66"). A wrong diameter makes odometry distances wrong by the same percentage.
  - Starting value: a caliper reading on Dec 22, 2026 gave **4.015"** (mbombich). It's a rough number. Calipers don't account for slip or for the wheel squashing under the robot's weight. Using 4.00" instead would under-read distance by about 0.4% (about 2.4" over a 54 ft field).
  - How (needs odometry from the Phoenix 6 swerve code, so after the drivetrain is ported):
    1. Mark a straight line of at least 10 ft with a tape measure, on the same floor we drive on.
    2. With the robot's full weight on it (battery and bumpers on), drive it straight along the line at low speed. Read the distance odometry reports.
    3. Compare it to the tape. Repeat three times and average.
    4. New wheel diameter = current diameter × (tape distance ÷ odometry distance).
  - Measured: tape ______ · odometry ______ · new diameter ______ · Date: ______ · Who: ______
  - Repeat this after the wheels have been run in. Tread wear changes the result.
- [x] **CAN bus.** Decided Dec 22, 2026 (mbombich): **keep the CANivore.** It is required to unlock the license we have on the Kraken motors, so the swerve stays on the CANivore, not a Systemcore CAN port.
  - A CANivore needs CTRE's `canivore-usb` package installed on the Systemcore. The package for our image (`2027.1.0-beta-release`) is `canivore-usb_1.18_systemcoreos_27.1.ipk`. See the Handoff section for the URL and checksum.
  - Choose the CANivore bus when regenerating with Tuner X. Use `new CANBus("<name>")` with the CANivore's real name. Don't guess it: read it in Tuner X.
  - [ ] Install `canivore-usb_1.18_systemcoreos_27.1.ipk` on the Systemcore: `http://robot.local`, **Add Package**. Plug the CANivore into a USB-A port. (Ask a mentor before downloading or installing.)
- [ ] **CAN IDs.** The IDs below were set on purpose and confirmed by mbombich on Dec 22, 2026. They match the numbering in the old `2027CF` repo, but the 2026 file called them placeholders, so check them in Tuner X once the robot is connected.

  | Module | Drive (Kraken X60) | Steer (Kraken X44) | CANcoder |
  |---|---|---|---|
  | Front Left | 1 | 2 | 3 |
  | Front Right | 4 | 5 | 6 |
  | Back Left | 10 | 11 | 12 |
  | Back Right | 7 | 8 | 9 |

  - The back modules were swapped from the Dec 22 plan. On Dec 28, 2026 mbombich checked the robot: drive ID 10 is the **back left** module. The Tuner X generator output matches this.
  - Pigeon 2 ID: **13** (assigned in Tuner X and checked on the robot on Dec 28, 2026).
  - CANivore name: **`Canivore`** (capital C, read from Tuner X on Dec 28, 2026). It is set in `Constants.java`.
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
- [ ] **Check for steering chatter and high steering current** (added Dec 31, 2026). Stick squaring came back in PR #6. The drivers noticed no chatter, but nobody has measured it, and steering current could be higher than it should be without anyone hearing it.
  - In Tuner X Preview, plot these for all four **steer** motors: stator current, supply current, position and closed-loop error. Write down the numbers and the date here.
  - **Robot on blocks, sticks:** hold the left stick just past where the wheels start to move, then make slow circles, with and without slow mode (RB). This is where a jittery target would show up. `SteerTest` can't show it, because it doesn't use the sticks.
  - **Robot on blocks, `SteerTest`:** hold Y for the full 17 seconds. This checks the steer gains with the same motion every time, so runs can be compared.
  - **On the floor:** repeat the slow stick test, and also plot current with the robot enabled and the sticks released. Tire scrub adds load, so expect more current than on blocks.
  - **Signs of trouble:** current that swings quickly back and forth, stays high while the wheels hold still, or sits near the 60 A steer stator limit; steer motors that get hot; one module that reads very differently from the other three.
  - **If it chatters:** look at the speed deadbands in `DriveConstants` first, then the steer gains in `TunerConstants` (kP is 50 and kV is 0; the generator made 100 and 2.49). Change one thing at a time. Regenerating `TunerConstants` erases those two gain changes.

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
- PR #1 and PR #2 are merged into `main`. PR #1's squash merge did not include the later commits on its branch, so the CAN bus decision, CAN ID table, wheel calibration plan and Systemcore image note came in afterward, through `mbombich/todo-catchup`.
- `main` has the Phoenix 6 `27.0.0-beta-1` vendordep, three small helpers with 13 unit tests (`FieldGeometry`, `DriverPerspective`, `DriveInput`), and the release-day checklist in [vendor-pending/PORTING.md](vendor-pending/PORTING.md).
- `main` builds and passes its tests.

**State of the robot (Production Systemcore)**
- Image: `limelightosr-2027.1.0-beta-release` (271). The 2027 Driver Station connects and enables it. Team number is set.
- Nothing is deployed except the empty template. **No firmware has been flashed.** The CANivore package is **not installed** yet. Pigeon 2 ID 13 is **not assigned**. The CANivore name is **not known**.

**Files we downloaded (they're only on mbombich's computer, get them again from here)**
- `canivore-usb_1.18_systemcoreos_27.1.ipk`: `https://ctre.download/files/systemcore/canivore-usb_1.18_systemcoreos_27.1.ipk`, 154,772 bytes, SHA-256 `506cce456e225987583ca484483bdad22ddafe9ebd5a34021a06615ba703d36d`.
- OS update: `limelightsystemcorebeta-limelightosr-2027.1.0-beta-release.llupdate` from the [Limelight systemcore-os-public release 271](https://github.com/LimelightVision/systemcore-os-public/releases/tag/limelightosr-2027.1.0-beta-release-271). Already flashed. 764,252,160 bytes, SHA-256 `dcab8213a19fba1c4f8f67f9fee3221aa1ce8f9ae6e5a0db75786c87bcd48c82`.
- Ask a mentor before downloading or installing anything.

**Next steps, in order**
1. Merge the `mbombich/todo-catchup` PR (it brings the CAN IDs, image note and wheel plan into `main`).
2. Decide the firmware question (TODO "Kraken firmware timing" and the PORTING.md checklist, step B). The new library needs firmware `27.0.X`.
3. Plug the CANivore into one of the Systemcore's four **USB-A** ports (the single USB-C port labeled **Link** is the computer connection, a device port). The USB-A choice is from the Limelight spec sheet and is still to confirm in CTRE's docs. Then install the `.ipk` at `http://robot.local`, **Add Package**.
4. Deploy a small Phoenix 6 program that creates a Pigeon 2 (ID 13) so Tuner X can list devices.
5. In Tuner X Preview (`2027.0.0.0`): read the CANivore name, compare the device IDs with the CAN ID table above, assign the Pigeon, update firmware after the decision in step 2.
6. Run the Tuner X swerve generator, then port the code with the checklist in PORTING.md.

Vision and autos still wait on PhotonLib and PathPlannerLib. Neither had a 2027.1-1 build on Dec 24.
