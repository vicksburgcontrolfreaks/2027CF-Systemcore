package first.robot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.wpilib.driverstation.Alliance;

class DriverPerspectiveTest {
  @Test
  void blueForwardIs180Degrees() {
    assertEquals(180.0, Math.abs(DriverPerspective.forward(Alliance.BLUE).getDegrees()), 1e-9);
  }

  @Test
  void redForwardIsZeroDegrees() {
    assertEquals(0.0, DriverPerspective.forward(Alliance.RED).getDegrees(), 1e-9);
  }
}
