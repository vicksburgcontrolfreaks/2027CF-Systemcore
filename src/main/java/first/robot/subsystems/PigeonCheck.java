// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot.subsystems;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.hardware.Pigeon2;
import first.robot.Constants.CanConstants;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.telemetry.Telemetry;

/**
 * A small test subsystem that only <b>reads</b> the Pigeon 2. It never moves a motor.
 *
 * <p>It has two jobs:
 *
 * <ol>
 *   <li>Creating a Phoenix 6 device starts CTRE's diagnostic server on the Systemcore. Phoenix
 *       Tuner X needs that server running before it can list the devices on the CAN bus.
 *   <li>It logs whether the Pigeon is found, so we can see that the ID and the CAN bus name are
 *       right.
 * </ol>
 *
 * <p>This is for bring-up. When the Tuner X swerve generator output is ported in, the drivetrain
 * creates its own Pigeon 2 and this class can be deleted.
 */
public class PigeonCheck extends SubsystemBase {
  private final Pigeon2 m_pigeon =
      new Pigeon2(CanConstants.PIGEON_ID, new CANBus(CanConstants.CANIVORE_NAME));

  public PigeonCheck() {}

  @Override
  public void periodic() {
    Telemetry.log("PigeonCheck/DeviceId", m_pigeon.getDeviceID());
    Telemetry.log("PigeonCheck/Connected", m_pigeon.isConnected());
    // Yaw changes when you turn the robot by hand, which shows the Pigeon is really working.
    Telemetry.log("PigeonCheck/YawDegrees", m_pigeon.getYaw().getValueAsDouble());
  }
}
