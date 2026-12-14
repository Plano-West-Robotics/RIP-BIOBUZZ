package org.firstinspires.ftc.teamcode.core.control;

import com.qualcomm.robotcore.hardware.Gamepad;

public class Gamepads {

    private static final double DEADZONE = 0.05;

    private double forward, strafe, turn;
    private boolean slowMode, resetPressed, resetWasPressed, intake, newIntake, intakeReverse, turretAngleUP, turretAngleDown, gateOpen, gateClosed;

    private boolean shooter;
    private boolean shooterWasPressed;

    public Gamepads(Gamepad gamepad1) {
        this(gamepad1, true);
    }

    public Gamepads(Gamepad gamepad1, boolean shooterStartsOn) {
        shooter = shooterStartsOn;
        syncButtons(gamepad1);
    }

    public void syncButtons(Gamepad gamepad1) {
        resetWasPressed = gamepad1.left_bumper && gamepad1.right_bumper;
        shooterWasPressed = gamepad1.b;
        resetPressed = false;
    }

    public void update(Gamepad gamepad1) {
        forward = deadzone(-gamepad1.left_stick_y);
        strafe = deadzone(gamepad1.left_stick_x);
        turn = deadzone(gamepad1.right_stick_x);
        slowMode = gamepad1.guide;
        intake = gamepad1.square;
        newIntake = gamepad1.a;
        intakeReverse = gamepad1.triangle;
        gateOpen = gamepad1.left_trigger_pressed;
        boolean shooterPressed = gamepad1.right_trigger_pressed;
        if (shooterPressed && !shooterWasPressed) shooter = !shooter;
        shooterWasPressed = shooterPressed;
        boolean pressed = gamepad1.left_bumper;
        resetPressed = pressed && !resetWasPressed;
        resetWasPressed = pressed;
        turretAngleDown = gamepad1.dpad_down;
        turretAngleUP = gamepad1.dpad_up;
    }

    public double getForward() { return forward; }
    public double getStrafe() { return strafe; }
    public double getTurn() { return turn; }
    public boolean isSlowMode() { return slowMode; }
    public boolean justPressedHeadingReset() { return resetPressed; }

    public boolean isIntakeOn() { return intake; }
//    public boolean isNewIntakeOn() { return newIntake; }
//    public boolean isIntakeReversed() { return intakeReverse; }

    public boolean isShooterOn() { return shooter; }
    public boolean isGateOpen() { return gateOpen; }
    public boolean turretUpPresssed() { return turretAngleUP; }
    public boolean turretDownPressed() { return turretAngleDown; }

    private double deadzone(double value) {
        return Math.abs(value) < DEADZONE ? 0.0 : value;
    }
}
