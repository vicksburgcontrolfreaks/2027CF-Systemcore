// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.RadiansPerSecond;
import static org.wpilib.units.Units.RotationsPerSecond;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;
import first.robot.Constants.DriveConstants;
import first.robot.Constants.OperatorConstants;
import first.robot.commands.Autos;
import first.robot.commands.ExampleCommand;
import first.robot.commands.SteerTest;
import first.robot.generated.TunerConstants;
import first.robot.subsystems.CommandSwerveDrivetrain;
import first.robot.subsystems.ExampleSubsystem;
import org.wpilib.command2.Command;
import org.wpilib.command2.CommandScheduler;
import org.wpilib.command2.button.CommandGamepad;
import org.wpilib.command2.button.RobotModeTriggers;
import org.wpilib.command2.button.Trigger;
import org.wpilib.driverstation.MatchState;
import org.wpilib.framework.TimedRobot;
import org.wpilib.telemetry.Telemetry;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
  private Command autonomousCommand;

  private final ExampleSubsystem exampleSubsystem = new ExampleSubsystem();

  // Swerve drivetrain made by the Tuner X generator. It creates its own Pigeon 2 (ID 13), so
  // PigeonCheck is no longer used here. Don't create both: two objects for one device conflict.
  private final CommandSwerveDrivetrain drivetrain = TunerConstants.createDrivetrain();

  private final SwerveTelemetry swerveTelemetry =
      new SwerveTelemetry(TunerConstants.kSpeedAt12Volts.in(MetersPerSecond));

  private final CommandGamepad driverController =
      new CommandGamepad(OperatorConstants.DRIVER_CONTROLLER_PORT);

  // Field-centric driving with open-loop voltage on the drive motors (what 2026 used).
  private final SwerveRequest.FieldCentric fieldCentric =
      new SwerveRequest.FieldCentric()
          .withDriveRequestType(DriveRequestType.OpenLoopVoltage)
          .withDeadband(DriveConstants.SPEED_DEADBAND_MPS)
          .withRotationalDeadband(
              RotationsPerSecond.of(DriveConstants.ANGULAR_DEADBAND_ROT_PER_SEC)
                  .in(RadiansPerSecond));
  private final SwerveRequest.SwerveDriveBrake brake = new SwerveRequest.SwerveDriveBrake();
  private final SwerveRequest.Idle idle = new SwerveRequest.Idle();

  /**
   * This function is run when the robot is first started up and should be used for any
   * initialization code.
   */
  public Robot() {
    // Configure the trigger bindings
    configureBindings();
  }

  /**
   * Use this method to define your trigger->command mappings. Triggers can be created via the
   * {@link Trigger#Trigger(java.util.function.BooleanSupplier)} constructor with an arbitrary
   * predicate, or via the named factories in {@link org.wpilib.command2.button.CommandGenericHID}'s
   * subclasses for {@link CommandGamepad Gamepad} gamepads or {@link
   * org.wpilib.command2.button.CommandJoystick Flight joysticks}.
   */
  private void configureBindings() {
    // Schedule `ExampleCommand` when `exampleCondition` changes to `true`
    new Trigger(exampleSubsystem::exampleCondition).onTrue(new ExampleCommand(exampleSubsystem));

    // Schedule `exampleMethodCommand` when the Gamepad's right face button is pressed,
    // cancelling on release.
    driverController.faceRight().whileTrue(exampleSubsystem.exampleMethodCommand());

    // Default command: field-centric driving. Left stick moves, right stick X spins.
    // DriveControls does the stick sign flips, deadband and squaring. Hold right bumper for slow
    // mode.
    double maxAngularRate =
        RotationsPerSecond.of(DriveConstants.MAX_ANGULAR_RATE_ROT_PER_SEC).in(RadiansPerSecond);
    drivetrain.setDefaultCommand(
        drivetrain.applyRequest(
            () -> {
              DriveControls.Velocities v =
                  DriveControls.fromSticks(
                      driverController.getLeftX(),
                      driverController.getLeftY(),
                      driverController.getRightX(),
                      DriveConstants.MAX_SPEED_MPS,
                      maxAngularRate,
                      driverController.rightBumper().getAsBoolean());
              return fieldCentric
                  .withVelocityX(v.vx())
                  .withVelocityY(v.vy())
                  .withRotationalRate(v.omega());
            }));

    // Idle while disabled, so the drive motors take their configured neutral mode.
    RobotModeTriggers.disabled()
        .whileTrue(drivetrain.applyRequest(() -> idle).ignoringDisable(true));

    // X button (faceLeft): lock the wheels in an X to resist being pushed.
    driverController.faceLeft().whileTrue(drivetrain.applyRequest(() -> brake));

    // Y button (faceUp): steering bench test. ROBOT ON BLOCKS ONLY. Hold it; release to stop.
    driverController.faceUp().whileTrue(SteerTest.create(drivetrain));

    // Start: make the way the robot is facing "forward" for the driver. Point the robot away
    // from your driver station before pressing it.
    driverController.start().onTrue(drivetrain.runOnce(drivetrain::seedFieldCentric).ignoringDisable(true));

    drivetrain.registerTelemetry(swerveTelemetry::telemeterize);
  }

  /**
   * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
   * that you want ran during disabled, autonomous, teleoperated and utility.
   *
   * <p>This runs after the mode specific periodic functions, but before Tunable integrated
   * updating.
   */
  @Override
  public void robotPeriodic() {
    // Runs the Scheduler.  This is responsible for polling buttons, adding newly-scheduled
    // commands, running already-scheduled commands, removing finished or interrupted commands,
    // and running subsystem periodic() methods.  This must be called from the robot's periodic
    // block in order for anything in the Command-based framework to work.
    CommandScheduler.getInstance().run();
  }

  /** This function is called each time Disabled mode starts. */
  @Override
  public void disabledStart() {}

  @Override
  public void disabledPeriodic() {
    // First-drive cross-check: forward for blue is 180 degrees, for red 0. If these two logged
    // values ever disagree, stop and ask a mentor before driving field-centric.
    MatchState.getAlliance()
        .ifPresent(
            alliance -> {
              Telemetry.log(
                  "Drive/OperatorForwardDegrees",
                  drivetrain.getOperatorForwardDirection().getDegrees());
              Telemetry.log(
                  "Drive/ExpectedForwardDegrees", DriverPerspective.forward(alliance).getDegrees());
            });
  }

  /** This autonomous runs your autonomous command. */
  @Override
  public void autonomousStart() {
    // An example command will be run in autonomous
    autonomousCommand = Autos.exampleAuto(exampleSubsystem);

    // schedule the autonomous command (example)
    if (autonomousCommand != null) {
      CommandScheduler.getInstance().schedule(autonomousCommand);
    }
  }

  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {}

  @Override
  public void autonomousEnd() {
    // This makes sure that the autonomous stops running when
    // autonomous mode ends. If you want the autonomous to
    // continue until interrupted by another command, remove
    // this line or comment it out.
    if (autonomousCommand != null) {
      autonomousCommand.cancel();
    }
  }

  /** This function is called each time teleoperated mode starts. */
  @Override
  public void teleopStart() {}

  /** This function is called periodically during teleoperated mode. */
  @Override
  public void teleopPeriodic() {}

  @Override
  public void utilityStart() {
    // Cancels all running commands at the start of utility mode.
    CommandScheduler.getInstance().cancelAll();
  }

  /** This function is called periodically during utility mode. */
  @Override
  public void utilityPeriodic() {}

  /** This function is called once when the robot is first started up. */
  @Override
  public void simulationStart() {}

  /** This function is called periodically whilst in simulation. */
  @Override
  public void simulationPeriodic() {}
}
