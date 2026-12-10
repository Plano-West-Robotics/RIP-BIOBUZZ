package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.hardware.Hardware;

public class FieldCentricDrive {

    private static final double TURN_MULTIPLIER = 0.85;

    private final Drivetrain drivetrain;
    private final IMU imu;

    public FieldCentricDrive(Hardware hardware) {
        drivetrain = hardware.drivetrain;
        imu = hardware.imu;
    }

    public void update(Gamepads gamepads) {
        if (gamepads.justPressedHeadingReset()) resetHeading();
        double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        double forward = gamepads.getForward();
        double strafe = gamepads.getStrafe();
        double turn = gamepads.getTurn() * TURN_MULTIPLIER;
        double robotStrafe = strafe * Math.cos(-heading) - forward * Math.sin(-heading);
        double robotForward = strafe * Math.sin(-heading) + forward * Math.cos(-heading);
        double denominator = Math.max(
                Math.abs(robotForward) + Math.abs(robotStrafe) + Math.abs(turn), 1.0);
        double fl = (robotForward + robotStrafe + turn) / denominator;
        double fr = (robotForward - robotStrafe - turn) / denominator;
        double bl = (robotForward - robotStrafe + turn) / denominator;
        double br = (robotForward + robotStrafe - turn) / denominator;
        drivetrain.setPower(fl, fr, bl, br);
    }

    public void resetHeading() {
        imu.resetYaw();
    }
}
