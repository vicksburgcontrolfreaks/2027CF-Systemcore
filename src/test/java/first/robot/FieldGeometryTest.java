package first.robot;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;

class FieldGeometryTest {
  // Made-up test field: 16 m long (X), 8 m wide (Y), origin at the center.
  private static final double LENGTH = 16.0;
  private static final double WIDTH = 8.0;

  @Test
  void centerIsOnField() {
    assertTrue(FieldGeometry.isOnField(0, 0, LENGTH, WIDTH, 0));
  }

  @Test
  void bothSidesOfCenterAreOnField() {
    // The 2026 check (0..length) would have rejected the negative X side of the 2027 field.
    assertTrue(FieldGeometry.isOnField(-7.9, 0, LENGTH, WIDTH, 0));
    assertTrue(FieldGeometry.isOnField(7.9, 0, LENGTH, WIDTH, 0));
    assertTrue(FieldGeometry.isOnField(0, -3.9, LENGTH, WIDTH, 0));
    assertTrue(FieldGeometry.isOnField(0, 3.9, LENGTH, WIDTH, 0));
  }

  @Test
  void pastTheWallsIsOffField() {
    assertFalse(FieldGeometry.isOnField(8.1, 0, LENGTH, WIDTH, 0));
    assertFalse(FieldGeometry.isOnField(-8.1, 0, LENGTH, WIDTH, 0));
    assertFalse(FieldGeometry.isOnField(0, 4.1, LENGTH, WIDTH, 0));
    assertFalse(FieldGeometry.isOnField(0, -4.1, LENGTH, WIDTH, 0));
  }

  @Test
  void marginAllowsSlightlyOutsideTheWalls() {
    assertFalse(FieldGeometry.isOnField(8.2, 0, LENGTH, WIDTH, 0.1));
    assertTrue(FieldGeometry.isOnField(8.2, 0, LENGTH, WIDTH, 0.5));
  }

  @Test
  void poseOverloadUsesXAndY() {
    assertTrue(FieldGeometry.isOnField(new Pose2d(-5, -2, Rotation2d.fromDegrees(90)), LENGTH, WIDTH, 0));
    assertFalse(FieldGeometry.isOnField(new Pose2d(20, 0, Rotation2d.ZERO), LENGTH, WIDTH, 0));
  }
}
