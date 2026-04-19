package frc.robot;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import frc.robot.Constants.RobotMap;
import frc.robot.Intake.IntakeSpeed;
import edu.wpi.first.wpilibj2.command.SubsystemBase;


@Logged
public final class Shooter extends SubsystemBase{
    private final TalonFX shootMotor = new TalonFX(frc.robot.Constants.RobotMap.kShooter);
    private final VelocityVoltage velocityRequest = new VelocityVoltage(0);
   

    public Shooter() {
        TalonFXConfiguration config = new TalonFXConfiguration();


        config.MotorOutput.NeutralMode = NeutralModeValue.Coast;

        // 2. Add PID Gains (These must be tuned)
        config.Slot0.kP = 0.11; // Proportional gain
        config.Slot0.kV = 0.12; // Feedforward (crucial for velocity)
        
        shootMotor.getConfigurator().apply(config);
    }

    public void stop() {
        shootMotor.stopMotor();
    }

     private double targetRPS = 0;

    public Command spinUp(double rps) {
        return this.run(() -> {
            targetRPS = rps; // Store the target for the check
            shootMotor.setControl(velocityRequest.withVelocity(rps));
        }).withName("Shooter.spinUp");
    }

    public boolean isReady() {
        double currentRPS = shootMotor.getVelocity().getValueAsDouble();
            return Math.abs(currentRPS - targetRPS) < 2.0;
    }
}



   