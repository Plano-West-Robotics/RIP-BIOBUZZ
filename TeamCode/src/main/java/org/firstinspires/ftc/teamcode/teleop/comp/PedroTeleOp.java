package org.firstinspires.ftc.teamcode.teleop.comp;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.hardware.Hardware;
import org.firstinspires.ftc.teamcode.teleop.BaseTeleOp;

@TeleOp(name = "PedroTeleOp", group = "COMP")
public class PedroTeleOp extends BaseTeleOp {
    private static final double TURN_MULTIPLIER = 0.85;

    @Override
    public void setup() {
    }

    @Override
    public void start() {
        super.start();
        hardware.imu.resetYaw();
    }

    @Override
    public void run() {
        if (gamepads.justPressedHeadingReset()) {
            hardware.imu.resetYaw();
        }

        double heading = hardware.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        DrivePowers powers = ManualDrive.fieldCentric(
                gamepads.getForward(),
                gamepads.getStrafe(),
                gamepads.getTurn() * TURN_MULTIPLIER,
                heading
        );
        setDrivePowers(hardware, gamepads, powers);
    }

    @Override
    public void stop() {
        super.stop();
        hardware.drivetrainMotors.setPower(0, 0, 0, 0, 0, 0);
    }

    private static void setDrivePowers(Hardware hardware, Gamepads gamepads, DrivePowers powers) {
        double forward = powers.forward();
        double strafe = powers.strafe();
        double turn = powers.turn();
        double denominator = Math.max(
                Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

        double frontLeft = (forward + strafe + turn) / denominator;
        double frontRight = (forward - strafe - turn) / denominator;
        double backLeft = (forward - strafe + turn) / denominator;
        double backRight = (forward + strafe - turn) / denominator;

        hardware.drivetrainMotors.setPower(
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                gamepads.isIntakeOn() ? 1.0 : 0.0,
                gamepads.isShooterOn() ? 1.0 : 0.0
        );
    }
}
