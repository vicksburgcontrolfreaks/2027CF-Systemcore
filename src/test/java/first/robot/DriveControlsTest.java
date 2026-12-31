package first.robot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DriveControlsTest {
  private static final double MAX_SPEED = 4.0; // made-up test values
  private static final double MAX_SPIN = 3.0;

  private static DriveControls.Velocities drive(
      double leftX, double leftY, double rightX, boolean slow) {
    return DriveControls.fromSticks(leftX, leftY, rightX, MAX_SPEED, MAX_SPIN, slow);
  }

  @Test
  void centeredSticksDoNotMove() {
    DriveControls.Velocities v = drive(0, 0, 0, false);
    assertEquals(0.0, v.vx(), 1e-9);
    assertEquals(0.0, v.vy(), 1e-9);
    assertEquals(0.0, v.omega(), 1e-9);
  }

  @Test
  void leftStickForwardDrivesForward() {
    // Pushing the stick forward reads leftY = -1, and +X is forward.
    DriveControls.Velocities v = drive(0, -1, 0, false);
    assertEquals(MAX_SPEED, v.vx(), 1e-9);
    assertEquals(0.0, v.vy(), 1e-9);
  }

  @Test
  void leftStickLeftDrivesLeft() {
    // Pushing the stick left reads leftX = -1, and +Y is left.
    DriveControls.Velocities v = drive(-1, 0, 0, false);
    assertEquals(MAX_SPEED, v.vy(), 1e-9);
    assertEquals(0.0, v.vx(), 1e-9);
  }

  @Test
  void rightStickRightSpinsClockwise() {
    // Pushing the right stick right reads rightX = +1, and clockwise is a negative spin.
    DriveControls.Velocities v = drive(0, 0, 1, false);
    assertEquals(-MAX_SPIN, v.omega(), 1e-9);
  }

  @Test
  void slowModeScalesEverything() {
    DriveControls.Velocities v = drive(0, -1, 1, true);
    assertEquals(MAX_SPEED * DriveInput.SLOW_MODE_SCALE, v.vx(), 1e-9);
    assertEquals(-MAX_SPIN * DriveInput.SLOW_MODE_SCALE, v.omega(), 1e-9);

    DriveControls.Velocities left = drive(-1, 0, 0, true);
    assertEquals(MAX_SPEED * DriveInput.SLOW_MODE_SCALE, left.vy(), 1e-9);
  }

  @Test
  void gentleStickKeepsItsDirection() {
    // Stick pushed forward twice as far as left: the robot must move at that same angle.
    DriveControls.Velocities v = drive(-0.2, -0.4, 0, false);
    assertEquals(2.0, v.vx() / v.vy(), 1e-9);
  }

  @Test
  void diagonalIsNotFasterThanMaxSpeed() {
    // Some controllers can read nearly 1 on both axes in the corners.
    DriveControls.Velocities v = drive(-1, -1, 0, false);
    assertEquals(MAX_SPEED, Math.hypot(v.vx(), v.vy()), 1e-9);
    assertEquals(v.vx(), v.vy(), 1e-9);
  }

  @Test
  void halfTravelGivesQuarterSpeed() {
    double halfTravel = DriveInput.DEADBAND + 0.5 * (1.0 - DriveInput.DEADBAND);
    DriveControls.Velocities v = drive(0, -halfTravel, halfTravel, false);
    assertEquals(0.25 * MAX_SPEED, v.vx(), 1e-9);
    assertEquals(-0.25 * MAX_SPIN, v.omega(), 1e-9);
  }

  @Test
  void stickDriftIsIgnored() {
    DriveControls.Velocities v = drive(0.05, -0.08, 0.09, false);
    assertEquals(0.0, v.vx(), 1e-9);
    assertEquals(0.0, v.vy(), 1e-9);
    assertEquals(0.0, v.omega(), 1e-9);
  }
}
