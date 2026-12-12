package org.firstinspires.ftc.teamcode.teleop.comp;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.core.control.Gamepads;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.OpModeStorage;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@TeleOp(name = "PedroTeleOp", group = "COMP")
public class PedroTeleOp extends OpMode {
    private static final boolean SHOOTER_STARTS_ON = false;
    private static final double TURN_MULTIPLIER = 0.85;
    private static final double TRIM_STEP_DEGREES = 1.0;

    private final ElapsedTime shooterSpinUp = new ElapsedTime();

    private Follower follower;
    private Gamepads gamepads;
    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    private boolean shooterWasOn;
    private boolean redAlliance = true;
    private boolean hasAutoPose;
    private boolean touchpadWasPressed;
    private boolean leftWasPressed;
    private boolean rightWasPressed;
    private double driverHeadingOffset;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        if (follower == null) {
            throw new IllegalStateException("Pedro follower is not configured in Constants.create().");
        }
        gamepads = new Gamepads(gamepad1, SHOOTER_STARTS_ON);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, intake);
        turret = new Turret(hardwareMap);
    }

    @Override
    public void start() {
        gamepads.syncButtons(gamepad1);
        touchpadWasPressed = gamepad1.touchpad;
        leftWasPressed = gamepad1.dpad_left;
        rightWasPressed = gamepad1.dpad_right;

        Pose autoPose = OpModeStorage.autonomousEndPose;
        hasAutoPose = autoPose != null;
        if (hasAutoPose) {
            follower.setPose(autoPose);
            redAlliance = OpModeStorage.isRed;
            OpModeStorage.autonomousEndPose = null;
        }
        follower.update();
        driverHeadingOffset = follower.pose().heading();
    }

    @Override
    public void loop() {
        gamepads.update(gamepad1);
        updateAimControls();

        double heading = follower.pose().heading();
        if (gamepads.justPressedHeadingReset()) {
            driverHeadingOffset = heading;
        }
        DrivePowers powers = ManualDrive.fieldCentric(
                gamepads.getForward(),
                gamepads.getStrafe(),
                gamepads.getTurn() * TURN_MULTIPLIER,
                heading - driverHeadingOffset
        );
        follower.manual(powers);
        follower.update();

        Pose pose = follower.pose();
        if (hasAutoPose) {
            turret.autoAim(pose, redAlliance);
            turret.addTelemetry(telemetry);
        } else {
            telemetry.addData("Auto-aim", "Waiting for an Auto pose");
        }

        boolean feedingShot = updateShooter();
        boolean intakeOn = gamepads.isIntakeOn() || feedingShot;
        intake.setPower(intakeOn ? Shooter.INTAKE_POWER : 0.0);

        telemetry.addData("Alliance", redAlliance ? "Red" : "Blue");
        telemetry.addData("Pose", "X %.1f  Y %.1f  Heading %.1f deg",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        telemetry.update();
    }

    private boolean updateShooter() {
        if (!gamepads.isShooterOn()) {
            shooter.stop();
            shooterWasOn = false;
            return false;
        }

        if (!shooterWasOn) {
            shooterSpinUp.reset();
            shooterWasOn = true;
        }
        shooter.setPower(Shooter.SHOOT_POWER);
        boolean readyToFeed = shooterSpinUp.milliseconds() >= Shooter.SPIN_UP_MS;
        shooter.setGateOpen(readyToFeed);
        return readyToFeed;
    }

    private void updateAimControls() {
        boolean touchpadPressed = gamepad1.touchpad;
        if (touchpadPressed && !touchpadWasPressed) {
            redAlliance = !redAlliance;
        }
        touchpadWasPressed = touchpadPressed;

        boolean leftPressed = gamepad1.dpad_left;
        boolean rightPressed = gamepad1.dpad_right;
        if (leftPressed && !leftWasPressed) {
            turret.addTrimDegrees(TRIM_STEP_DEGREES);
        }
        if (rightPressed && !rightWasPressed) {
            turret.addTrimDegrees(-TRIM_STEP_DEGREES);
        }
        leftWasPressed = leftPressed;
        rightWasPressed = rightPressed;
    }

    @Override
    public void stop() {
        if (follower != null) {
            follower.stop();
        }
        if (shooter != null) {
            shooter.stop();
        }
        if (intake != null) {
            intake.stop();
        }
    }
}
