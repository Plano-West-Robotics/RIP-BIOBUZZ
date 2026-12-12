package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Autonomous(name = "JUST MOVE", group = "Auto")
public class ForwardAuto extends OpMode {
    private static final double MOVE_TIME_MS = 3400;
    private static final double SHOOT_TIME_MS = 3000;
    private static final double DRIVE_POWER = 0.5;

    private final ElapsedTime timer = new ElapsedTime();
    private Drivetrain drivetrain;
    private Shooter shooter;
    private Intake intake;

    @Override
    public void init() {
        drivetrain = new Drivetrain(hardwareMap);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, intake);
    }

    @Override
    public void start() {
        timer.reset();
        shooter.shoot();
        intake.setPower(1);
    }

    @Override
    public void loop() {
        if (timer.milliseconds() >= SHOOT_TIME_MS) {
           shooter.stop();
           intake.stop();
           drivetrain.setPower(DRIVE_POWER, DRIVE_POWER, DRIVE_POWER, DRIVE_POWER);
        }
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
