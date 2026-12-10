package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Turret {
    public static double MIN_SERVO_POSITION = 0.1;
    public static double MAX_SERVO_POSITION = 0.9;
    public static double MAX_YAW_RADIANS = Math.PI / 2;

    public static double MIN_ANGLE = Double.NaN, MAX_ANGLE = Double.NaN;
    public static double SERVO_AT_MIN = Double.NaN, SERVO_AT_MAX = Double.NaN;
    public static double TURRET_FORWARD = -2.2, TURRET_LEFT = 0.0;
    public static double RED_A_X = 57.6, RED_A_Y = 59.2;
    public static double RED_B_X = 57.6, RED_B_Y = 82.0;
    public static double BLUE_A_X = 84.4, BLUE_A_Y = 59.2;
    public static double BLUE_B_X = 84.4, BLUE_B_Y = 82.3;

    private static final double SIDE_BUFFER_INCHES = 2.0;
    private static final double MIN_TARGET_DISTANCE = 0.001;

    private final Servo servo;
    private double targetYaw;
    private double trimDegrees;
    private double requestedYaw;
    private boolean selected;
    private boolean selectedRed;
    private boolean selectedA;
    private String status = "Manual";

    public Turret(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, "servoTwo");
        servo.setDirection(Servo.Direction.REVERSE);
        setYaw(0);
    }

    public void setYaw(double radians) {
        validateConfiguration();
        if (!Double.isFinite(radians)) {
            throw new IllegalArgumentException("Turret yaw must be finite.");
        }
        applyYaw(radians);
        status = "Manual";
    }

    public void setYawDegrees(double degrees) {
        setYaw(Math.toRadians(degrees));
    }

    private void applyYaw(double radians) {
        requestedYaw = radians;
        targetYaw = clamp(radians, minYaw(), maxYaw());
        servo.setPosition(getTargetServoPosition());
    }

    public void addYaw(double radians) {
        setYaw(targetYaw + radians);
    }

    public double getYaw() {
        return targetYaw;
    }

    public void face(Pose targetPose, Pose robotPose) {
        if (!validPose(robotPose) || targetPose == null
                || !Double.isFinite(targetPose.x()) || !Double.isFinite(targetPose.y())) {
            status = "Invalid pose: holding angle";
            return;
        }
        double forward = Double.isFinite(TURRET_FORWARD) ? TURRET_FORWARD : 0.0;
        double left = Double.isFinite(TURRET_LEFT) ? TURRET_LEFT : 0.0;
        aimAt(robotPose, targetPose.x(), targetPose.y(), forward, left, 0.0);
    }

    public void autoAim(Pose robot, boolean red) {
        if (!validPose(robot)) {
            status = "Invalid pose: holding angle";
            return;
        }
        double ax = red ? RED_A_X : BLUE_A_X, ay = red ? RED_A_Y : BLUE_A_Y;
        double bx = red ? RED_B_X : BLUE_B_X, by = red ? RED_B_Y : BLUE_B_Y;
        double cellDx = bx - ax;
        double cellDy = by - ay;
        double length = Math.hypot(cellDx, cellDy);
        if (!hasCalibration() || !Double.isFinite(TURRET_FORWARD) || !Double.isFinite(TURRET_LEFT)
                || !Double.isFinite(length) || length < MIN_TARGET_DISTANCE) {
            status = "Auto-aim needs calibration and cell coordinates";
            return;
        }

        double midX = (ax + bx) / 2;
        double midY = (ay + by) / 2;
        double side = ((robot.x() - midX) * cellDx + (robot.y() - midY) * cellDy) / length;
        if (!selected || selectedRed != red) {
            selectedA = side <= 0;
            selected = true;
            selectedRed = red;
        } else if (side < -SIDE_BUFFER_INCHES) {
            selectedA = true;
        } else if (side > SIDE_BUFFER_INCHES) {
            selectedA = false;
        }
        aimAt(robot, selectedA ? ax : bx, selectedA ? ay : by,
                TURRET_FORWARD, TURRET_LEFT, Math.toRadians(trimDegrees));
    }

    private void aimAt(Pose robot, double x, double y, double forward, double left, double trim) {
        double heading = robot.heading();
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);
        double pivotX = robot.x() + forward * cos - left * sin;
        double pivotY = robot.y() + forward * sin + left * cos;
        double dx = x - pivotX;
        double dy = y - pivotY;
        if (Math.hypot(dx, dy) < MIN_TARGET_DISTANCE) {
            status = "At target: holding angle";
            return;
        }

        double bearing = Math.atan2(dy, dx);
        double angle = bearing - heading + trim;
        double yaw = Math.atan2(Math.sin(angle), Math.cos(angle));
        applyYaw(yaw);
        status = yaw < minYaw() || yaw > maxYaw()
                ? "Outside turret range: turn chassis" : "Tracking";
    }

    public void addTrimDegrees(double degrees) {
        double updatedTrim = trimDegrees + degrees;
        if (!Double.isFinite(updatedTrim)) {
            throw new IllegalArgumentException("Turret trim must be finite.");
        }
        trimDegrees = updatedTrim;
    }

    public void resetTrim() {
        trimDegrees = 0.0;
    }

    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Turret", status);
        telemetry.addData("Target cell", selected ? (selectedA ? "A" : "B") : "None");
        telemetry.addData("Requested yaw (deg)", Math.toDegrees(requestedYaw));
        telemetry.addData("Commanded yaw (deg)", Math.toDegrees(targetYaw));
        telemetry.addData("Trim (deg)", trimDegrees);
    }

    public void setPosition(double position) {
        validateConfiguration();
        if (!Double.isFinite(position)) {
            throw new IllegalArgumentException("Turret servo position must be finite.");
        }
        double atMin = servoAtMin(), atMax = servoAtMax();
        double clippedPosition = clamp(position, Math.min(atMin, atMax), Math.max(atMin, atMax));
        double fraction = (clippedPosition - atMin) / (atMax - atMin);
        targetYaw = minYaw() + fraction * (maxYaw() - minYaw());
        requestedYaw = targetYaw;
        status = "Manual";
        servo.setPosition(clippedPosition);
    }

    public double getTargetServoPosition() {
        validateConfiguration();
        double fraction = (targetYaw - minYaw()) / (maxYaw() - minYaw());
        return servoAtMin() + clamp(fraction, 0, 1) * (servoAtMax() - servoAtMin());
    }

    private static boolean validPose(Pose pose) {
        return pose != null && Double.isFinite(pose.x()) && Double.isFinite(pose.y())
                && Double.isFinite(pose.heading());
    }

    private static boolean hasCalibration() {
        return MIN_ANGLE >= -180 && MIN_ANGLE < MAX_ANGLE && MAX_ANGLE <= 180
                && SERVO_AT_MIN >= 0 && SERVO_AT_MIN <= 1
                && SERVO_AT_MAX >= 0 && SERVO_AT_MAX <= 1 && SERVO_AT_MIN != SERVO_AT_MAX;
    }

    private static double minYaw() {
        return hasCalibration() ? Math.toRadians(MIN_ANGLE) : -MAX_YAW_RADIANS;
    }

    private static double maxYaw() {
        return hasCalibration() ? Math.toRadians(MAX_ANGLE) : MAX_YAW_RADIANS;
    }

    private static double servoAtMin() {
        return hasCalibration() ? SERVO_AT_MIN : MIN_SERVO_POSITION;
    }

    private static double servoAtMax() {
        return hasCalibration() ? SERVO_AT_MAX : MAX_SERVO_POSITION;
    }

    public CommandBuilder set(double radians) {
        return Commands.instant(() -> setYaw(radians));
    }

    public CommandBuilder add(double radians) {
        return Commands.instant(() -> addYaw(radians));
    }

    private static void validateConfiguration() {
        if (hasCalibration()) {
            return;
        }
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
