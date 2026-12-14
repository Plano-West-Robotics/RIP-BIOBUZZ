package org.firstinspires.ftc.teamcode.teleop.comp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.RobotCentricDrive;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.teleop.BaseTeleOp;

@TeleOp(name = "Robot Centric Comp", group = "COMP")
public class RobotCentricComp extends BaseTeleOp {
    private final ElapsedTime shooterSpinUp = new ElapsedTime();
    private boolean shooterWasOn;
    private RobotCentricDrive drive;
    private Intake intake;
    private Shooter shooter;
    private Gate gate;

    @Override
    public void setup() {
        gamepads = new Gamepads(gamepad1, false);
        drive = new RobotCentricDrive(hardware);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, intake);
        gate = new Gate(hardwareMap);
    }

    @Override
    public void run() {
        drive.update(gamepads);

        boolean shooterOn = gamepads.isShooterOn();
        boolean gateOpen = gamepads.isGateOpen();
        if (shooterOn && !shooterWasOn) {
            shooterSpinUp.reset();
        }
        shooterWasOn = shooterOn;

        shooter.setPower(shooterOn ? Shooter.SHOOT_POWER : 0.0);
        if (gateOpen) {
            gate.openGate();
        } else {
            gate.closeGate();
        }

        if (gamepad1.triangle) {
            intake.setPower(-Shooter.INTAKE_POWER);
        } else {
            intake.setPower(gamepads.isIntakeOn() ? Shooter.INTAKE_POWER : 0.0);
        }
    }

    @Override
    public void stop() {
        super.stop();
        if (drive != null) {
            drive.stop();
        }
        if (shooter != null) {
            shooter.stop();
        }
        if (intake != null) {
            intake.stop();
        }
        if (gate != null) {
            gate.closeGate();
        }
    }
}