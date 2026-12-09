package org.firstinspires.ftc.teamcode.Modules.Flywheel;


import static java.lang.Math.sqrt;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;


import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Modules.Odometry.Pinpoint;
import org.firstinspires.ftc.teamcode.PIDFController;

import java.util.function.Supplier;


@Config

public class Flywheel {
    public static PIDFController pidL = new PIDFController(0.01, 0, 0, 0.00039);
    public static PIDFController pidR = new PIDFController(0.01, 0, 0, 0.00039);

    public static boolean debug = false;


    public static double errorBorder = 0;

    FlywheelConstants flywheelConstants = new FlywheelConstants();

    public static double minDistNear = 57;
    public static double maxDistNear = 108;

    public static double minDistFar = 123;
    public static double maxDistFar = 161;

    public static double xGoal = -70;
    public static double yGoal = -70;

    public static double xGoalFar = -70;
    public static double yGoalFar = -68;


    private DcMotorEx shooterL;
    private DcMotorEx shooterR;
    private Servo servo;

    public static boolean usingK = false;

    public static double kT = 0;




    Pinpoint pinpoint = new Pinpoint();

    public void start(HardwareMap hardwareMap, Pinpoint pinpoint) {
        shooterL = hardwareMap.get(DcMotorEx.class, "shooterMotor");
        shooterR = hardwareMap.get(DcMotorEx.class, "shooterMotor2");

        servo = hardwareMap.get(Servo.class, "shooterServo2");

        shooterR.setDirection(DcMotorSimple.Direction.REVERSE);

        this.pinpoint = pinpoint;



    }

    private double calculatePowerToDist(double dist2Tar, double minDist, double maxDist, double minVel2Tar, double maxVel2Tar) {
        double y = minVel2Tar + (dist2Tar - minDist) * (maxVel2Tar - minVel2Tar) / (maxDist - minDist);
        double realMin = Math.min(minVel2Tar, maxVel2Tar);
        double realMax = Math.max(minVel2Tar, maxVel2Tar);

        if (y > realMax) y = realMax;
        if (y < realMin) y = realMin;
        return y;
    }

    double velShooter = 0;

    double servoPose = 0;


    public static double vArtifact = 0.12;

    public void update() {






       /* if (usingK) {
            goal = new Pose(Flywheel.xGoal + kT * robotVel.toVector2D().x(), Flywheel.yGoal + kT * robotVel.toVector2D().y(), 0);
        } else {
            goal = new Pose(Flywheel.xGoal, Flywheel.yGoal);
        }

        */


        double distToTarget = sqrt(pinpoint.getPose2D().getX(DistanceUnit.INCH)*pinpoint.getPose2D().getX(DistanceUnit.INCH) +
                pinpoint.getPose2D().getY(DistanceUnit.INCH)*pinpoint.getPose2D().getY(DistanceUnit.INCH));///add for future
       // FtcDashboard.getInstance().getTelemetry().addData("goal + X", goal.x());
       // FtcDashboard.getInstance().getTelemetry().addData("goal + Y", goal.y());


        if (distToTarget > 120) {
            double dX = xGoal - pinpoint.getPose2D().getX(DistanceUnit.INCH);
            double dY = yGoal -  pinpoint.getPose2D().getY(DistanceUnit.INCH);

            double absoluteAngleToGoal = Math.atan2(dY, dX);


            velShooter = calculatePowerToDist(distToTarget, minDistFar, maxDistFar, FlywheelConstants.nearRPMFromSide, FlywheelConstants.farRPMFromSide);

            servoPose = calculatePowerToDist(distToTarget, minDistFar, maxDistFar, FlywheelConstants.nearAngleFromSide, FlywheelConstants.farAngleFromSide);
        } else {

            velShooter = calculatePowerToDist(distToTarget, minDistNear, maxDistNear, FlywheelConstants.nearRPM, FlywheelConstants.farRPM);

            servoPose = calculatePowerToDist(distToTarget, minDistNear, maxDistNear, FlywheelConstants.nearAngle, FlywheelConstants.farAngle);

        }


        pidL.setOutputLimits(0, 1);
        pidL.setSetpoint(velShooter);
        double powerL = pidL.calculate(shooterL.getVelocity());

        shooterL.setPower(powerL);


        pidR.setOutputLimits(0, 1);
        pidR.setSetpoint(velShooter);
        double powerR = pidR.calculate(shooterR.getVelocity());

        shooterR.setPower(powerR);


        servo.setPosition(servoPose);

        if (debug) {
            FtcDashboard dashboard = FtcDashboard.getInstance();
            TelemetryPacket packet = new TelemetryPacket();


            packet.put("Target Velocity", velShooter);


            packet.put("Current Velocity ", shooterL.getVelocity());
            packet.put("distance", distToTarget);
            packet.put("far", distToTarget > 120);

            dashboard.sendTelemetryPacket(packet);

        }
    }


}