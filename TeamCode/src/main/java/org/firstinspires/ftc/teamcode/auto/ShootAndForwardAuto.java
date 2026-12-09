package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.waitMs;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.hardware.DrivetrainMotors;
import org.firstinspires.ftc.teamcode.core.control.Gamepads;

@Autonomous(name = "JUST MOVE", group = "Auto")
public class ShootAndForwardAuto extends OpMode {

    private static final double MOVE_TIME_MS = 400;


    private DrivetrainMotors motors;
    private int stage;
    private Gamepads gamepads;

    @Override
    public void init() {
        motors = new DrivetrainMotors(hardwareMap);
        gamepads = new Gamepads(gamepad1);
    }

    @Override
    public void start() {
        stage = 0;
        gamepads.syncButtons(gamepad1);

    }

    @Override
    public void loop() {
        gamepads.update(gamepad1);
        motors.setPower(0.5, 0.5, 0.5, 0.5, 0, 0);
        waitMs(MOVE_TIME_MS);
        motors.setPower(0, 0, 0, 0, 0, 0);
    }
    @Override
    public void stop () {
        if (motors != null) motors.stop();
    }
}

