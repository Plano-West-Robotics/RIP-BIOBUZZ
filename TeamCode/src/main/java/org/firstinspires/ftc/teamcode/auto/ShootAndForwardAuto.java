package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.hardware.DrivetrainMotors;
import org.firstinspires.ftc.teamcode.core.control.Gamepads;

@Autonomous(name = "BIOBUZZ Autonomous Script" +
        "", group = "Auto")
public class ShootAndForwardAuto extends OpMode {
    // Tune these values on the robot before using this autonomous routine.
    private static final double SHOOT_POWER = 1.0;
    private static final double SPINUP_SECONDS = 1.0;
    private static final double SHOOT_SECONDS = 5.0;
    private static final double FORWARD_POWER = 0.3;
    private static final double FORWARD_SECONDS = 2.0;

    private final ElapsedTime timer = new ElapsedTime();
    private DrivetrainMotors motors;
    private int stage;
    private Gamepads gamepads;

    @Override
    public void init() {
        motors = new DrivetrainMotors(hardwareMap);
        gamepads = new Gamepads(gamepad1);
        telemetry.addLine("Shoot, then drive forward for 2 seconds");
        telemetry.update();
    }

    @Override
    public void start() {
        stage = 0;
        gamepads.syncButtons(gamepad1);
        timer.reset();
    }

    @Override
    public void loop() {
        gamepads.update(gamepad1);
        double shooterPower = gamepads.isShooterOn() ? SHOOT_POWER : 0.0;
        if (stage == 0 && timer.seconds() >= SPINUP_SECONDS) {
            stage = 1;
            timer.reset();
        } else if (stage == 1 && timer.seconds() >= SHOOT_SECONDS) {
            stage = 2;
            timer.reset();
        } else if (stage == 2 && timer.seconds() >= FORWARD_SECONDS) {
            stage = 3;
        }

        if (stage == 0) {
            motors.setMotorPower(0, 0, 0, 0, 0, shooterPower);
        } else if (stage == 1) {
            motors.setMotorPower(0, 0, 0, 0, 1, shooterPower);
        } else if (stage == 2) {
            motors.setMotorPower(FORWARD_POWER, FORWARD_POWER, FORWARD_POWER,
                    FORWARD_POWER, 0, shooterPower);
        } else {
            motors.stop();
            requestOpModeStop();
        }
        telemetry.addData("Stage", stage);
        telemetry.update();
    }

    @Override
    public void stop() {
        if (motors != null) motors.stop();
    }
}
