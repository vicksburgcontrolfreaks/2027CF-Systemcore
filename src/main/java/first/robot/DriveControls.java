// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

/**
 * Turns the driver's stick values into robot velocities, using the WPILib axis conventions.
 *
 * <p>Sticks and robot axes point opposite ways, which is an easy place to get a sign wrong:
 *
 * <ul>
 *   <li>Pushing the left stick <b>forward</b> gives a <i>negative</i> Y value, but the robot's +X
 *       is <b>forward</b>. So forward speed = -leftY.
 *   <li>Pushing the left stick <b>left</b> gives a <i>negative</i> X value, but the robot's +Y is
 *       <b>left</b>. So left speed = -leftX.
 *   <li>Pushing the right stick <b>right</b> gives a <i>positive</i> X value, but a positive spin
 *       is <b>counter-clockwise</b>. So spin = -rightX (right stick right turns clockwise).
 * </ul>
 *
 * <p>This class has no hardware in it, so it is unit tested. The drivetrain code calls it from
 * {@code Robot.java}. See {@code vendor-pending/2027-port/RobotDriveWiring.java}.
 */
public final class DriveControls {
  private DriveControls() {}

  /**
   * Robot velocities asked for by the driver.
   *
   * @param vx Forward speed in meters per second (+ is forward).
   * @param vy Leftward speed in meters per second (+ is left).
   * @param omega Spin rate in radians per second (+ is counter-clockwise).
   */
  public record Velocities(double vx, double vy, double omega) {}

  /**
   * Converts raw stick values into velocities.
   *
   * @param leftX Left stick X, from -1 to 1 (right is +).
   * @param leftY Left stick Y, from -1 to 1 (down is +, so pushing forward is negative).
   * @param rightX Right stick X, from -1 to 1 (right is +).
   * @param maxSpeed Translation speed at full stick, in meters per second.
   * @param maxAngularRate Spin rate at full stick, in radians per second.
   * @param slowMode True while the slow-mode button is held.
   */
  public static Velocities fromSticks(
      double leftX,
      double leftY,
      double rightX,
      double maxSpeed,
      double maxAngularRate,
      boolean slowMode) {
    // Shape how FAR the left stick is pushed, not X and Y separately. Squaring X and Y separately
    // would bend the direction of travel toward the nearest axis. The limit of 1 keeps diagonals
    // from asking for more than maxSpeed.
    double distance = Math.hypot(leftX, leftY);
    double speed = DriveInput.toSpeed(Math.min(distance, 1.0), maxSpeed, slowMode);

    // Split the speed back into forward and left, in the direction the stick points.
    double vx = 0.0;
    double vy = 0.0;
    if (distance > 0.0) { // avoid dividing by zero when the stick is centered
      vx = speed * -leftY / distance;
      vy = speed * -leftX / distance;
    }

    return new Velocities(vx, vy, DriveInput.toSpeed(-rightX, maxAngularRate, slowMode));
  }
}
