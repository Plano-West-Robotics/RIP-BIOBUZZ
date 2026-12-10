package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.CommandBuilder;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

public class Shooter {
    public static double SHOOT_POWER = 1.0;
    public static double SPIN_UP_MS = 1000;
    public static double INTAKE_POWER = 1.0;
    public static double GATE_CLOSED_POSITION = 0.0;
    public static double GATE_OPEN_POSITION = 1.0;

    public static double SHOOT_TIME_MS = 400;

    private final DcMotorEx shooter;
    private final Servo gate;
    private final Intake intake;

    public Shooter(HardwareMap hardwareMap, Intake intake) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        gate = hardwareMap.get(Servo.class, "gate");
        this.intake = intake;
        closeGate();
    }

    public CommandBuilder shoot() {
        return sequential(
                instant(() -> setPower(SHOOT_POWER)),

                waitMs(SPIN_UP_MS),
                instant(this::openGate),

                instant(() -> intake.setPower(INTAKE_POWER)),
                waitMs(SHOOT_TIME_MS),
                instant(() -> intake.setPower(0)),
                instant(this::closeGate),
                instant(() -> setPower(0))
        );
    }

    public void setPower(double power) {
        shooter.setPower(power);
    }

    public void setGateOpen(boolean open) {
        if (open) {
            openGate();
        } else {
            closeGate();
        }
    }

    public void stop() {
        shooter.setPower(0);
        intake.stop();
        closeGate();
    }

    private void openGate() {
        gate.setPosition(validatePosition(GATE_OPEN_POSITION));
    }

    private void closeGate() {
        gate.setPosition(validatePosition(GATE_CLOSED_POSITION));
    }

    private static double validatePosition(double position) {
        if (!Double.isFinite(position) || position < 0 || position > 1) {
            throw new IllegalStateException("Gate servo positions must be between 0 and 1.");
        }
        return position;
    }
}
