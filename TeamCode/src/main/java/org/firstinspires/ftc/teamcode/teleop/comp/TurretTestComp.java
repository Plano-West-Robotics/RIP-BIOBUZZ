package org.firstinspires.ftc.teamcode.teleop.comp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Turret;

@TeleOp(name = "TurretTest", group = "COMP")
public class TurretTestComp extends OpMode {
    private static final double STEP_RADIANS = Math.toRadians(5.0);

    private Turret turret;

    @Override
    public void init() {
        turret = new Turret(hardwareMap);
    }

    @Override
    public void loop() {
        boolean leftPressed = gamepad1.dpadLeftWasPressed();
        boolean rightPressed = gamepad1.dpadRightWasPressed();
        if (leftPressed && !rightPressed) {
            turret.addYaw(STEP_RADIANS);
        } else if (rightPressed && !leftPressed) {
            turret.addYaw(-STEP_RADIANS);
        }
    }
}
