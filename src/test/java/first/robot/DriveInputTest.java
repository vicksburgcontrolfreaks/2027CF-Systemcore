package first.robot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DriveInputTest {
  @Test
  void insideDeadbandIsZero() {
    assertEquals(0.0, DriveInput.shape(0.05), 1e-9);
    assertEquals(0.0, DriveInput.shape(-0.09), 1e-9);
  }

  @Test
  void fullStickIsFullOutput() {
    assertEquals(1.0, DriveInput.shape(1.0), 1e-9);
    assertEquals(-1.0, DriveInput.shape(-1.0), 1e-9);
  }

  @Test
  void signIsKept() {
    assertEquals(-Math.abs(DriveInput.shape(-0.5)), DriveInput.shape(-0.5), 1e-9);
  }

  @Test
  void smallInputsAreSmallerThanLinear() {
    // Squaring makes a half-stick (after the deadband) much less than half speed.
    assertEquals(true, DriveInput.shape(0.5) < 0.5);
  }

  @Test
  void toSpeedScalesToMaxSpeed() {
    assertEquals(4.0, DriveInput.toSpeed(1.0, 4.0, false), 1e-9);
  }

  @Test
  void slowModeUsesTheSlowScale() {
    assertEquals(4.0 * DriveInput.SLOW_MODE_SCALE, DriveInput.toSpeed(1.0, 4.0, true), 1e-9);
  }
}
