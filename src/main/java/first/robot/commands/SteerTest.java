package first.robot.commands;

import com.ctre.phoenix6.SignalLogger;
import com.ctre.phoenix6.swerve.SwerveRequest;
import first.robot.subsystems.CommandSwerveDrivetrain;
import org.wpilib.command2.Command;
import org.wpilib.math.geometry.Rotation2d;

/**
 * Bench test for steering chatter. Points all four wheels along a fixed script, so the target is
 * smooth and identical every time (no stick noise). Records everything with CTRE's SignalLogger.
 *
 * <p>Run with the robot ON BLOCKS (wheels off the floor). Hold the button; letting go stops it.
 * The drive motors do not spin: PointWheelsAt only commands the steer motors.
 *
 * <p>Script (seconds): 0-3 hold 0 deg | 3-5 step to 90 | 5-7 step back to 0 | 7-12 slow ramp 0 to 90
 * | 12-17 slow ramp 90 to 0.
 */
public final class SteerTest {
  private SteerTest() {}

  /** Total length of the script in seconds. */
  public static final double DURATION_SEC = 17.0;

  /** Wheel angle in degrees at time t seconds into the script. */
  static double angleDegAt(double t) {
    if (t < 3.0) return 0.0; // baseline hold
    if (t < 5.0) return 90.0; // step up
    if (t < 7.0) return 0.0; // step down
    if (t < 12.0) return 90.0 * (t - 7.0) / 5.0; // slow ramp up
    if (t < 17.0) return 90.0 * (1.0 - (t - 12.0) / 5.0); // slow ramp down
    return 0.0;
  }

  public static Command create(CommandSwerveDrivetrain drivetrain) {
    SwerveRequest.PointWheelsAt point = new SwerveRequest.PointWheelsAt();
    long[] startNanos = new long[1];

    return drivetrain
        .runOnce(
            () -> {
              startNanos[0] = System.nanoTime();
              SignalLogger.start();
              SignalLogger.writeString("SteerTest", "start");
            })
        .andThen(
            drivetrain
                .applyRequest(
                    () -> {
                      double t = (System.nanoTime() - startNanos[0]) / 1e9;
                      double deg = angleDegAt(t);
                      SignalLogger.writeDouble("SteerTest_TargetDeg", deg);
                      return point.withModuleDirection(Rotation2d.fromDegrees(deg));
                    })
                .withTimeout(DURATION_SEC))
        .finallyDo(
            interrupted -> {
              SignalLogger.writeString("SteerTest", "end");
              SignalLogger.stop();
            });
  }
}
