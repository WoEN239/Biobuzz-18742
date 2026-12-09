package org.firstinspires.ftc.teamcode.Modules.Turret;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@Config

public class Turret {
    public static String servoName = "turretServo1";

    public static boolean reversed = false;
    public static boolean enabled = true;
    public static boolean debug = false;

    public static double centerPosition = 0.5;
    public static double minPosition = 0.0;
    public static double maxPosition = 1.0;

    public static double servoRangeDeg = 270;
    public static double gearRatio = 1.0;
    public static double angleOffsetDeg = 0;

    public static double xGoal = -70;
    public static double yGoal = -70;

    public static double manualPosition = 0.5;
    public static boolean manual = false;

    private Servo servo;

    private double targetAngleRad = 0;
    private double servoPose = 0.5;

    public void start(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, servoName);
        //servo.setPosition(centerPosition);
        servoPose = centerPosition;
    }

    private static double normalize(double angle) {
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle <= -Math.PI) angle += 2 * Math.PI;
        return angle;
    }

    private double angleToPosition(double turretAngleRad) {
        double totalRangeRad = Math.toRadians(servoRangeDeg * gearRatio);
        double delta = turretAngleRad / totalRangeRad;
        double pos = centerPosition + (reversed ? -delta : delta);
        return Math.max(minPosition, Math.min(maxPosition, pos));
    }

    private double maxTurretAngleRad(boolean positiveSide) {
        double totalRangeRad = Math.toRadians(servoRangeDeg * gearRatio);
        double span = positiveSide
                ? (reversed ? centerPosition - minPosition : maxPosition - centerPosition)
                : (reversed ? maxPosition - centerPosition : centerPosition - minPosition);
        return span * totalRangeRad;
    }

    private double fitToLimits(double angle) {
        double hi = maxTurretAngleRad(true);
        double lo = -maxTurretAngleRad(false);

        double[] candidates = {angle, angle - 2 * Math.PI, angle + 2 * Math.PI};
        for (double c : candidates) {
            if (c >= lo && c <= hi) return c;
        }
        return Math.max(lo, Math.min(hi, angle));
    }

    public void update(double robotX, double robotY, double robotHeadingRad) {
        if (servo == null) return;

        if (!enabled) {
            servoPose = centerPosition;
            servo.setPosition(servoPose);
            return;
        }

        if (manual) {
            servoPose = Math.max(minPosition, Math.min(maxPosition, manualPosition));
            servo.setPosition(servoPose);
            return;
        }

        double angleToGoal = Math.atan2(yGoal - robotY, xGoal - robotX);
        double relative = normalize(angleToGoal - robotHeadingRad - Math.toRadians(angleOffsetDeg));

        targetAngleRad = fitToLimits(relative);
        servoPose = angleToPosition(targetAngleRad);
        servo.setPosition(servoPose);

        if (debug) {
            TelemetryPacket packet = new TelemetryPacket();
            packet.put("Turret target deg", Math.toDegrees(targetAngleRad));
            packet.put("Turret servo", servoPose);
            packet.put("Turret angle to goal deg", Math.toDegrees(angleToGoal));
            FtcDashboard.getInstance().sendTelemetryPacket(packet);
        }
    }

    public void setPosition(double position) {
        if (servo == null) return;
        servoPose = Math.max(minPosition, Math.min(maxPosition, position));
        servo.setPosition(servoPose);
    }

    public void setAngleDeg(double turretAngleDeg) {
        if (servo == null) return;
        targetAngleRad = fitToLimits(normalize(Math.toRadians(turretAngleDeg)));
        servoPose = angleToPosition(targetAngleRad);
        servo.setPosition(servoPose);
    }

    public void center() {
        setPosition(centerPosition);
    }

    public double getPosition() {
        return servoPose;
    }

    public double getTargetAngleDeg() {
        return Math.toDegrees(targetAngleRad);
    }
}