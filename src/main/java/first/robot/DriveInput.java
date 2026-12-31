// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.math.util.MathUtil;

/**
 * Turns raw joystick values (-1 to 1) into a smooth drive command.
 *
 * <p>These are plain math helpers with no hardware in them, so they can be tested without a robot.
 * The drivetrain will call them from {@code Robot.java} once Phoenix 6 is available.
 */
public final class DriveInput {
  private DriveInput() {}

  /** Joystick values smaller than this are treated as zero, to ignore stick drift. */
  public static final double DEADBAND = 0.1;

  /** Fraction of full speed used while the slow-mode button is held. */
  public static final double SLOW_MODE_SCALE = 0.3;

  /**
   * Shapes a stick value: removes the dead zone, then squares what is left and keeps the sign.
   *
   * <p>Squaring makes small stick movements gentler without lowering the top speed. For example,
   * half of the usable stick travel gives a quarter of full output.
   *
   * <p>Squaring was removed on Dec 28, 2026 as a steering-chatter test and brought back on Dec 31
   * because slow movements were too hard to control. The speed deadbands in {@link
   * Constants.DriveConstants} should keep the wheels from chasing tiny, noisy commands. If the
   * steering chatters again, look there first.
   *
   * @param raw Raw axis value from -1 to 1.
   * @return Shaped value from -1 to 1.
   */
  public static double shape(double raw) {
    double value = MathUtil.applyDeadband(raw, DEADBAND);
    return Math.copySign(value * value, value);
  }

  /**
   * Same as {@link #shape(double)}, then scaled to a maximum speed.
   *
   * @param raw Raw axis value from -1 to 1.
   * @param maxSpeed The speed at full stick (for example meters per second).
   * @param slowMode True to use only {@link #SLOW_MODE_SCALE} of the maximum.
   */
  public static double toSpeed(double raw, double maxSpeed, boolean slowMode) {
    double scale = slowMode ? SLOW_MODE_SCALE : 1.0;
    return shape(raw) * maxSpeed * scale;
  }
}
