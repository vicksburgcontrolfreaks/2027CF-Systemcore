// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.math.geometry.Pose2d;

/**
 * Field-size checks for the 2027 field coordinate system.
 *
 * <p>In 2027 the origin (0, 0) is at the <b>center</b> of the field and +X points toward the blue
 * alliance wall. So X runs from -length/2 to +length/2 and Y runs from -width/2 to +width/2.
 *
 * <p>The 2026 code assumed the origin was in a corner (X from 0 to length, Y from 0 to width). That
 * check would reject every vision pose on half of the 2027 field. This class replaces it.
 */
public final class FieldGeometry {
  private FieldGeometry() {}

  /**
   * Returns true if a point is on the field, allowing a margin outside the walls.
   *
   * @param x X position in meters, with the origin at the center of the field.
   * @param y Y position in meters, with the origin at the center of the field.
   * @param fieldLength Field length (X direction) in meters, for example {@code Fields.<field>.length}.
   * @param fieldWidth Field width (Y direction) in meters, for example {@code Fields.<field>.width}.
   * @param margin Extra distance in meters allowed outside the walls (use 0 for none).
   */
  public static boolean isOnField(
      double x, double y, double fieldLength, double fieldWidth, double margin) {
    return Math.abs(x) <= fieldLength / 2.0 + margin && Math.abs(y) <= fieldWidth / 2.0 + margin;
  }

  /** Same check, taking a {@link Pose2d}. Only the pose's X and Y are used. */
  public static boolean isOnField(
      Pose2d pose, double fieldLength, double fieldWidth, double margin) {
    return isOnField(pose.getX(), pose.getY(), fieldLength, fieldWidth, margin);
  }
}
