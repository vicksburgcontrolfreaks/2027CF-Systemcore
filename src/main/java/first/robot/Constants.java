// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

/**
 * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
 * constants. This class should not be used for any other purpose. All constants should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 * <p>It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
public final class Constants {
  public static class OperatorConstants {
    public static final int DRIVER_CONTROLLER_PORT = 0;
  }

  /** Driver speed limits. These are NOT the robot's top speed; they only cap the sticks. */
  public static class DriveConstants {
    /**
     * Translation speed at full stick, in meters per second. Kept low for the first drive on a new
     * robot. Raise it on purpose, a little at a time, after watching the robot drive. (The
     * generated TunerConstants top speed is a calculated number, not a measured one.)
     */
    public static final double MAX_SPEED_MPS = 1.0;

    /** Spin rate at full stick, in rotations per second. Also kept low for the first drive. */
    public static final double MAX_ANGULAR_RATE_ROT_PER_SEC = 0.5;
  }

  /** CAN bus facts for the swerve drivetrain. See the CAN ID table in TODO.md. */
  public static class CanConstants {
    /**
     * Name of our CANivore.
     *
     * <p>Read from Phoenix Tuner X on Dec 28, 2026. Capitalization matters, and the bus license
     * only applies to devices created with this exact name.
     */
    public static final String CANIVORE_NAME = "Canivore";

    /** Pigeon 2 CAN ID. Chosen on Dec 22, 2026 (next number after the module IDs 1 to 12). */
    public static final int PIGEON_ID = 13;
  }
}
