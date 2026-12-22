# Swerve + Vision code waiting on 2027 vendor libraries

`2026-source/` holds the drivetrain and vision code from the old `2027CF` repo (`Claude-Branch`, commit `b0d5bc4`, Oct 7 2026), copied **unchanged**. It was written for WPILib 2026 and the roboRIO. It's outside `src/`, so it isn't compiled and doesn't break the build.

It can't move into `src/` yet. As of Dec 22, 2026, these libraries have no release for WPILib **2027.1-1.0-beta**:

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
