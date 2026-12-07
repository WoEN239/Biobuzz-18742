package org.firstinspires.ftc.teamcode.Modules.Odometry;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Vector;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
@Config
public class Pinpoint {
    public static String deviceName = "odo";

    public static double xOffsetMm = -84.0;
    public static double yOffsetMm = -168.0;

    public static boolean xReversed = false;
    public static boolean yReversed = false;

    private GoBildaPinpointDriver odo;

    public void start(HardwareMap hardwareMap) {
        odo = hardwareMap.get(GoBildaPinpointDriver.class, deviceName);

        odo.setOffsets(xOffsetMm, yOffsetMm, DistanceUnit.MM);
        odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        odo.setEncoderDirections(
                xReversed ? GoBildaPinpointDriver.EncoderDirection.REVERSED : GoBildaPinpointDriver.EncoderDirection.FORWARD,
                yReversed ? GoBildaPinpointDriver.EncoderDirection.REVERSED : GoBildaPinpointDriver.EncoderDirection.FORWARD
        );

        odo.resetPosAndIMU();
    }

    public void update() {
        odo.update();
    }

    public void reset() {
        odo.resetPosAndIMU();
    }

    public void recalibrateIMU() {
        odo.recalibrateIMU();
    }



    public void setPose(double xInch, double yInch, double headingRad) {
        odo.setPosition(new Pose2D(DistanceUnit.INCH, xInch, yInch, AngleUnit.RADIANS, headingRad));
    }

    public Pose2D getPose2D() {
        return odo.getPosition();
    }

    public double getX() {
        return odo.getPosition().getX(DistanceUnit.INCH);
    }

    public double getY() {
        return odo.getPosition().getY(DistanceUnit.INCH);
    }

    public double getHeading() {
        return odo.getPosition().getHeading(AngleUnit.RADIANS);
    }

    public double getHeadingDeg() {
        return odo.getPosition().getHeading(AngleUnit.DEGREES);
    }

    public double getVelX() {
        return odo.getVelX(DistanceUnit.INCH);
    }

    public double getVelY() {
        return odo.getVelY(DistanceUnit.INCH);
    }

    public double getHeadingVelocity() {
        return odo.getHeadingVelocity(UnnormalizedAngleUnit.RADIANS);
    }

    public GoBildaPinpointDriver.DeviceStatus getStatus() {
        return odo.getDeviceStatus();
    }

    public boolean isReady() {
        return odo.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY;
    }
}