# Swerve + Vision code waiting on 2027 vendor libraries

`2026-source/` holds the drivetrain and vision code from the old `2027CF` repo (`Claude-Branch`, commit `b0d5bc4`, Oct 7 2026), copied **unchanged**. It was written for WPILib 2026 and the roboRIO. It's outside `src/`, so it isn't compiled and doesn't break the build.

**Update, Dec 24, 2026:** **CTRE Phoenix 6 is released** for WPILib 2027.1-1: `27.0.0-beta-1`, published Dec 23. It needs device firmware **`27.0.X`** (`27.0.0.0`), Phoenix Tuner X Preview **`2027.0.X`**, and, for a CANivore on our Systemcore image (`2027.1.0-beta-release`), the package `canivore-usb_1.18_systemcoreos_27.1.ipk`. The vendordep is installed in `vendordeps/`. **PhotonLib and PathPlannerLib still have no 2027.1-1 build**, so vision and autos stay here. The drivetrain port can start; see the release-day checklist below.

It can't all move into `src/` yet. As of Dec 22, 2026, these libraries had no release for WPILib **2027.1-1.0-beta** (only Phoenix 6 has changed since):

| Library | Used for | Where to check for a 2027 beta build |
|---|---|---|
| CTRE Phoenix 6 | Kraken motors, CANcoders, Pigeon 2, swerve (`CommandSwerveDrivetrain`, `TunerConstants`) | WPILib Dependency Manager, or [SystemcoreTesting: CTR-Phoenix](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/CTR-Phoenix.md) |
| PhotonLib | `Vision` (four AprilTag cameras) | [PhotonVision releases](https://github.com/PhotonVision/photonvision/releases) |
| PathPlannerLib | Autos (`AutoBuilder` in the drivetrain) | [SystemcoreTesting: PathPlannerLib](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/PathPlannerLib.md) |

The WPILib release notes say alpha 8 vendor libraries **don't work** with the beta, so wait for builds marked for 2027.1-1 (beta).

## When the libraries are out

1. **Add the vendor libraries.** Click the WPILib logo to open the Dependency Manager, then install CTRE-Phoenix (v6), PhotonLib and PathPlannerLib. Build once while online.
2. **Regenerate the swerve code with Tuner X Preview.** Run the Swerve Project Generator on the robot to make a fresh 2027 `TunerConstants.java`.
   - The placeholder in `2026-source/generated/TunerConstants.java` describes **WCP Swerve X2S** modules (Kraken X60 drive, Kraken X44 steer). Our robot uses **SDS** modules. The generator sets the real gear ratios, wheel size, CAN IDs, inversions and encoder offsets, so don't copy any numbers from the placeholder.
   - Keep the generator's `CommandSwerveDrivetrain.java` as the base, then add back our changes from `2026-source/subsystems/CommandSwerveDrivetrain.java`: the PathPlanner `configureAutoBuilder()` and the vision `addVisionMeasurement` / `samplePoseAt` overrides.
3. **Port `Vision.java`, `Telemetry.java` and the controls** using the changes below, then move them into `src/main/java/first/robot/`.
4. **Build, then test in simulation** (`WPILib: Simulate Robot Code`) before you put the robot on the floor.

## Release-day checklist (CTRE's 2027.1-1 build is out)

CTR Electronics released Phoenix 6 `27.0.0-beta-1` on **Dec 23, 2026**, as they had said they aimed to do on Chief Delphi. Steps 1 to 3, 6 (Tuner X Preview `2027.0.0.0`) and 7 (vendordep) are done. Step 8 has the package downloaded and not yet installed on the Systemcore. Don't download, install or flash anything without asking a mentor.

**A. Confirm it's really out**
1. In the [SystemcoreTesting README](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/README.md), the CTRE Phoenix 6 row under **WPILib 2027.1-1.x** should no longer be ❌.
2. [CTR-Phoenix.md](https://github.com/wpilibsuite/SystemcoreTesting/blob/main/CTR-Phoenix.md) should list the Phoenix 6 version for 2027.1-1, the **firmware version** it needs, and the `canivore-usb` package for our image (`2027.1.0-beta-release`).
3. Read [CTRE's changelog](https://api.ctr-electronics.com/changelog.html) for the new firmware and any breaking changes.

**B. Decide before touching hardware** (these are in TODO.md)
4. Firmware: which version is required, and does it stop the Krakens working with 2026 roboRIO code? (CTRE says it does.) Make sure no other robot needs these devices on 2026 firmware.
5. Decide who flashes and when. Flash once, not twice.

**C. Install (ask first, each one is a download)**
6. Update **Phoenix Tuner X Preview** from the Microsoft Store.
7. In 2027 WPILib VS Code, open the WPILib **Dependency Manager** and install Phoenix 6. Build once while online.
8. On the Systemcore web page (`http://robot.local`), use **Add Package** to install the matching `canivore-usb` package.

**D. See the devices**
9. Deploy a small program that creates one Phoenix 6 device (for example a Pigeon 2 with ID 13). Tuner X's device list needs a running Phoenix 6 program on the Systemcore, so it's empty until then.
10. Open Tuner X Preview and read the **CANivore name**. Compare each device ID with the table in TODO.md (1 to 12 for the modules).
11. After the firmware decision, update the firmware. Assign the **Pigeon 2 ID 13**.

**E. Generate and port**
12. Run the Tuner X **Swerve Project Generator**. Use the module facts in TODO.md (MK5n at R2, 6.03:1 drive, 287:11 steer, Kraken X60 and X44) as a cross-check on what it produces. Keep the generated `TunerConstants.java` and never hand-edit it.
13. Follow the steps above. Use the helpers already in `src/main/java/first/robot/`:
    - `FieldGeometry.isOnField(...)` instead of the old corner-origin check.
    - `DriverPerspective.forward(alliance)` for the operator perspective (blue 180°, red 0°).
    - `DriveInput.shape(...)` / `toSpeed(...)` for joystick deadband, squaring and slow mode.
14. Test in simulation, then on blocks, then on the floor.
15. Calibrate the wheel size by driving a measured distance (see TODO.md).

PhotonLib and PathPlannerLib are separate. Check them again, and don't start the vision or auto work until they have 2027.1-1 builds.

## 2026 → 2027 changes this code needs

Checked against the WPILib 2027.1-1.0-beta jars.

### Packages and class names

| 2026 | 2027 |
|---|---|
| `package frc.robot` | `package first.robot` (2027 template default) |
| `edu.wpi.first.math.geometry.*` | `org.wpilib.math.geometry.*` |
| `edu.wpi.first.math.Matrix`, `VecBuilder` | `org.wpilib.math.linalg.Matrix`, `VecBuilder` |
| `edu.wpi.first.math.numbers.N1/N3` | `org.wpilib.math.numbers.N1/N3` |
| `edu.wpi.first.math.MathUtil` | `org.wpilib.math.util.MathUtil` |
| `Rotation2d.kZero`, `Rotation2d.k180deg` | `Rotation2d.ZERO`, `Rotation2d.PI` (`k180deg` still exists as an alias, but `kZero` is gone) |
| `setOperatorPerspectiveForward(Rotation2d)` (Phoenix swerve) | `setOperatorForwardDirection(Alliance)`, or `setOperatorForwardDirectionCustom(Rotation2d)`. Read it back with `getOperatorForwardDirection()` and check that blue is 180° and red is 0° on the first robot test. Template: `vendor-pending/2027-port/RobotDriveWiring.java`. |
| `DriverStation.Alliance.Red` / `.Blue` | `org.wpilib.driverstation.Alliance.RED` / `.BLUE` (ALL_CAPS enum values) |
| `ChassisSpeeds` | `org.wpilib.math.kinematics.ChassisVelocities` |
| `SwerveModuleState` | `org.wpilib.math.kinematics.SwerveModuleVelocity` |
| `edu.wpi.first.units.Units` | `org.wpilib.units.Units` |
| `edu.wpi.first.networktables.*` | `org.wpilib.networktables.*` |
| `DriverStation`, `DriverStation.Alliance` | `org.wpilib.driverstation.DriverStation`, `org.wpilib.driverstation.Alliance`; alliance and match info come from `MatchState` |
| `RobotBase` | `org.wpilib.framework.RobotBase` |
| `Timer`, `Notifier`, `RobotController` | `org.wpilib.system.*` |
| `edu.wpi.first.wpilibj2.command.*` | `org.wpilib.command2.*` |
| `CommandXboxController` | `org.wpilib.command2.button.CommandGamepad` (template default; `CommandXboxController` still exists) |
| `AprilTagFieldLayout.loadField(AprilTagFields.kDefaultField)` | `org.wpilib.fields.Fields` (`Fields.DEFAULT_FIELD`; it has `length` and `width`) |
| `SmartDashboard.putData(...)` | **Removed.** Use `org.wpilib.telemetry.Telemetry` |
| `SendableChooser<Command>` (auto chooser) | **Removed.** Use `org.wpilib.tunable.Selectable` |
| `RobotContainer` | **Removed from the template.** Subsystems and bindings now go in `Robot.java` |
| Constants `kMaxSpeed` | ALL_CAPS: `MAX_SPEED` |
| `robotInit`/`teleopInit`/`autonomousExit` … | `Robot()` constructor, `teleopStart`, `autonomousEnd` … |
| Test mode (`testInit`, `testPeriodic`) | Utility mode (`utilityStart`, `utilityPeriodic`) |

### CAN bus (Phoenix 6)

- Every device needs an explicit `CANBus` object. String CAN bus names were removed.
- Systemcore's own CAN ports: `new CANBus(CANPort.CAN_S1)` (or `S2`, …). A CANivore: `new CANBus("name")`, which also needs CTRE's `canivore-usb` package installed on the Systemcore.
- `TunerConstants` currently says `new CANBus("canivore", ...)`. Decide whether the swerve stays on a CANivore or moves to a Systemcore CAN port before you regenerate.
- The Krakens need **Phoenix firmware that matches the 2027 API** (see CTRE's notes). After you update the firmware, the motors won't work with 2026 roboRIO code until you flash them back.

### Field coordinates: these are logic bugs, not just renames

2027 puts the field origin at the **center of the field**, with **+X toward the blue alliance wall** ([WPILib coordinate system](https://docs.wpilib.org/en/latest/docs/software/basic-programming/coordinate-system.html)).

1. **`Vision.isOnField()`** checks `0 ≤ x ≤ length` and `0 ≤ y ≤ width`. In 2027 it must check `-length/2 ≤ x ≤ length/2` and `-width/2 ≤ y ≤ width/2`. If you don't change it, vision rejects every pose on half the field.
2. **Driver perspective in `CommandSwerveDrivetrain`:**
   - The 2026 code says blue forward = 0° and red forward = 180°.
   - In 2027 it's reversed: **blue forward = 180°** (toward −X) and **red forward = 0°**.
3. **Starting heading:** the gyro must report field heading. A blue robot facing the red wall must read **180°**, not 0°. Check `seedFieldCentric` (the Start button) and any auto starting poses.
4. **PathPlanner:**
   - Paths made in 2026 use the old origin.
   - Check how the 2027 PathPlannerLib flips paths for red before you trust `shouldFlipPath`.
   - Old poses convert with: x = L/2 − oldX, y = W/2 − oldY, heading = oldHeading + 180°.
5. **Field layout:** use a 2027 field from `Fields` once WPILib publishes it. The default is still a 2026 field.
