package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class MecanumDrive {
    public static String frontLeftName = "frontLeft";
    public static String frontRightName = "frontRight";
    public static String backLeftName = "backLeft";
    public static String backRightName = "backRight";

    public static double strafeMultiplier = 1.1;

    private DcMotorEx frontLeft, frontRight, backLeft, backRight;

    public void init(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.get(DcMotorEx.class, frontLeftName);
        frontRight = hardwareMap.get(DcMotorEx.class, frontRightName);
        backLeft = hardwareMap.get(DcMotorEx.class, backLeftName);
        backRight = hardwareMap.get(DcMotorEx.class, backRightName);

        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        for (DcMotorEx m : new DcMotorEx[]{frontLeft, frontRight, backLeft, backRight}) {
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
    }

    public void driveRobotCentric(double forward, double strafe, double turn) {
        strafe *= strafeMultiplier;

        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

        frontLeft.setPower((forward + strafe + turn) / denominator);
        backLeft.setPower((forward - strafe + turn) / denominator);
        frontRight.setPower((forward - strafe - turn) / denominator);
        backRight.setPower((forward + strafe - turn) / denominator);
    }

    public void driveFieldCentric(double forward, double strafe, double turn, double headingRad) {
        double cos = Math.cos(-headingRad);
        double sin = Math.sin(-headingRad);

        double fieldForward = forward * cos - strafe * sin;
        double fieldStrafe = forward * sin + strafe * cos;

        driveRobotCentric(fieldForward, fieldStrafe, turn);
    }

    public void stop() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }
}
