package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;

@Autonomous(name = "JUST MOVE", group = "Auto")
public class ForwardAuto extends OpMode {
    private static final double MOVE_TIME_MS = 400;
    private static final double DRIVE_POWER = 0.5;

    private final ElapsedTime timer = new ElapsedTime();
    private Drivetrain drivetrain;

    @Override
    public void init() {
        drivetrain = new Drivetrain(hardwareMap);
    }

    @Override
    public void start() {
        timer.reset();
        drivetrain.setPower(DRIVE_POWER, DRIVE_POWER, DRIVE_POWER, DRIVE_POWER);
    }

    @Override
    public void loop() {
        if (timer.milliseconds() >= MOVE_TIME_MS) {
            drivetrain.stop();
        }
    }

    @Override
    public void stop() {
        if (drivetrain != null) {
            drivetrain.stop();
        }
    }
}
