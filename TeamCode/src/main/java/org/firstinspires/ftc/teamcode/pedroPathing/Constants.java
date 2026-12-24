package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("lf");
        c.frontRightName.set("rf");
        c.backLeftName.set("lr");
        c.backRightName.set("rr");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-26.75);
        c.yPodOffset.set(-95.0);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.MM);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.5341312854625462);
                Controller secondaryTranslationalForward = Controller.proportional(0.19734723772760746);
                Controller primaryTranslationalLateral = Controller.proportional(0.811944408810574);
                Controller secondaryTranslationalLateral = Controller.proportional(0.29999176350133094);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.014050777078101985));
                c.brake.set(Controller.proportionalFeedforward(0.011943160516386686));

                c.headingFeedback.set(Controller.proportional(3.0854429926547504));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05618428439668498, 0.008001705956360197));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0981508561762657, 0.06759684498878686));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0022693176320175293, 0.002130500245548337));

                c.maxAchievableForwardVelocity.set(76.94916633216863);
                c.maxAchievableStrafeVelocity.set(55.576089320141065);
                c.naturalForwardDeceleration.set(50.070686074313606);
                c.naturalStrafeDeceleration.set(76.24373328275259);
            }
    );

    public static Follower create(HardwareMap h) {

        return new Follower(new PinpointLocalizer(h,localizerConfig),new Mecanum(h,drivetrainConfig),new Foresight(foresightConfig));
    }
}