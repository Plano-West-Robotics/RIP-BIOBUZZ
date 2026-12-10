package org.firstinspires.ftc.teamcode.teleop.comp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.FieldCentricDrive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.teleop.BaseTeleOp;

@TeleOp(name = "BIOBUZZ Mecanum Starter", group = "COMP")
public class MainComp extends BaseTeleOp {
    private FieldCentricDrive drive;
    private Intake intake;
    private Shooter shooter;

    @Override
    public void setup() {
        drive = new FieldCentricDrive(hardware);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, intake);
    }

    @Override
    public void start() {
        super.start();
        drive.resetHeading();
    }

    @Override
    public void run() {
        drive.update(gamepads);
        intake.setPower(gamepads.isIntakeOn() ? 1.0 : 0.0);
        shooter.setPower(gamepads.isShooterOn() ? Shooter.SHOOT_POWER : 0.0);
    }

    @Override
    public void stop() {
        super.stop();
        if (shooter != null) {
            shooter.stop();
        }
        if (intake != null) {
            intake.stop();
        }
    }
}
