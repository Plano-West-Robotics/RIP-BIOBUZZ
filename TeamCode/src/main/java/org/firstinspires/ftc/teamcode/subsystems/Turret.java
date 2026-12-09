package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Positional-servo turret controller. Servo endpoints and yaw range must be tuned for the robot.
 */
public class Turret {
    public static double MIN_SERVO_POSITION = 0.1;
    public static double MAX_SERVO_POSITION = 0.9;
    public static double MAX_YAW_RADIANS = Math.PI / 2;

    private final Servo leftServo;
    private final Servo rightServo;
    private double targetYaw;

    public Turret(HardwareMap hardwareMap) {
        leftServo = hardwareMap.get(Servo.class, "servoOne");
        rightServo = hardwareMap.get(Servo.class, "servoTwo");
        leftServo.setDirection(Servo.Direction.FORWARD);
        rightServo.setDirection(Servo.Direction.REVERSE);
        setYaw(0);
    }

    public void setYaw(double radians) {
        validateConfiguration();
        if (!Double.isFinite(radians)) {
            throw new IllegalArgumentException("Turret yaw must be finite.");
        }
        targetYaw = clamp(radians, -MAX_YAW_RADIANS, MAX_YAW_RADIANS);
        double normalizedYaw = (targetYaw / MAX_YAW_RADIANS + 1) / 2;
        double servoPosition = MIN_SERVO_POSITION
                + normalizedYaw * (MAX_SERVO_POSITION - MIN_SERVO_POSITION);
        leftServo.setPosition(servoPosition);
        rightServo.setPosition(servoPosition);
    }

    public void addYaw(double radians) {
        setYaw(targetYaw + radians);
    }

    public double getYaw() {
        return targetYaw;
    }

    public void face(Pose targetPose, Pose robotPose) {
        double bearing = Math.atan2(
                targetPose.y() - robotPose.y(),
                targetPose.x() - robotPose.x());
        setYaw(bearing - robotPose.heading());
    }

    public void setPosition(double position) {
        validateConfiguration();
        if (!Double.isFinite(position)) {
            throw new IllegalArgumentException("Turret servo position must be finite.");
        }
        double clippedPosition = clamp(position, MIN_SERVO_POSITION, MAX_SERVO_POSITION);
        double normalizedYaw = (clippedPosition - MIN_SERVO_POSITION)
                / (MAX_SERVO_POSITION - MIN_SERVO_POSITION);
        targetYaw = (normalizedYaw * 2 - 1) * MAX_YAW_RADIANS;
        leftServo.setPosition(clippedPosition);
        rightServo.setPosition(clippedPosition);
    }

    public double getTargetServoPosition() {
        validateConfiguration();
        return MIN_SERVO_POSITION
                + (targetYaw / MAX_YAW_RADIANS + 1) / 2
                * (MAX_SERVO_POSITION - MIN_SERVO_POSITION);
    }

    public CommandBuilder set(double radians) {
        return Commands.instant(() -> setYaw(radians));
    }

    public CommandBuilder add(double radians) {
        return Commands.instant(() -> addYaw(radians));
    }

    private static void validateConfiguration() {
        if (!Double.isFinite(MIN_SERVO_POSITION)
                || !Double.isFinite(MAX_SERVO_POSITION)
                || MIN_SERVO_POSITION < 0
                || MAX_SERVO_POSITION > 1
                || MIN_SERVO_POSITION >= MAX_SERVO_POSITION) {
            throw new IllegalStateException("Turret servo positions must satisfy 0 <= MIN < MAX <= 1.");
        }
        if (!Double.isFinite(MAX_YAW_RADIANS) || MAX_YAW_RADIANS <= 0) {
            throw new IllegalStateException("MAX_YAW_RADIANS must be finite and positive.");
        }
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
