package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class DrivetrainMotors {
    private final DcMotor frontLeft, frontRight, backLeft, backRight, intake, shooter, newIntake;
    private final DcMotor[] motors;

    private final Servo  servoTurretOne, servoTurretTwo;//, servoGate;



    public DrivetrainMotors(HardwareMap hardwareMap) {
        // Match these names to the robot hardware configuration.
        frontLeft = hardwareMap.get(DcMotor.class, "fl");
        frontRight = hardwareMap.get(DcMotor.class, "fr");
        backLeft = hardwareMap.get(DcMotor.class, "bl");
        backRight = hardwareMap.get(DcMotor.class, "br");
        intake  = hardwareMap.get(DcMotor.class, "intake");
        shooter = hardwareMap.get(DcMotor.class, "shooter");
        servoTurretOne = hardwareMap.get(Servo.class, "servoOne");
        servoTurretTwo = hardwareMap.get(Servo.class, "servoTwo");
        servoTurretOne.setDirection(Servo.Direction.FORWARD);
        servoTurretTwo.setDirection(Servo.Direction.REVERSE);
        newIntake = hardwareMap.get(DcMotor.class, "steak");
        //servoGate = hardwareMap.get(Servo.class, "servoGate");
        motors = new DcMotor[]{frontLeft, frontRight, backLeft, backRight};
        stop();
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        newIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        for (DcMotor motor : motors) {
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
    }



    public void setPower(double fl, double fr, double bl, double br,
                         double intakeVal, double newIntakeVal, double shooterVal, double angle) {
        setMotorPower(fl, fr, bl, br, intakeVal, newIntakeVal, shooterVal);
        servoTurretOne.setPosition(angle);
        servoTurretTwo.setPosition(angle);
    }

    public void setMotorPower(double fl, double fr, double bl, double br,
                              double intakeVal, double shooterVal) {
        setMotorPower(fl, fr, bl, br, intakeVal, intakeVal, shooterVal);
    }

    public void setMotorPower(double fl, double fr, double bl, double br,
                              double intakeVal, double newIntakeVal, double shooterVal) {
        frontLeft.setPower(fl);
        frontRight.setPower(fr);
        backLeft.setPower(bl);
        backRight.setPower(br);
        intake.setPower(intakeVal);
        shooter.setPower(shooterVal);
        newIntake.setPower(newIntakeVal * .75);
    }


    public void stop() {
        for (DcMotor motor : motors) motor.setPower(0);
        intake.setPower(0);
        shooter.setPower(0);
        newIntake.setPower(0);
    }
}
