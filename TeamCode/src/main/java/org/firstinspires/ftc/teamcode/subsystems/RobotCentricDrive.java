package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.hardware.Hardware;

public class RobotCentricDrive {

    private static final double TURN_MULTIPLIER = 0.85;

    private final Drivetrain drivetrain;

    public RobotCentricDrive(Hardware hardware) {
        drivetrain = hardware.drivetrain;
    }

    public void update(Gamepads gamepads) {
        double forward = gamepads.getForward();
        double strafe = gamepads.getStrafe();
        double turn = gamepads.getTurn() * TURN_MULTIPLIER;

        double denominator = Math.max(
                Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);
        double fl = (forward + strafe + turn) / denominator;
        double fr = (forward - strafe - turn) / denominator;
        double bl = (forward - strafe + turn) / denominator;
        double br = (forward + strafe - turn) / denominator;

        drivetrain.setPower(fl, fr, bl, br);
    }

    public void stop() {
        drivetrain.stop();
    }
}