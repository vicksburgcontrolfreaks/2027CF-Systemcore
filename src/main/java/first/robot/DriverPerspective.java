// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.driverstation.Alliance;
import org.wpilib.math.geometry.Rotation2d;

/**
 * Which way is "forward" for the driver, as a field heading.
 *
 * <p>In 2027 the field origin is at the center and +X points toward the <b>blue</b> alliance wall.
 * That means:
 *
 * <ul>
 *   <li><b>Blue</b> drivers stand at the blue wall and look toward -X, so forward is <b>180°</b>.
 *   <li><b>Red</b> drivers stand at the red wall and look toward +X, so forward is <b>0°</b>.
 * </ul>
 *
 * <p>The 2026 code had these two swapped (blue 0°, red 180°). Driving field-centric with the 2026
 * values would send the robot the wrong way.
 */
public final class DriverPerspective {
  private DriverPerspective() {}

  /** Forward direction for the blue alliance driver (180°, toward -X). */
  public static final Rotation2d BLUE_FORWARD = Rotation2d.PI;

  /** Forward direction for the red alliance driver (0°, toward +X). */
  public static final Rotation2d RED_FORWARD = Rotation2d.ZERO;

  /**
   * Returns the field heading that is "forward" for the given alliance.
   *
   * @param alliance The driver's alliance.
   */
  public static Rotation2d forward(Alliance alliance) {
    return alliance == Alliance.RED ? RED_FORWARD : BLUE_FORWARD;
  }
}
