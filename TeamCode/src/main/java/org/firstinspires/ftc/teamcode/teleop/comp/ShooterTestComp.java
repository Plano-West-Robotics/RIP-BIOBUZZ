package org.firstinspires.ftc.teamcode.teleop.comp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@TeleOp(name = "ShooterTest", group = "COMP")
public class ShooterTestComp extends OpMode {
    private DcMotorEx shooter;

    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setPower(0);
        telemetry.addLine("Hold Circle to run the shooter.");
    }

    @Override
    public void loop() {
        double power = gamepad1.b ? Shooter.SHOOT_POWER : 0.0;
        shooter.setPower(power);
        telemetry.addData("Shooter power", power);
        telemetry.update();
    }

    @Override
    public void stop() {
        if (shooter != null) {
            shooter.setPower(0);
        }
    }
}
