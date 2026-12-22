# Control Freaks 8126: 2027 Robot (Systemcore)

Robot code for FRC team 8126, Vicksburg Control Freaks, for the 2027 season on the **Systemcore** controller.

- **Language:** Java 25, command-based (Commands v2)
- **WPILib:** 2027.1-1.0-beta
- **Drivetrain:** SDS swerve modules with Kraken motors (CTRE Phoenix 6)

## New to the team?

Start with **[SETUP.md](SETUP.md)**. It walks you through Git, GitHub, WPILib, the Driver Station, getting this code, making your own branch, and (optionally) Claude Code.

## Status (Dec 2026)

- `main` builds: it's the 2027 Command v2 template, set up for team 8126.
- Open work and decisions are in **[TODO.md](TODO.md)**.
- The swerve drivetrain and AprilTag vision code from last fall is in **[vendor-pending/](vendor-pending/PORTING.md)**. It's waiting for CTRE Phoenix 6, PhotonLib and PathPlannerLib to release versions for the WPILib 2027 beta. [PORTING.md](vendor-pending/PORTING.md) lists what has to change when they do.

## Layout

| Path | What's there |
|---|---|
| `src/main/java/first/Main.java` | Starts the robot. Don't edit. |
| `src/main/java/first/robot/Robot.java` | Subsystems, controller bindings and robot modes. Replaces the old `RobotContainer`. |
| `src/main/java/first/robot/Constants.java` | Numbers: CAN IDs, speeds, controller ports |
| `src/main/java/first/robot/subsystems/` | One file per mechanism |
| `src/main/java/first/robot/commands/` | Commands and autos |
| `src/main/deploy/` | Files copied to the robot (PathPlanner paths, etc.) |
| `vendor-pending/` | Code waiting on 2027 vendor libraries. Not compiled. |
