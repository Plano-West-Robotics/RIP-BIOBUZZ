package org.firstinspires.ftc.teamcode.teleop.comp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;

@TeleOp(name = "DrivetrainTest", group = "COMP")
public class DrivetrainTestComp extends OpMode {
    private static final double TEST_POWER = 1.0;

    private Drivetrain drivetrain;
    private Gamepads gamepads;

    @Override
    public void init() {
        drivetrain = new Drivetrain(hardwareMap);
        gamepads = new Gamepads(gamepad1, false);
    }

    @Override
    public void loop() {
        gamepads.update(gamepad1);
        double forward = gamepads.getForward();
        double strafe = gamepads.getStrafe();
        double turn = gamepads.getTurn();
        double scale = TEST_POWER / Math.max(
                Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);
        drivetrain.setPower(
                (forward + strafe + turn) * scale,
                (forward - strafe - turn) * scale,
                (forward - strafe + turn) * scale,
                (forward + strafe - turn) * scale
        );
    }

    @Override
    public void stop() {
        if (drivetrain != null) {
            drivetrain.stop();
        }
    }
}
