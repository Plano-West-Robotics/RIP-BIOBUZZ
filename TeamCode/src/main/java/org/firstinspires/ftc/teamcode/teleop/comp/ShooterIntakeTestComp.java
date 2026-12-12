package org.firstinspires.ftc.teamcode.teleop.comp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@TeleOp(name = "ShooterIntakeTest", group = "COMP")
public class ShooterIntakeTestComp extends OpMode {
    private Gamepads gamepads;
    private Shooter shooter;
    private Intake intake;

    @Override
    public void init() {
        gamepads = new Gamepads(gamepad1, false);
        intake = new Intake(hardwareMap);
        intake.stop();
        shooter = new Shooter(hardwareMap, intake);
        shooter.stop();
    }

    @Override
    public void start() {
        gamepads.syncButtons(gamepad1);
    }

    @Override
    public void loop() {
        gamepads.update(gamepad1);
        boolean shooterOn = gamepads.isShooterOn();
        if (shooterOn) {
            shooter.setPower(Shooter.SHOOT_POWER);
            shooter.setGateOpen(true);
        } else {
            shooter.stop();
        }

        boolean intakeOn = shooterOn || gamepads.isIntakeOn();
        double intakePower = intakeOn ? Shooter.INTAKE_POWER : 0.0;
        intake.setPower(intakePower);
    }

    @Override
    public void stop() {
        if (shooter != null) {
            shooter.stop();
        }
        if (intake != null) {
            intake.stop();
        }
    }
}
