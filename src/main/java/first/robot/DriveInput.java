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
   * Shapes one joystick axis: removes the dead zone and keeps the rest linear. (Dec 28, 2026:
   * squaring was removed as a steering-chatter test. Squaring made speeds just past the dead zone
   * tiny, so the wheels aimed along a near-zero, noisy vector. Put it back if the drivers want it.)
   *
   * @param raw Raw axis value from -1 to 1.
   * @return Shaped value from -1 to 1.
   */
  public static double shape(double raw) {
    return MathUtil.applyDeadband(raw, DEADBAND);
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
