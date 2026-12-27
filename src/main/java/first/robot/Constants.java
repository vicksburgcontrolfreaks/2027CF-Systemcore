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

  /** CAN bus facts for the swerve drivetrain. See the CAN ID table in TODO.md. */
  public static class CanConstants {
    /**
     * Name of our CANivore.
     *
     * <p>TODO: read the real name in Phoenix Tuner X, then put it here. Don't guess it. Until it is
     * set, the Pigeon check will report "not connected", which is expected.
     */
    public static final String CANIVORE_NAME = "TODO_SET_CANIVORE_NAME";

    /** Pigeon 2 CAN ID. Chosen on Dec 22, 2026 (next number after the module IDs 1 to 12). */
    public static final int PIGEON_ID = 13;
  }
}
