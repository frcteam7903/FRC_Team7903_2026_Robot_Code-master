package frc.robot;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.epilogue.Logged;

import edu.wpi.first.networktables.DoubleEntry;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;


@Logged
public final class ConveyorBelt extends SubsystemBase{

    // -------------------------------MOTOR SETUP-------------------------------
    private final TalonFX ConvMO = new TalonFX(frc.robot.Constants.RobotMap.kConv_motor);

// -------------------------------MOTOR SPEEDS-------------------------------
    public static enum ConvSpeed {
        kStop(0.0),
        kBelt(2.0 * -1);
        
    private final DoubleSubscriber speedSub;
    private final double defaultSpeed;

    private ConvSpeed(double defaultSpeed) {
        this.defaultSpeed = defaultSpeed;
        // This creates a listener on the dashboard for this specific state
        this.speedSub = NetworkTableInstance.getDefault()
            .getTable("Belt/positions")
            .getDoubleTopic(name())
            .subscribe(defaultSpeed);
    }

    public double get() {
        // Returns the dashboard value if it exists, otherwise the default
        return speedSub.get();
    }
    
    }

    public ConveyorBelt() {
            
        TalonFXConfiguration motorConfig = new TalonFXConfiguration();

        motorConfig.CurrentLimits.StatorCurrentLimit = 80.0;
        motorConfig.CurrentLimits.SupplyCurrentLimit = 70.0;

        motorConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;

//----------------------------------CONSOLE LOGGING---------------------------------------------
        ConvMO.clearStickyFaults();
        ConvMO.getConfigurator().apply(motorConfig);
    }

//-----------------------------------------------------------------------------------------------------

        // voltageControl = new VoltageOut(0.0);
    // // -------------------------------------------Methods for controlling the motors----------------------------------//

    // public void runIntake(double speed) { 
    //     SpinMO.Set(kIntake);
    //     ConvMO.Set(kBelt);
             
    // }
    // // Method to stop intake
    // public void stopIntake() {
    //     SpinMO.set(kStop);
    //     ConvMO.set(kStop);
    // }


    // *************** Commands ***************

    // public Command applyTunableVoltage() {
    //     return commandBuilder("IntMotor.applyTunableVoltage()")
    //         .onExecute(() -> IntMotor.setControl(voltageControl.withOutput(kTunableVoltage.value())))
    //         .onEnd(IntMotor::stopMotor);
    // }

    // public Command setSpeed(IntakeSpeed speed){
    //     return commandBuilder("SpinMO.setSpeed()")
    //         .onExecute(()-> motor.setControl(voltageControl.withOutput(speed.speed())))
    //         .onEnd(motor::stopMotor);
    // }
// ---------------------------------------------------------------------------------------------
    
    private final VoltageOut voltageControl = new VoltageOut(0);
    private final DoubleEntry kTunableVoltage = NetworkTableInstance.getDefault()
        .getTable("Belt")
        .getDoubleTopic("TunableVoltage")
        .getEntry(0.0); // 0.0 is the default speed

    public Command applyTunableVoltage() {
    // .run() executes the code repeatedly while the button is held
    // .finallyDo() runs when the button is released
        return this.run(() -> ConvMO.setControl(voltageControl.withOutput(kTunableVoltage.get())))
                .finallyDo((interrupted) -> ConvMO.stopMotor())
                .withName("ConvMO.applyTunableVoltage");
}
    public Command setSpeed(ConvSpeed speed) {
        return this.run(() -> ConvMO.setControl(voltageControl.withOutput(speed.defaultSpeed)))
                .finallyDo((interrupted) -> ConvMO.stopMotor())
                .withName("ConvMO.setSpeed");
}

}
